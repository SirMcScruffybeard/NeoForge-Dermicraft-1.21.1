package net.scruffy.dermicraft.event;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.scruffy.dermicraft.component.BulkItemData;
import net.scruffy.dermicraft.component.ModDataComponentTypes;
import net.scruffy.dermicraft.datagen.datamaps.ModDataMaps;
import net.scruffy.dermicraft.datagen.tag.ModTags;
import net.scruffy.dermicraft.interfaces.IHaveModules;
import net.scruffy.dermicraft.module.GadgetLoadout;
import net.scruffy.dermicraft.module.IModuleGadget;
import net.scruffy.dermicraft.module.ModuleKind;
import net.scruffy.dermicraft.item.custom.DrinkerItem;
import net.scruffy.dermicraft.item.custom.EaterItem;
import net.scruffy.dermicraft.item.custom.ShatterItem;
import net.scruffy.dermicraft.item.custom.SippingItem;
import net.scruffy.dermicraft.item.custom.SunderItem;
import net.scruffy.dermicraft.main.Config;
import net.scruffy.dermicraft.main.Dermicraft;
import net.scruffy.dermicraft.property.KeepOnDeathModuleProperties;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Keep-on-Death Modules (Salvage/Anchor -- see the Modules direction note) -- a gadget carrying
 * one is pulled out of the death-drop list entirely and restored directly into the respawned
 * player's inventory instead. No-ops entirely if the {@code keepInventory} gamerule is already on
 * (redundant, not harmful).
 *
 * <p>Two-phase, matching how death/respawn actually works: {@link #onLivingDrops} runs at the
 * moment of death (dying {@link Player} entity still exists, drops haven't spawned yet) -- it
 * intercepts the gadget's drop, applies the trigger cost (Salvage: consumes the Module; Anchor:
 * checks/starts the configurable cooldown), and stashes the stack on the dying player's own
 * {@link Player#getPersistentData()}. {@link #onPlayerClone} runs at respawn, reads that same NBT
 * off {@code event.getOriginal()} (the about-to-be-discarded dying player instance -- persistent
 * data on it is still valid at this point), and hands the stack(s) to the new player instance.
 */
@EventBusSubscriber(modid = Dermicraft.MOD_ID)
public class GadgetDeathPersistenceEvent {

    private static final String SAVED_ITEMS_KEY = "dermicraft_keep_on_death_items";
    private static final String ANCHOR_COOLDOWN_KEY = "dermicraft_anchor_module_cooldown_until";

    /** The loadout a gadget item carries, if it carries one: any item implementing IModuleGadget is covered, so a new gadget needs
     * no entry here. */
    private static Optional<GadgetLoadout> getLoadout(ItemStack gadgetStack) {
        return gadgetStack.getItem() instanceof IModuleGadget gadget ? Optional.of(gadget.getLoadout()) : Optional.empty();
    }

    @SubscribeEvent
    public static void onLivingDrops(LivingDropsEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;
        if (player.level().getGameRules().getBoolean(GameRules.RULE_KEEPINVENTORY)) return;

        List<ItemStack> saved = new ArrayList<>();

        event.getDrops().removeIf(itemEntity -> {
            ItemStack stack = itemEntity.getItem();
            Optional<GadgetLoadout> loadoutOpt = getLoadout(stack);
            if (loadoutOpt.isEmpty()) return false;
            GadgetLoadout loadout = loadoutOpt.get();

            int slot = loadout.findModuleSlot(stack, ModuleKind.KEEP_ON_DEATH);
            if (slot < 0) return false;

            BulkItemData moduleData = stack.getOrDefault(loadout.getComponentType(), BulkItemData.empty(loadout.getSlotCount()));
            ItemStack moduleStack = moduleData.slot(slot).asDisplayStack();
            KeepOnDeathModuleProperties props = BuiltInRegistries.ITEM.wrapAsHolder(moduleStack.getItem())
                    .getData(ModDataMaps.KEEP_ON_DEATH_MODULE_PROPERTIES);
            if (props == null) return false;

            if (props.consumed()) {
                loadout.clearModuleSlot(stack, slot);
            } else {
                long cooldownTicks = Config.ANCHOR_MODULE_COOLDOWN_SECONDS.get() * 20L;
                if (cooldownTicks > 0) {
                    CompoundTag data = player.getPersistentData();
                    long now = player.level().getGameTime();
                    if (now < data.getLong(ANCHOR_COOLDOWN_KEY)) return false; // still on cooldown, drop normally
                    data.putLong(ANCHOR_COOLDOWN_KEY, now + cooldownTicks);
                }
            }

            saved.add(stack.copy());
            return true;
        });

        if (saved.isEmpty()) return;

        HolderLookup.Provider registries = player.level().registryAccess();
        ListTag list = new ListTag();
        for (ItemStack stack : saved) {
            list.add(stack.save(registries));
        }
        player.getPersistentData().put(SAVED_ITEMS_KEY, list);
    }

    @SubscribeEvent
    public static void onPlayerClone(PlayerEvent.Clone event) {
        if (!event.isWasDeath()) return;

        CompoundTag oldData = event.getOriginal().getPersistentData();
        if (!oldData.contains(SAVED_ITEMS_KEY)) return;

        Player respawned = event.getEntity();
        HolderLookup.Provider registries = respawned.level().registryAccess();
        ListTag list = oldData.getList(SAVED_ITEMS_KEY, CompoundTag.TAG_COMPOUND);

        for (int i = 0; i < list.size(); i++) {
            ItemStack.parse(registries, list.getCompound(i)).ifPresent(stack -> {
                if (stack.isEmpty()) return;
                if (!respawned.getInventory().add(stack)) {
                    respawned.spawnAtLocation(stack);
                }
            });
        }

        oldData.remove(SAVED_ITEMS_KEY);
    }
}
