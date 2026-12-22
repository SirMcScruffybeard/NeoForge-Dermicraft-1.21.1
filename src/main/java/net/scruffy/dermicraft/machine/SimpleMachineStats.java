package net.scruffy.dermicraft.machine;

import net.scruffy.dermicraft.component.EvolutionStateData;
import org.jetbrains.annotations.Nullable;

/**
 * Stats for the simple (fueled) machines: Masticator, Effluentcer, Metastasizer, Mutator, Render Furnace,
 * Render Kiln, Grafting Table and the Drooling family. Every method takes the machine's
 * {@link EvolutionStateData} and returns the stat for its tier; past L4 a stat is its L4 value plus the
 * Overgrowth percentage of that value per Overgrowth level (see {@link StatTable}); Module slots do not
 * grow. Values come from {@link StatConfig}'s current snapshot (the server config once it is loaded,
 * the {@link StatDefaults} otherwise), so a config change reaches every caller without changing any of
 * them. See "Stat table for the L levels" in
 * {@code dermicraft-machine-notes.md}. Each stat takes the machine asking (null for the shared value): a machine with
 * its own section in the config uses its overrides where it has them.
 */
public final class SimpleMachineStats {

    private SimpleMachineStats() {}

    private static double value(double[] table, EvolutionStateData state) {
        return StatTable.at(table, state.tier(), state.overgrowth(), StatConfig.getCurrent().overgrowthPercent());
    }

    /** Tier processing speed multiplier; multiplies with the fuel's speed and the Work Speed Modules. */
    public static float getSpeedMultiplier(@Nullable MachineStatKey machine, EvolutionStateData state) {
        return (float) value(StatConfig.getCurrent().speedFor(machine), state);
    }

    /** Tier multiplier on fuel spent per cycle (grows at half the rate of speed, so higher tiers are mildly more efficient per item). */
    public static float getFuelUseMultiplier(@Nullable MachineStatKey machine, EvolutionStateData state) {
        return (float) value(StatConfig.getCurrent().fuelUseFor(machine), state);
    }

    /** Items per second the machine may auto-push; fractional, so callers keep a running budget. */
    public static double getItemTransferPerSecond(EvolutionStateData state) {
        return value(StatConfig.getCurrent().itemTransfer(), state);
    }

    /** Millibuckets per second the machine may auto-push. */
    public static int getFluidTransferPerSecond(EvolutionStateData state) {
        return StatTable.toInt(value(StatConfig.getCurrent().fluidTransfer(), state));
    }

    /** Maximum machine health; doubles per tier. */
    public static int getMaxHealth(@Nullable MachineStatKey machine, EvolutionStateData state) {
        return StatTable.toInt(value(StatConfig.getCurrent().maxHealthFor(machine), state));
    }

    /** Per-tank fluid capacity in mB. */
    public static int getTankCapacityMb(@Nullable MachineStatKey machine, EvolutionStateData state) {
        return StatTable.toInt(value(StatConfig.getCurrent().tankCapacityMbFor(machine), state));
    }

    /** Millibuckets per second a Drooling machine makes with no input. */
    public static int getPassiveYieldPerSecond(@Nullable MachineStatKey machine, EvolutionStateData state) {
        return StatTable.toInt(value(StatConfig.getCurrent().passiveYieldFor(machine), state));
    }

    /** General Module slots (the dedicated Evolution slot is separate and always present); Overgrowth adds none. */
    public static int getModuleSlots(@Nullable MachineStatKey machine, EvolutionStateData state) {
        return StatConfig.getCurrent().moduleSlotsFor(machine)[state.tier() - 1];
    }

    /** The largest width or length a farm machine's field may have at this tier: odd, and Overgrowth adds none (past L4 it
     * stays at the L4 value, since the Field tab draws the field and an unbounded size would not fit). */
    public static int getMaxFieldSize(@Nullable MachineStatKey machine, EvolutionStateData state) {
        return StatTable.toInt(StatConfig.getCurrent().fieldSizeFor(machine)[state.tier() - 1]) | 1;
    }

