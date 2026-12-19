package net.scruffy.dermicraft.module;

import net.minecraft.world.item.ItemStack;
import net.scruffy.dermicraft.datagen.datamaps.ModDataMaps;
import net.scruffy.dermicraft.property.ModuleFuelProperties;

/** Reads what a module costs in fuel from the module fuel data map (see {@link ModuleFuelProperties}). */
public final class ModuleFuel {

    private ModuleFuel() {}

    /** The fuel steps this module costs each time it acts; 0 when it has no entry (or the stack is empty). */
    public static float getPerEvent(ItemStack module) {
        if (module.isEmpty()) return 0f;
        ModuleFuelProperties data = module.getItemHolder().getData(ModDataMaps.MODULE_FUEL);
        return data == null ? 0f : data.perEvent();
    }
}
