package net.scruffy.dermicraft.module;

import net.minecraft.world.item.ItemStack;
import net.scruffy.dermicraft.hazard.HazardProfile;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Anything that holds modules: a machine's Module slots or a gadget's loadout. A host says which modules it holds and which
 * {@link ModuleKind}s it supports; everything else (has, find, accepts, the stacked numbers) is written once, here and in
 * {@link ModuleMath}. A new host implements the two abstract methods and gets the rest.
 *
 * <p>Method names carry "Installed" where a machine already has a method of the plain name (a machine's own
 * {@code getCapacityBonus} and {@code workSpeedMultiplier} hooks), so a machine can implement this without a clash.
 */
public interface IModuleHost {

    /** Every module stack in the host's general Module slots (empty slots may be included). */
    List<ItemStack> getModules();

    /** The kinds this host does something with. A module of any other kind is not accepted. */
    Set<ModuleKind> getSupportedModuleKinds();

    /** Whether a slot of this host takes this stack: it is a module of a kind the host supports. */
    default boolean acceptsModule(ItemStack stack) {
        for (ModuleKind kind : getSupportedModuleKinds()) {
            if (kind.isOfKind(stack)) return true;
        }
        return false;
    }

    /** The installed modules of one kind, so any effect can read its own data map off them. */
    default List<ItemStack> getModules(ModuleKind kind) {
        List<ItemStack> found = new ArrayList<>();
        for (ItemStack stack : getModules()) {
            if (kind.isOfKind(stack)) found.add(stack);
        }
        return found;
    }

    default boolean hasModule(ModuleKind kind) {
        for (ItemStack stack : getModules()) {
            if (kind.isOfKind(stack)) return true;
        }
        return false;
    }

    /** The index (in {@link #getModules()}) of the first module of this kind, or -1. */
    default int findModuleIndex(ModuleKind kind) {
        List<ItemStack> all = getModules();
        for (int i = 0; i < all.size(); i++) {
            if (kind.isOfKind(all.get(i))) return i;
        }
        return -1;
    }

    /** The speed multiplier every installed Work Speed Module gives together (1 with none), by the kind's stacking rule. */
    default float getInstalledWorkSpeedMultiplier() {
        return ModuleMath.workSpeedMultiplier(getModules());
    }

    /** The mB every installed Capacity Module adds together, by the kind's stacking rule. */
    default int getInstalledCapacityBonus() {
        return ModuleMath.capacityBonus(getModules());
    }

    /** {@code base} plus every hazard kind the installed Safety Modules grant. */
    default HazardProfile getInstalledHazardProfile(HazardProfile base) {
        return ModuleMath.installedHazardProfile(base, getModules());
    }

    /**
     * Pays {@code steps} fuel steps for a module acting; false when the host cannot pay. Each host defines what its fuel is (a
     * farm machine burns from its fuel tank); the default is a host with no fuel, where modules act for free.
     */
    default boolean spendModuleFuel(float steps) {
        return true;
    }

    /** Pays what this one module costs per event (the module fuel data map); a free module always succeeds. */
    default boolean trySpendModuleFuel(ItemStack module) {
        float cost = ModuleFuel.getPerEvent(module);
        return cost <= 0f || spendModuleFuel(cost);
    }

    /** Whether an installed Ward Module grants this protection (the host still has to enforce it). */
    default boolean grantsProtection(WardProtection protection) {
        for (ItemStack module : getModules(ModuleKind.WARD)) {
            if (WardProtection.grants(module, protection)) return true;
        }
        return false;
    }

    /** Uses the protection once: the first installed Ward Module granting it that the host can pay for pays its per-event fuel. */
    default boolean tryUseProtection(WardProtection protection) {
        for (ItemStack module : getModules(ModuleKind.WARD)) {
            if (WardProtection.grants(module, protection) && trySpendModuleFuel(module)) return true;
        }
        return false;
    }

    /** Pays once for every installed module of a kind together (the sum of their per-event costs). */
    default boolean trySpendModuleFuel(ModuleKind kind) {
        float cost = 0f;
        for (ItemStack module : getModules(kind)) cost += ModuleFuel.getPerEvent(module);
        return cost <= 0f || spendModuleFuel(cost);
    }
}
