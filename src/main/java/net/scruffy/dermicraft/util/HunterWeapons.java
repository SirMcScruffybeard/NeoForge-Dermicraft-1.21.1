package net.scruffy.dermicraft.util;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.scruffy.dermicraft.component.HeldItemData;
import net.scruffy.dermicraft.datagen.tag.ModTags;
import net.scruffy.dermicraft.item.custom.ShatterItem;
import net.scruffy.dermicraft.item.custom.SunderItem;

/**
 * What Mr. Hunter's weapon slot does with a weapon, in one place: whether it may be used, the damage it adds, and the wear a hit
 * gives it.
 *
 * <p>A weapon is never used up. An ordinary sword or axe stops being used when one durability point is left; Sunder and Shatter
 * are the same for their part (the chain, the head), which is what wears and what breaks outright, so the machine stops using
 * them while the part has one hit's wear or less left. The gadget's body takes no wear from a hit (it is only damaged by being
 * dropped), so it is not checked.
 */
public final class HunterWeapons {

    private HunterWeapons() {}

    /** Whether a stack may be put in the weapon slot at all. */
    public static boolean isWeapon(ItemStack stack) {
        return !stack.isEmpty() && stack.is(ModTags.Items.HUNTER_WEAPONS);
    }

    /** Whether this weapon can still be used for one more hit that wears it by {@code wear} (an ordinary weapon) without
     * breaking anything. */
    public static boolean isUsable(ItemStack weapon, int wear) {
        if (!isWeapon(weapon)) return false;
        boolean gadget = weapon.getItem() instanceof SunderItem || weapon.getItem() instanceof ShatterItem;
        if (!gadget && weapon.isDamageableItem() && weapon.getMaxDamage() - weapon.getDamageValue() <= wear) return false;

        ItemStack part = mountedPart(weapon);
        // A part wears one point a hit (Sunder's chain, Shatter's head), whatever the config says about an ordinary weapon.
        return part.isEmpty() || !part.isDamageableItem() || part.getMaxDamage() - part.getDamageValue() > 1;
    }

    /** The part Sunder or Shatter wears (the chain, the head), or empty for anything else or an empty mount. */
    private static ItemStack mountedPart(ItemStack weapon) {
        HeldItemData held = weapon.getItem() instanceof SunderItem ? SunderItem.mountedChain(weapon)
                : weapon.getItem() instanceof ShatterItem ? ShatterItem.mountedHead(weapon)
                : HeldItemData.EMPTY;
        return held.isEmpty() ? ItemStack.EMPTY : held.itemStack();
    }

    /** The attack damage the weapon's own modifiers add (a sword's 3, an axe's 5 and so on), on top of the machine's own. */
    public static float getAddedDamage(ItemStack weapon) {
        double[] total = {0};
        weapon.getAttributeModifiers().forEach(EquipmentSlot.MAINHAND, (attribute, modifier) -> {
            if (attribute.is(Attributes.ATTACK_DAMAGE) && modifier.operation() == AttributeModifier.Operation.ADD_VALUE) {
                total[0] += modifier.amount();
            }
        });
        return (float) Math.max(0, total[0]);
    }

    /** The damage of one hit: the tier's, plus the weapon's, then its enchantments (Sharpness, Smite, Bane of Arthropods). */
    public static float getHitDamage(ServerLevel level, ItemStack weapon, LivingEntity target, DamageSource source, float tierDamage) {
        float base = tierDamage + getAddedDamage(weapon);
        return EnchantmentHelper.modifyDamage(level, weapon, target, source, base);
    }

    /**
     * Wears the weapon for the hit that was just made. Sunder and Shatter wear their own part their own way (Sunder in
     * {@code hurtEnemy}, which also rolls its bleed and ignite; Shatter from the damage event the hit already fired), so only
     * the ordinary weapon is worn here, by the configured amount.
     */
    public static void afterHit(ItemStack weapon, LivingEntity target, Player attacker, int wear) {
        if (weapon.getItem() instanceof SunderItem sunder) {
            sunder.hurtEnemy(weapon, target, attacker);
        } else if (!(weapon.getItem() instanceof ShatterItem) && weapon.isDamageableItem()) {
            weapon.setDamageValue(Math.min(weapon.getMaxDamage() - 1, weapon.getDamageValue() + wear));
        }
    }
}