    /** The tallest work volume a farm machine may have at this tier, in blocks; Overgrowth adds none. */
    public static int getMaxFieldHeight(@Nullable MachineStatKey machine, EvolutionStateData state) {
        return Math.max(1, StatTable.toInt(StatConfig.getCurrent().fieldHeightFor(machine)[state.tier() - 1]));
    }

    /** Slots in a farm machine's input row (seeds, saplings or feed) at this tier, 0 to 12 (three rows of four); Overgrowth adds none. */
    public static int getInputSlots(@Nullable MachineStatKey machine, EvolutionStateData state) {
        if (machine != null && !machine.hasInputRow()) return 0;
        return Math.max(0, Math.min(12, StatTable.toInt(StatConfig.getCurrent().inputSlotsFor(machine)[state.tier() - 1])));
    }

    /** How many logs Mr. Logger fells for one fuel step (a server config number, the same at every tier). */
    public static int getLogsPerFuelStep() {
        return Math.max(1, StatTable.toInt(StatConfig.getCurrent().logsPerFuelStep()));
    }

    /** Damage Mr. Hunter deals with each hit at this tier, in half hearts; Overgrowth adds to it like any numeric stat. */
    public static float getHunterDamage(EvolutionStateData state) {
        return (float) value(StatConfig.getCurrent().hunterDamage(), state);
    }

    /** How many mobs Mr. Hunter hits in one work cycle at this tier (one hit each, nearest first); at least 1. */
    public static int getHunterHitsPerCycle(EvolutionStateData state) {
        return Math.max(1, StatTable.toInt(value(StatConfig.getCurrent().hunterHitsPerCycle(), state)));
    }

    /** The most hostile mobs Mr. Hunter's bait lets stand in its field at this tier (the player may set it lower). */
    public static int getHunterPopulationCap(EvolutionStateData state) {
        return Math.max(0, StatTable.toInt(value(StatConfig.getCurrent().hunterPopulationCap(), state)));
    }

    /** Durability a Mr. Hunter hit takes from its weapon. */
    public static int getHunterWeaponWearPerHit() {
        return Math.max(1, StatTable.toInt(StatConfig.getCurrent().hunterWeaponWearPerHit()));
    }

    /** How many fuel steps each of Mr. Hunter's hits costs (a server config number, the same at every tier). */
    public static float getHunterFuelStepsPerHit() {
        return (float) StatConfig.getCurrent().hunterFuelStepsPerHit();
    }

    /** Ticks before Mr. Shepherd can take the same product from the same animal again (server config). */
    public static long getShepherdHarvestCooldownTicks() {
        return Math.round(StatConfig.getCurrent().shepherdHarvestCooldownSeconds() * 20);
    }

    /** How many leaves make one round of tool wear for Mr. Logger (server config). */
    public static int getLoggerLeafWearLeaves() {
        return (int) StatConfig.getCurrent().loggerLeafWearLeaves();
    }

    /** The durability (or items) each round of leaf wear costs (server config). */
    public static int getLoggerLeafWearDurability() {
        return (int) StatConfig.getCurrent().loggerLeafWearDurability();
    }

    /** The furthest a farm machine's field may sit from it at this tier; Overgrowth adds none. */
    public static int getMaxFieldDistance(@Nullable MachineStatKey machine, EvolutionStateData state) {
        return Math.max(1, StatTable.toInt(StatConfig.getCurrent().fieldDistanceFor(machine)[state.tier() - 1]));
    }

    /** HP a processing machine loses per 10-tick cycle with no fuel; flat, does not scale with tier. */
    public static int getHungerDamagePerCycle() {
        return StatConfig.getCurrent().hungerDamagePerCycle();
    }

    /** How several Work Speed Modules combine (the server config; see ModuleKind#getStacking). */
    public static net.scruffy.dermicraft.module.StackingRule getWorkSpeedStacking() {
        return StatConfig.getCurrent().workSpeedStacking();
    }

    /** How several Capacity Modules combine (the server config; see ModuleKind#getStacking). */
    public static net.scruffy.dermicraft.module.StackingRule getCapacityStacking() {
        return StatConfig.getCurrent().capacityStacking();
    }

    /** Processing speed with no fuel; flat, independent of tier speed (about one progress tick per cycle). */
    public static float getUnfueledSpeed() {
        return StatConfig.getCurrent().unfueledSpeed();
    }
}
