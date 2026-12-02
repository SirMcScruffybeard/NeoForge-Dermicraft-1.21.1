package net.scruffy.dermicraft.module;

import net.minecraft.world.phys.AABB;

/**
 * A module host whose modules act on a region of the world rather than only on the host itself (Mr. Hunter's Gates and
 * Enderdiction Module act on the box it works). A machine that implements this is registered with {@link AreaModuleHosts} while
 * it is loaded, so an event handler can find the hosts covering a point without scanning every block entity.
 */
public interface IAreaModuleHost extends IModuleHost {

    /** The region the host's modules act on, in world coordinates. */
    AABB getModuleArea();
}
