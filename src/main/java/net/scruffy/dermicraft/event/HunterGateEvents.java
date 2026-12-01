package net.scruffy.dermicraft.event;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.FinalizeSpawnEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.scruffy.dermicraft.block.entity.custom.MrHunterBlockEntity;
import net.scruffy.dermicraft.main.Dermicraft;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Keeps the loaded Mr. Hunters by dimension and lets their Gate modules veto natural spawns in their boxes.
 *
 * <p>Only natural spawns are vetoed ({@link MobSpawnType#NATURAL}); spawner blocks, spawn eggs, structures, patrols and the
 * Hunter's own bait spawns (all other spawn types) are left alone. Only hostile ({@link Enemy}) mobs are vetoed, so a farm
 * beside the Hunter keeps its animals. All of this runs on the server thread, so the registry needs no locking.
 */
@EventBusSubscriber(modid = Dermicraft.MOD_ID)
public class HunterGateEvents {

    private static final Map<ResourceKey<Level>, Set<MrHunterBlockEntity>> HUNTERS = new HashMap<>();

    private HunterGateEvents() {}

    public static void register(MrHunterBlockEntity hunter, ResourceKey<Level> dimension) {
        HUNTERS.computeIfAbsent(dimension, key -> new HashSet<>()).add(hunter);
    }

    public static void unregister(MrHunterBlockEntity hunter, ResourceKey<Level> dimension) {
        Set<MrHunterBlockEntity> set = HUNTERS.get(dimension);
        if (set != null) set.remove(hunter);
    }

    /** The loaded Hunters of a dimension (empty if none). */
    public static Set<MrHunterBlockEntity> getHunters(ResourceKey<Level> dimension) {
        Set<MrHunterBlockEntity> set = HUNTERS.get(dimension);
        return set == null ? Set.of() : set;
    }

    @SubscribeEvent
    public static void onFinalizeSpawn(FinalizeSpawnEvent event) {
        if (event.getSpawnType() != MobSpawnType.NATURAL) return;
        Entity mob = event.getEntity();
        if (!(mob instanceof Enemy)) return;

        Set<MrHunterBlockEntity> hunters = HUNTERS.get(event.getLevel().getLevel().dimension());
        if (hunters == null || hunters.isEmpty()) return;

        for (MrHunterBlockEntity hunter : hunters) {
            if (hunter.blocksNaturalSpawn(mob.getType(), event.getX(), event.getY(), event.getZ())) {
                event.setSpawnCancelled(true);
                return;
            }
        }
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        HUNTERS.clear();
    }
}
