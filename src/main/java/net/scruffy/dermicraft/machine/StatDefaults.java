package net.scruffy.dermicraft.machine;

import net.scruffy.dermicraft.component.EvolutionStateData;

/**
 * Hardcoded default stats, indexed by tier (0 = L1 ... 3 = L4). Package-private: only the stat classes
 * ({@link SimpleMachineStats}, {@link SkinTankStats}, {@link CrawStats}) read them (the arrays are
 * mutable). These stay as the safety net when a server config exists: an unloaded or invalid config
 * falls back to them. Values are the decided table in the machine notes; capacities are in millibuckets
 * (tanks) or stacks (Craw), transfer rates per second.
 */
final class StatDefaults {

    private StatDefaults() {}

    // ---- Shared by simple machines and the storage that auto-pushes ----
    static final double[] ITEM_TRANSFER = {4, 8, 16, 32};       // items per second
    static final double[] FLUID_TRANSFER = {1000, 2000, 4000, 8000}; // mB per second
    static final int[] MODULE_SLOTS = {1, 2, 3, 4};              // general slots, no Overgrowth growth

    // ---- Simple machines ----
    static final double[] SIMPLE_MACHINE_SPEED = {1, 2, 4, 8};
    static final double[] SIMPLE_MACHINE_FUEL_USE = {1, 1.5, 2.25, 3.375};
    static final double[] SIMPLE_MACHINE_MAX_HEALTH = {200, 400, 800, 1600};
    static final double[] SIMPLE_MACHINE_TANK_CAPACITY_MB = {5000, 10000, 20000, 40000};

    // ---- Drooling family ----
    static final double[] SIMPLE_MACHINE_PASSIVE_YIELD = {4, 8, 16, 32};   // mB per second with no input, per tier

    // ---- Storage ----
    static final double[] SKIN_TANK_CAPACITY_MB = {10000, 20000, 40000, 80000};
    static final double[] CRAW_STACKS = {10, 20, 40, 80};
    static final double[] FIELD_SIZE = {9, 13, 17, 21};          // largest width or length of a farm machine's field, odd, per tier (Overgrowth adds none)
    static final double[] INPUT_SLOTS = {3, 6, 9, 12};           // slots in a farm machine's input row (seeds, saplings, feed), per tier: three rows of four at most
    static final double LOGS_PER_FUEL_STEP = 8;                   // logs Mr. Logger fells for one fuel step
    static final double[] HUNTER_DAMAGE = {8, 12, 16, 24};        // damage per Mr. Hunter hit per tier, in half hearts: a 20 HP mob falls in 3, 2, 2, 1 hits
    static final double[] HUNTER_HITS_PER_CYCLE = {1, 2, 3, 4};   // mobs Mr. Hunter hits per work cycle per tier
    static final double HUNTER_FUEL_STEPS_PER_HIT = 1;            // fuel steps each Mr. Hunter hit costs
    static final double[] HUNTER_POPULATION_CAP = {4, 8, 12, 16}; // most hostile mobs Mr. Hunter's bait will let stand in its field, per tier
    static final double HUNTER_WEAPON_WEAR_PER_HIT = 1;           // durability a Hunter hit takes from its weapon
    static final double SHEPHERD_HARVEST_COOLDOWN_SECONDS = 300;  // per animal, per product: milk and stew (wool regrows on its own)
    static final double LOGGER_LEAF_WEAR_LEAVES = 1;              // this many leaves harvested with a required tool...
    static final double LOGGER_LEAF_WEAR_DURABILITY = 1;          // ...cost this much of its durability
    // How several modules of one kind combine (see ModuleKind#getStacking): Work Speed halves each next module, capacity just adds.
    static final net.scruffy.dermicraft.module.StackingRule WORK_SPEED_STACKING = new net.scruffy.dermicraft.module.StackingRule(net.scruffy.dermicraft.module.StackingMode.DIMINISHING, 0.5);
    static final net.scruffy.dermicraft.module.StackingRule CAPACITY_STACKING = new net.scruffy.dermicraft.module.StackingRule(net.scruffy.dermicraft.module.StackingMode.ADD, 1.0);
    static final double[] FIELD_DISTANCE = {8, 12, 16, 20};
    static final double[] FIELD_HEIGHT = {9, 13, 17, 21};        // tallest a farm machine's work volume may be, per tier (Overgrowth adds none)      // furthest a farm machine's field may sit from it, per tier

    // ---- Single values ----
    static final double OVERGROWTH_PERCENT = 5;                  // of the L4 value, per level, for every numeric stat
    static final int HUNGER_DAMAGE_PER_CYCLE = 1;
    static final float UNFUELED_SPEED = 0.1f;

    static final int OVERGROWTH_MAX_LEVEL = EvolutionStateData.MAX_OVERGROWTH;

