package net.scruffy.dermicraft.module;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.item.ItemStack;
import net.scruffy.dermicraft.component.BulkItemData;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * A gadget's module loadout seen as a host. A gadget item keeps no state of its own (the loadout is a {@link BulkItemData}
 * component on each stack), so this is a small view built on demand around one stack, its component type, its slot count and
 * the kinds the gadget supports.
 */
public record GadgetModuleHost(ItemStack gadgetStack, DataComponentType<BulkItemData> componentType,
                               int slotCount, Set<ModuleKind> supportedKinds) implements IModuleHost {

    @Override
    public List<ItemStack> getModules() {
        BulkItemData data = gadgetStack.getOrDefault(componentType, BulkItemData.empty(slotCount));
        List<ItemStack> modules = new ArrayList<>(slotCount);
        for (int i = 0; i < slotCount; i++) {
            modules.add(data.slot(i).asDisplayStack());
        }
        return modules;
    }

    @Override
    public Set<ModuleKind> getSupportedModuleKinds() {
        return supportedKinds;
    }
}
