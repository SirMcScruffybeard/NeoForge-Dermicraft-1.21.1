package net.scruffy.dermicraft.event;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.monster.Enemy;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.FinalizeSpawnEvent;
import net.scruffy.dermicraft.block.entity.custom.MrHunterBlockEntity;
import net.scruffy.dermicraft.main.Dermicraft;
import net.scruffy.dermicraft.module.AreaModuleHosts;
import net.scruffy.dermicraft.module.IAreaModuleHost;

/**
 * Lets the Gate modules of Mr. Hunter veto natural spawns in its box. The Hunters covering a point come from
 * {@link AreaModuleHosts}.
 *
 * <p>Only natural spawns are vetoed ({@link MobSpawnType#NATURAL}); spawner blocks, spawn eggs, structures, patrols and the
 * Hunter's own bait spawns (all other spawn types) are left alone. Only hostile ({@link Enemy}) mobs are vetoed, so a farm
 * beside the Hunter keeps its animals.
 */
@EventBusSubscriber(modid = Dermicraft.MOD_ID)
public class HunterGateEvents {

    private HunterGateEvents() {}

    @SubscribeEvent
    public static void onFinalizeSpawn(FinalizeSpawnEvent event) {
        if (event.getSpawnType() != MobSpawnType.NATURAL) return;
        Entity mob = event.getEntity();
        if (!(mob instanceof Enemy)) return;

        for (IAreaModuleHost host : AreaModuleHosts.findAt(event.getLevel().getLevel().dimension(),
                event.getX(), event.getY(), event.getZ())) {
            if (host instanceof MrHunterBlockEntity hunter && hunter.blocksNaturalSpawn(mob.getType())) {
                event.setSpawnCancelled(true);
                return;
            }
        }
    }
}
