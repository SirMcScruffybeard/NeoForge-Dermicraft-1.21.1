package net.scruffy.dermicraft.module;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandlerModifiable;
import net.scruffy.dermicraft.component.BulkItemData;
import net.scruffy.dermicraft.component.BulkSlot;
import net.scruffy.dermicraft.hazard.HazardProfile;
import net.scruffy.dermicraft.interfaces.IHaveItemData;
import net.scruffy.dermicraft.interfaces.IHaveModules;

import java.util.List;
import java.util.Set;
import java.util.function.BooleanSupplier;
import java.util.function.IntSupplier;
import java.util.function.Supplier;

/**
 * Everything one gadget needs to carry a module loadout, in one place: the component that stores it, the slot count, where the
 * slots sit on the swap panel, and the {@link ModuleKind}s the gadget supports. A gadget declares one of these as a constant and
 * implements {@link IModuleGadget}; the panel code, the has/find/clear helpers, the stacked numbers and the death-persistence
 * event all work from it, so a new gadget copies none of that.
 *
 * <p>The component type is a supplier because components register after the gadget classes load. Each gadget must use its own
 * distinct component type, never a shared one.
 */
public final class GadgetLoadout {

    /** Default pixel gap between slots of a row. */
    public static final int DEFAULT_SLOT_SPACING = 20;

    private final Supplier<? extends DataComponentType<BulkItemData>> componentType;
    private final int slotCount;
    private final int slotX;
    private final int slotY;
    private final int slotSpacing;
    private final Set<ModuleKind> supportedKinds;

    public GadgetLoadout(Supplier<? extends DataComponentType<BulkItemData>> componentType, int slotCount,
                         int slotX, int slotY, int slotSpacing, Set<ModuleKind> supportedKinds) {
        this.componentType = componentType;
        this.slotCount = slotCount;
        this.slotX = slotX;
        this.slotY = slotY;
        this.slotSpacing = slotSpacing;
        this.supportedKinds = Set.copyOf(supportedKinds);
    }

    public DataComponentType<BulkItemData> getComponentType() {
        return componentType.get();
    }

    public int getSlotCount() {
        return slotCount;
    }

    public int getSlotX() {
        return slotX;
    }

    public int getSlotY() {
        return slotY;
    }

    public int getSlotSpacing() {
        return slotSpacing;
    }

    public Set<ModuleKind> getSupportedKinds() {
        return supportedKinds;
    }

    /** The loadout of one gadget stack, as a host. */
    public IModuleHost getHost(ItemStack gadgetStack) {
        return new GadgetModuleHost(gadgetStack, getComponentType(), slotCount, supportedKinds);
    }

    public boolean hasModule(ItemStack gadgetStack, ModuleKind kind) {
        return getHost(gadgetStack).hasModule(kind);
    }

    /** The slot index of the first module of this kind in the gadget's loadout, or -1. */
    public int findModuleSlot(ItemStack gadgetStack, ModuleKind kind) {
        return getHost(gadgetStack).findModuleIndex(kind);
    }

    /** Empties one slot in place (a consumed module). */
    public void clearModuleSlot(ItemStack gadgetStack, int slot) {
        BulkItemData data = gadgetStack.getOrDefault(getComponentType(), BulkItemData.empty(slotCount));
        gadgetStack.set(getComponentType(), data.withSlot(slot, BulkSlot.EMPTY));
    }

    /** The mB every installed Capacity Module adds to this gadget, by the kind's stacking rule. */
    public int getCapacityBonus(ItemStack gadgetStack) {
        return getHost(gadgetStack).getInstalledCapacityBonus();
    }

    /** {@code base} plus every hazard kind the installed Safety Modules grant. */
    public HazardProfile getHazardProfile(ItemStack gadgetStack, HazardProfile base) {
        return getHost(gadgetStack).getInstalledHazardProfile(base);
    }

    /** A live handler over the gadget's loadout, re-reading the stack on every access, taking only supported module kinds. */
    public IItemHandlerModifiable createHandler(Supplier<ItemStack> gadgetStackSupplier) {
        return IHaveItemData.liveHandler(() -> new IHaveItemData.BulkItemHandler(gadgetStackSupplier.get(),
                getComponentType(), slotCount, IHaveModules.DEFAULT_MODULE_SLOT_CAPACITY,
                candidate -> getHost(ItemStack.EMPTY).acceptsModule(candidate)));
    }

    /**
     * The module row for a swap panel: one slot per loadout slot, a Capacity Module locked in place while taking it out would
     * leave the gadget's fluid over what it would then hold ({@code baseCapacity} with {@code currentAmount} held), and
     * {@code onSlotChanged} told whenever a slot really changes.
     */
    public List<Slot> createSlots(Supplier<ItemStack> gadgetStackSupplier, IItemHandlerModifiable handler,
                                  int panelX, int panelY, BooleanSupplier active, Runnable onSlotChanged,
                                  int baseCapacity, IntSupplier currentAmount) {
        return IHaveModules.buildModuleSlots(handler, slotCount, panelX + slotX + 1, panelY + slotY + 1, slotSpacing,
                active, onSlotChanged,
                slot -> IHaveModules.mayRemoveCapacityModule(gadgetStackSupplier.get(), getComponentType(), slotCount,
                        slot, baseCapacity, currentAmount.getAsInt()));
    }
}
