package net.scruffy.dermicraft.event;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityMobGriefingEvent;
import net.neoforged.neoforge.event.entity.EntityTeleportEvent;
import net.scruffy.dermicraft.block.entity.custom.MrHunterBlockEntity;
import net.scruffy.dermicraft.datagen.tag.ModTags;
import net.scruffy.dermicraft.main.Dermicraft;
import net.scruffy.dermicraft.module.AreaModuleHosts;
import net.scruffy.dermicraft.module.IAreaModuleHost;

/**
 * The Enderdiction Module of Mr. Hunter: inside the box of a Hunter that has one, a mob of the
 * {@link ModTags.EntityTypes#ENDERDICTION_AFFECTED} tag cannot teleport (endermen and shulkers both go through NeoForge's
 * {@link EntityTeleportEvent.EnderEntity}) and cannot grief, so an enderman picks up and puts down no blocks (its goals ask
 * {@link EntityMobGriefingEvent} first). Both checks start with the cheap tag test, so other mobs cost nothing.
 */
@EventBusSubscriber(modid = Dermicraft.MOD_ID)
public class HunterEnderdictionEvents {

    private HunterEnderdictionEvents() {}

    @SubscribeEvent
    public static void onEnderTeleport(EntityTeleportEvent.EnderEntity event) {
        LivingEntity mob = event.getEntityLiving();
        if (isHeld(mob)) event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onMobGriefing(EntityMobGriefingEvent event) {
        Entity mob = event.getEntity();
        if (event.canGrief() && isHeld(mob)) event.setCanGrief(false);
    }

    /** Whether a Hunter with an Enderdiction Module holds this mob in its box right now. */
    private static boolean isHeld(Entity mob) {
        if (mob.level().isClientSide || !mob.getType().is(ModTags.EntityTypes.ENDERDICTION_AFFECTED)) return false;
        Vec3 at = mob.position();
        for (IAreaModuleHost host : AreaModuleHosts.findAt(mob.level().dimension(), at.x, at.y, at.z)) {
            if (host instanceof MrHunterBlockEntity hunter && hunter.enderdicts(mob.getType())) return true;
        }
        return false;
    }
}
