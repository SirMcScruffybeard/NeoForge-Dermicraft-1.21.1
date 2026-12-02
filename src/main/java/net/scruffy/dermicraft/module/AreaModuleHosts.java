package net.scruffy.dermicraft.module;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.scruffy.dermicraft.main.Dermicraft;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * The loaded {@link IAreaModuleHost}s by dimension. {@code MachineBaseBlockEntity} registers a host when it loads and removes it
 * when it is removed or its chunk unloads, so any module that acts in the world (a spawn veto, a teleport lock, a stealth field)
 * asks {@link #findAt} instead of keeping a registry of its own. Everything here runs on the server thread, so no locking.
 */
@EventBusSubscriber(modid = Dermicraft.MOD_ID)
public final class AreaModuleHosts {

    private static final Map<ResourceKey<Level>, Set<IAreaModuleHost>> HOSTS = new HashMap<>();

    private AreaModuleHosts() {}

    public static void register(IAreaModuleHost host, ResourceKey<Level> dimension) {
        HOSTS.computeIfAbsent(dimension, key -> new HashSet<>()).add(host);
    }

    public static void unregister(IAreaModuleHost host, ResourceKey<Level> dimension) {
        Set<IAreaModuleHost> set = HOSTS.get(dimension);
        if (set != null) set.remove(host);
    }

    /** Every loaded host of a dimension whose area contains the point. */
    public static List<IAreaModuleHost> findAt(ResourceKey<Level> dimension, double x, double y, double z) {
        Set<IAreaModuleHost> set = HOSTS.get(dimension);
        if (set == null || set.isEmpty()) return List.of();
        List<IAreaModuleHost> found = new ArrayList<>();
        for (IAreaModuleHost host : set) {
            if (host.getModuleArea().contains(x, y, z)) found.add(host);
        }
        return found;
    }

    /** Whether any host covering the point has a module of this kind installed. */
    public static boolean hasModuleAt(ResourceKey<Level> dimension, double x, double y, double z, ModuleKind kind) {
        for (IAreaModuleHost host : findAt(dimension, x, y, z)) {
            if (host.hasModule(kind)) return true;
        }
        return false;
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        HOSTS.clear();
    }
}