    // ---- Evolution times, in seconds of real time (see EvolutionStats) ----
    static final double[] EVOLUTION_TIER_SECONDS = {600, 1200, 2400};      // to L2, to L3, to L4
    static final double EVOLUTION_HAZARD_NEW_SECONDS = 600;                // adding a hazard family
    static final double EVOLUTION_HAZARD_UPGRADE_SECONDS = 300;            // Mild to Severe in a family already held
    static final double EVOLUTION_OVERGROWTH_SECONDS = 2400;               // reaching O1
    static final double EVOLUTION_OVERGROWTH_GROWTH_PERCENT = 10;          // each further level adds this percent of the O1 time
    static final double EVOLUTION_COUNTDOWN_SECONDS = 5;                   // cancel window for blocks that do not process

    // ---- Hazard penalties on machines (see HazardEffects); placeholders until tested in play ----
    static final double THERMAL_DAMAGE_MODIFIER = 0.5;                     // HP per cycle = this x |fluid temperature - reference| / 100
    static final int THERMAL_REFERENCE_TEMPERATURE = 300;                  // the temperature of an ordinary fluid (water), in kelvin
    static final int THERMAL_SAFE_RANGE = 50;                              // kelvin either side of the reference that does no damage
    static final int WORLD_FREEZE_AT_OR_BELOW = 250;                       // a placed Dermicraft fluid at or below this (kelvin) freezes water and grows snow
    static final int WORLD_BURN_AT_OR_ABOVE = 400;                         // a placed Dermicraft fluid at or above this melts ice and snow, scorches blocks and ignites entities
    // Intensity bands for the numeric hazards: mild runs mildStart to severeStart, severe runs severeStart to max.
    static final HazardBand RADIATION_BAND = new HazardBand(1, 100, 200);
    static final double RADIATION_EFFECT_MODIFIER = 1.0;                   // scales the Radiation fuel surcharge and HP loss; 0 turns it off
    static final double BIOHAZARD_EFFECT_MODIFIER = 1.0;                   // scales the Biohazard slowdown (x0.5 speed and healing at full strength); 0 turns it off
    static final double METAPHYSICAL_EFFECT_MODIFIER = 1.0;                // scales the Metaphysical randomness (speed, fuel use, HP swings); 0 turns it off
    static final HazardBand BIOHAZARD_BAND = new HazardBand(1, 100, 100);  // one band only, so severeStart equals max
    static final HazardBand METAPHYSICAL_BAND = new HazardBand(1, 100, 200);

    static final StatValues VALUES = new StatValues(
            ITEM_TRANSFER, FLUID_TRANSFER, MODULE_SLOTS,
            SIMPLE_MACHINE_SPEED, SIMPLE_MACHINE_FUEL_USE,
            SIMPLE_MACHINE_MAX_HEALTH, SIMPLE_MACHINE_TANK_CAPACITY_MB, SIMPLE_MACHINE_PASSIVE_YIELD,
            SKIN_TANK_CAPACITY_MB, CRAW_STACKS, FIELD_SIZE, FIELD_DISTANCE, FIELD_HEIGHT, INPUT_SLOTS, LOGS_PER_FUEL_STEP,
            HUNTER_DAMAGE, HUNTER_HITS_PER_CYCLE, HUNTER_FUEL_STEPS_PER_HIT,
            HUNTER_POPULATION_CAP, HUNTER_WEAPON_WEAR_PER_HIT, SHEPHERD_HARVEST_COOLDOWN_SECONDS, LOGGER_LEAF_WEAR_LEAVES, LOGGER_LEAF_WEAR_DURABILITY,
            WORK_SPEED_STACKING, CAPACITY_STACKING,
            OVERGROWTH_PERCENT, OVERGROWTH_MAX_LEVEL,
            HUNGER_DAMAGE_PER_CYCLE, UNFUELED_SPEED,
            EVOLUTION_TIER_SECONDS, EVOLUTION_HAZARD_NEW_SECONDS, EVOLUTION_HAZARD_UPGRADE_SECONDS,
            EVOLUTION_OVERGROWTH_SECONDS, EVOLUTION_OVERGROWTH_GROWTH_PERCENT, EVOLUTION_COUNTDOWN_SECONDS,
            THERMAL_DAMAGE_MODIFIER, THERMAL_REFERENCE_TEMPERATURE, THERMAL_SAFE_RANGE,
            WORLD_FREEZE_AT_OR_BELOW, WORLD_BURN_AT_OR_ABOVE,
            RADIATION_BAND, BIOHAZARD_BAND, METAPHYSICAL_BAND,
            RADIATION_EFFECT_MODIFIER, BIOHAZARD_EFFECT_MODIFIER, METAPHYSICAL_EFFECT_MODIFIER,
            java.util.Map.of(), java.util.Map.of());


}
