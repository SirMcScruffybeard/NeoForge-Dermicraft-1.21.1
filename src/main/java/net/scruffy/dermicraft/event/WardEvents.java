package net.scruffy.dermicraft.event;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.projectile.LargeFireball;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.SmallFireball;
import net.minecraft.world.entity.projectile.WitherSkull;
import net.minecraft.world.item.FireChargeItem;
import net.minecraft.world.item.FlintAndSteelItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.EntityMobGriefingEvent;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.ExplosionEvent;
import net.scruffy.dermicraft.block.entity.custom.base.AbstractFarmBlockEntity;
import net.scruffy.dermicraft.main.Dermicraft;
import net.scruffy.dermicraft.module.AreaModuleHosts;
import net.scruffy.dermicraft.module.IAreaModuleHost;
import net.scruffy.dermicraft.module.WardProtection;

/**
 * The effects of the Ward Modules. Every handler asks one question, {@link #isWarded}: does a host whose area covers this point
 * have an installed Ward Module granting the protection, and can it pay that module's per-event fuel. Which modules grant what
 * comes from the {@code ward_module} data map; the handlers here are the code each {@link WardProtection} stands for.
 *
 * <p>The Fire Ward's sweep for fire already burning lives in {@link AbstractFarmBlockEntity}; its hand-lit exemption is fed from
 * {@link #onRightClickBlock}.
 */
@EventBusSubscriber(modid = Dermicraft.MOD_ID)
public class WardEvents {

    private WardEvents() {}

    /** Whether a host covering the point protects against this, paying for it. Server only. */
    private static boolean isWarded(Level level, double x, double y, double z, WardProtection protection) {
        if (level.isClientSide) return false;
        for (IAreaModuleHost host : AreaModuleHosts.findAt(level.dimension(), x, y, z)) {
            if (host.tryUseProtection(protection)) return true;
        }
        return false;
    }

    private static boolean isWarded(Level level, Vec3 at, WardProtection protection) {
        return isWarded(level, at.x, at.y, at.z, protection);
    }

    private static boolean isWither(Entity entity) {
        return entity instanceof WitherBoss || entity instanceof WitherSkull;
    }

    /**
     * Explosions of mobs, cancelled whole (a creeper that would have blown up just disappears, with no loot salvaged). One caused
     * by the Wither (its spawn blast or its skulls) is the Wither protection's, never the Explosion one. A player's TNT is neither.
     */
    @SubscribeEvent
    public static void onExplosionStart(ExplosionEvent.Start event) {
        Explosion explosion = event.getExplosion();
        Entity direct = explosion.getDirectSourceEntity();
        LivingEntity indirect = explosion.getIndirectSourceEntity();

        WardProtection protection;
        if (isWither(direct) || indirect instanceof WitherBoss) {
            protection = WardProtection.WITHER;
        } else if (direct instanceof Mob || indirect instanceof Mob) {
            protection = WardProtection.EXPLOSION;
        } else {
            return;
        }
        if (isWarded(event.getLevel(), explosion.center(), protection)) event.setCanceled(true);
    }

    /** Every "may this mob change blocks" check. The Wither asks the Wither protection, every other mob the Mob Grief one. */
    @SubscribeEvent
    public static void onMobGriefing(EntityMobGriefingEvent event) {
        Entity entity = event.getEntity();
        if (entity == null || !event.canGrief() || !(entity instanceof Mob)) return;
        WardProtection protection = entity instanceof WitherBoss ? WardProtection.WITHER : WardProtection.MOB_GRIEF;
        if (isWarded(entity.level(), entity.position(), protection)) event.setCanGrief(false);
    }

    @SubscribeEvent
    public static void onFarmlandTrample(BlockEvent.FarmlandTrampleEvent event) {
        LevelAccessor accessor = event.getLevel();
        if (!(accessor instanceof Level level)) return;
        BlockPos pos = event.getPos();
        // Anything that tramples is stopped, players included. The farmland itself may sit just under the machine's work layer
        // (the crops' layer), so the block above and the trampler's own position count as inside the area too.
        Entity trampler = event.getEntity();
        boolean covered = isWarded(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, WardProtection.FARMLAND_TRAMPLE)
                || isWarded(level, pos.getX() + 0.5, pos.getY() + 1.5, pos.getZ() + 0.5, WardProtection.FARMLAND_TRAMPLE)
                || (trampler != null && isWarded(level, trampler.position(), WardProtection.FARMLAND_TRAMPLE));
        if (covered) event.setCanceled(true);
    }

    /** Fireballs fired by mobs (both the ghast's and the blaze's) are stopped where they land: no damage, no ignition, no fire. */
    @SubscribeEvent
    public static void onProjectileImpact(ProjectileImpactEvent event) {
        Projectile projectile = event.getProjectile();
        if (!(projectile instanceof SmallFireball) && !(projectile instanceof LargeFireball)) return;
        if (!(projectile.getOwner() instanceof Mob)) return;
        if (isWarded(projectile.level(), event.getRayTraceResult().getLocation(), WardProtection.FIRE)) {
            event.setCanceled(true);
            projectile.discard();
        }
    }

    /** Lightning no player called down (channeling is the player's) never appears inside a Fire Ward's area. */
    @SubscribeEvent
    public static void onEntityJoinLevel(EntityJoinLevelEvent event) {
        if (!(event.getEntity() instanceof LightningBolt bolt) || bolt.getCause() != null) return;
        if (isWarded(event.getLevel(), bolt.position(), WardProtection.FIRE)) event.setCanceled(true);
    }

    /** A fire lit by hand (flint and steel, fire charge) is the player's own, so the Fire Ward's sweep leaves that spot alone. */
    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        Level level = event.getLevel();
        if (level.isClientSide) return;
        ItemStack held = event.getItemStack();
        if (!(held.getItem() instanceof FlintAndSteelItem) && !(held.getItem() instanceof FireChargeItem)) return;
        if (event.getFace() == null) return;
        BlockPos lit = event.getPos().relative(event.getFace());
        for (IAreaModuleHost host : AreaModuleHosts.findAt(level.dimension(), lit.getX() + 0.5, lit.getY() + 0.5, lit.getZ() + 0.5)) {
            if (host instanceof AbstractFarmBlockEntity farm) farm.noteHandLitFire(lit);
        }
    }
}
