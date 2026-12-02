package net.scruffy.dermicraft.module;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;
import net.scruffy.dermicraft.datagen.datamaps.ModDataMaps;
import net.scruffy.dermicraft.hazard.HazardProfile;
import net.scruffy.dermicraft.interfaces.IHaveModules;
import net.scruffy.dermicraft.property.CapacityModuleProperties;
import net.scruffy.dermicraft.property.WorkSpeedModuleProperties;

import java.util.ArrayList;
import java.util.List;

/**
 * The one copy of every module calculation that works on a list of stacks, whichever host the stacks came from. Each numeric
 * kind reads its own data map for one module's number and its {@link ModuleKind#getStacking() stacking rule} for how the
 * numbers combine.
 */
public final class ModuleMath {

    private ModuleMath() {}

    /** One Work Speed Module's multiplier minus 1 (its own bonus), or null if the stack is not one. */
    private static Float getWorkSpeedBonus(ItemStack module) {
        if (!ModuleKind.WORK_SPEED.isOfKind(module)) return null;
        WorkSpeedModuleProperties properties = BuiltInRegistries.ITEM.wrapAsHolder(module.getItem())
                .getData(ModDataMaps.WORK_SPEED_MODULE_PROPERTIES);
        return properties == null ? null : properties.speedMultiplier() - 1f;
    }

    /** The combined multiplier of every Work Speed Module in {@code modules}: 1 with none. */
    public static float workSpeedMultiplier(List<ItemStack> modules) {
        List<Float> bonuses = new ArrayList<>();
        for (ItemStack module : modules) {
            Float bonus = getWorkSpeedBonus(module);
            if (bonus != null) bonuses.add(bonus);
        }
        return 1f + (float) ModuleKind.WORK_SPEED.getStacking().combine(bonuses);
    }

    /** One Capacity Module's mB, or 0 if the stack is empty or not one. */
    public static int capacityOf(ItemStack module) {
        if (module.isEmpty()) return 0;
        CapacityModuleProperties props = BuiltInRegistries.ITEM.wrapAsHolder(module.getItem())
                .getData(ModDataMaps.CAPACITY_MODULE_PROPERTIES);
        return props == null ? 0 : props.bonusAmount();
    }

    /** The combined mB of every Capacity Module in {@code modules}. */
    public static int capacityBonus(List<ItemStack> modules) {
        List<Integer> bonuses = new ArrayList<>();
        for (ItemStack module : modules) {
            int bonus = capacityOf(module);
            if (bonus != 0) bonuses.add(bonus);
        }
        return (int) Math.round(ModuleKind.CAPACITY.getStacking().combine(bonuses));
    }

    /** {@code base} plus every hazard kind a Safety Module in {@code modules} grants (it only ever adds). */
    public static HazardProfile installedHazardProfile(HazardProfile base, List<ItemStack> modules) {
        HazardProfile profile = base;
        for (ItemStack module : modules) {
            profile = IHaveModules.installedHazardProfile(profile, module);
        }
        return profile;
    }
}
