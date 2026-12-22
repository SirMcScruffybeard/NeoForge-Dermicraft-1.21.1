package net.scruffy.dermicraft.machine;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.scruffy.dermicraft.main.Dermicraft;

import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * The SERVER config for the L-level stats. The spec's defaults come from StatDefaults. The snapshot is
 * built lazily on first use after a config load and dropped on load, reload and unload; when the config
 * is not loaded yet (main menu, client startup) the hardcoded defaults are returned.
 */
@EventBusSubscriber(modid = Dermicraft.MOD_ID)
public final class StatConfig {

    private static final int TIERS = 4;
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    private static final ModConfigSpec.ConfigValue<List<? extends Number>> ITEM_TRANSFER;
    private static final ModConfigSpec.ConfigValue<List<? extends Number>> FLUID_TRANSFER;
    private static final ModConfigSpec.ConfigValue<List<? extends Number>> MODULE_SLOTS;
    private static final ModConfigSpec.ConfigValue<List<? extends Number>> FIELD_SIZE;
    private static final ModConfigSpec.ConfigValue<List<? extends Number>> FIELD_DISTANCE;
    private static final ModConfigSpec.ConfigValue<List<? extends Number>> FIELD_HEIGHT;
    private static final ModConfigSpec.ConfigValue<List<? extends Number>> INPUT_SLOTS;
    private static final ModConfigSpec.DoubleValue LOGS_PER_FUEL_STEP;
    private static final ModConfigSpec.ConfigValue<List<? extends Number>> HUNTER_DAMAGE, HUNTER_HITS_PER_CYCLE;
    private static final ModConfigSpec.DoubleValue HUNTER_FUEL_STEPS_PER_HIT;
    private static final ModConfigSpec.ConfigValue<List<? extends Number>> HUNTER_POPULATION_CAP;
    private static final ModConfigSpec.IntValue HUNTER_WEAPON_WEAR_PER_HIT;
    private static final ModConfigSpec.DoubleValue SHEPHERD_HARVEST_COOLDOWN_SECONDS;
    private static final ModConfigSpec.IntValue LOGGER_LEAF_WEAR_LEAVES;
    private static final ModConfigSpec.IntValue LOGGER_LEAF_WEAR_DURABILITY;
    private static final ModConfigSpec.ConfigValue<List<? extends Number>> SIMPLE_MACHINE_SPEED;
    private static final ModConfigSpec.ConfigValue<List<? extends Number>> SIMPLE_MACHINE_FUEL_USE;
    private static final ModConfigSpec.ConfigValue<List<? extends Number>> SIMPLE_MACHINE_MAX_HEALTH;
    private static final ModConfigSpec.ConfigValue<List<? extends Number>> SIMPLE_MACHINE_TANK_CAPACITY_MB;
    private static final ModConfigSpec.ConfigValue<List<? extends Number>> SIMPLE_MACHINE_PASSIVE_YIELD;
    private static final ModConfigSpec.ConfigValue<List<? extends Number>> SKIN_TANK_CAPACITY_MB;
    private static final ModConfigSpec.ConfigValue<List<? extends Number>> CRAW_STACKS;
    private static final ModConfigSpec.IntValue CRAW_BREAK_HOLD_TICKS;
    private static final ModConfigSpec.BooleanValue UPGRADE_STICK_ALLOW_SURVIVAL;
    private static final int DEFAULT_CRAW_BREAK_HOLD_TICKS = 20;
    private static final ModConfigSpec.IntValue CRAW_DOUBLE_CLICK_TICKS;
    private static final int DEFAULT_CRAW_DOUBLE_CLICK_TICKS = 6;
    private static final ModConfigSpec.DoubleValue OVERGROWTH_PERCENT;
    private static final ModConfigSpec.EnumValue<net.scruffy.dermicraft.module.StackingMode> WORK_SPEED_STACKING_MODE, CAPACITY_STACKING_MODE;
    private static final ModConfigSpec.DoubleValue WORK_SPEED_STACKING_RATIO, CAPACITY_STACKING_RATIO;
    private static final ModConfigSpec.IntValue OVERGROWTH_MAX_LEVEL;
    private static final ModConfigSpec.IntValue HUNGER_DAMAGE_PER_CYCLE;
    private static final ModConfigSpec.DoubleValue UNFUELED_SPEED;
    private static final ModConfigSpec.ConfigValue<List<? extends Number>> EVOLUTION_TIER_SECONDS;
    private static final ModConfigSpec.DoubleValue EVOLUTION_HAZARD_NEW_SECONDS;
    private static final ModConfigSpec.DoubleValue EVOLUTION_HAZARD_UPGRADE_SECONDS;
    private static final ModConfigSpec.DoubleValue EVOLUTION_OVERGROWTH_SECONDS;
    private static final ModConfigSpec.DoubleValue EVOLUTION_OVERGROWTH_GROWTH_PERCENT;
    private static final ModConfigSpec.DoubleValue EVOLUTION_COUNTDOWN_SECONDS;
    private static final ModConfigSpec.DoubleValue THERMAL_DAMAGE_MODIFIER;
    private static final ModConfigSpec.IntValue THERMAL_REFERENCE_TEMPERATURE;
    private static final ModConfigSpec.IntValue THERMAL_SAFE_RANGE;
    private static final ModConfigSpec.IntValue WORLD_FREEZE_AT_OR_BELOW, WORLD_BURN_AT_OR_ABOVE;
    private static final ModConfigSpec.IntValue RADIATION_MILD_START, RADIATION_SEVERE_START, RADIATION_MAX;
    private static final ModConfigSpec.DoubleValue RADIATION_EFFECT_MODIFIER, BIOHAZARD_EFFECT_MODIFIER, METAPHYSICAL_EFFECT_MODIFIER;
    private static final ModConfigSpec.IntValue BIOHAZARD_START, BIOHAZARD_MAX;
    private static final ModConfigSpec.IntValue METAPHYSICAL_MILD_START, METAPHYSICAL_SEVERE_START, METAPHYSICAL_MAX;

    /** One machine's optional overrides in the config. An empty list or a negative number means "use the shared value". */
    private record MachineSection(
            ModConfigSpec.ConfigValue<List<? extends Number>> speed,
            ModConfigSpec.ConfigValue<List<? extends Number>> fuelUse,
            ModConfigSpec.ConfigValue<List<? extends Number>> maxHealth,
            ModConfigSpec.ConfigValue<List<? extends Number>> tankCapacityMb,
            ModConfigSpec.ConfigValue<List<? extends Number>> passiveYield,
            ModConfigSpec.ConfigValue<List<? extends Number>> moduleSlots,
            ModConfigSpec.ConfigValue<List<? extends Number>> evolutionTierSeconds,
            ModConfigSpec.DoubleValue evolutionHazardNewSeconds,
            ModConfigSpec.DoubleValue evolutionHazardUpgradeSeconds,
            ModConfigSpec.DoubleValue evolutionOvergrowthSeconds,
            ModConfigSpec.DoubleValue evolutionOvergrowthGrowthPercent,
            ModConfigSpec.ConfigValue<List<? extends Number>> fieldSize,
            ModConfigSpec.ConfigValue<List<? extends Number>> fieldDistance,
            ModConfigSpec.ConfigValue<List<? extends Number>> fieldHeight,
            ModConfigSpec.ConfigValue<List<? extends Number>> inputSlots) {}

    private static final Map<MachineStatKey, MachineSection> MACHINE_SECTIONS = new EnumMap<>(MachineStatKey.class);
    private static final Map<MachineFamily, MachineSection> FAMILY_SECTIONS = new EnumMap<>(MachineFamily.class);

    public static final ModConfigSpec SPEC;

    static {
        BUILDER.push("shared");
        ITEM_TRANSFER = tierList("itemTransferPerSecond", "Items per second a machine or Craw may auto-push.", StatDefaults.ITEM_TRANSFER, 0.1, 100000);
        FLUID_TRANSFER = tierList("fluidTransferPerSecond", "Millibuckets per second a machine or tank may auto-push.", StatDefaults.FLUID_TRANSFER, 1, 10000000);
        MODULE_SLOTS = tierList("generalModuleSlots", "General Module slots (the Evolution slot is separate). 0 to 4.", toDoubles(StatDefaults.MODULE_SLOTS), 0, 4);
        BUILDER.pop();

        // "Simple machine" means any single-block machine (as opposed to the Skin Tank, Craw and the like): the fueled
        // machines and the Drooling family both read these as their global values.
        BUILDER.push("simple_machine");
        SIMPLE_MACHINE_SPEED = tierList("speedMultiplier", "Processing speed multiplier per tier. For the Drooling family it speeds up only the food-boost craft, never the no-input trickle (that is passiveYield).", StatDefaults.SIMPLE_MACHINE_SPEED, 0.1, 1000);
        SIMPLE_MACHINE_FUEL_USE = tierList("fuelUseMultiplier", "Fuel used per cycle, relative to L1, per tier.", StatDefaults.SIMPLE_MACHINE_FUEL_USE, 0.1, 1000);
        SIMPLE_MACHINE_MAX_HEALTH = tierList("maxHealth", "Maximum machine health per tier.", StatDefaults.SIMPLE_MACHINE_MAX_HEALTH, 1, 1000000);
        SIMPLE_MACHINE_TANK_CAPACITY_MB = tierList("tankCapacityMb", "Capacity of each tank, in millibuckets (1000 = 1 bucket), per tier.", StatDefaults.SIMPLE_MACHINE_TANK_CAPACITY_MB, 1, 100000000);
        SIMPLE_MACHINE_PASSIVE_YIELD = tierList("passiveYield", "Millibuckets per second a machine makes with no input, per tier. Only affects machines that have a passive yield (the Drooling family today); every other machine ignores it. A family table or a machine's own section can override it.", StatDefaults.SIMPLE_MACHINE_PASSIVE_YIELD, 0.1, 1000000);
        HUNGER_DAMAGE_PER_CYCLE = BUILDER.comment("HP a processing machine loses per 10-tick cycle with no fuel.")
                .defineInRange("hungerDamagePerCycle", StatDefaults.HUNGER_DAMAGE_PER_CYCLE, 0, 1000);
        UNFUELED_SPEED = BUILDER.comment("Processing speed with no fuel (flat, independent of tier).")
                .defineInRange("unfueledSpeed", (double) StatDefaults.UNFUELED_SPEED, 0.0, 1.0);
        BUILDER.pop();

        BUILDER.comment("The farm machines (Mr. Farmer, Mr. Shepherd and the ones that follow): the field they work.")
                .push("farm");
        FIELD_SIZE = tierList("fieldSize", "Largest width or length of a farm machine's field per tier. Odd numbers (an even one rounds up). Overgrowth adds none.", StatDefaults.FIELD_SIZE, 1, 99);
        FIELD_DISTANCE = tierList("fieldDistance", "Furthest a farm machine's field may sit from it, in blocks, per tier. Overgrowth adds none.", StatDefaults.FIELD_DISTANCE, 1, 99);
        FIELD_HEIGHT = tierList("fieldHeight", "Tallest a farm machine's work volume may be, in blocks, per tier (the machine's own height setting goes up to this). Overgrowth adds none.", StatDefaults.FIELD_HEIGHT, 1, 99);
        INPUT_SLOTS = tierList("inputSlots", "Slots in a farm machine's input row (seeds, saplings or feed) per tier, 0 to 12 (three rows of four). Overgrowth adds none.", StatDefaults.INPUT_SLOTS, 0, 12);
        LOGS_PER_FUEL_STEP = BUILDER.comment("How many logs Mr. Logger fells for one fuel step (a fuel step is what one step of the other farm machines costs). Planting costs one step per three cells planted.")
                .defineInRange("logsPerFuelStep", StatDefaults.LOGS_PER_FUEL_STEP, 1.0, 1000.0);
        HUNTER_DAMAGE = tierList("hunterDamage", "Damage each Mr. Hunter hit deals per tier, in half hearts (a zombie, creeper or skeleton has 20, an enderman 40). The hit is a player's attack, so armor reduces it. Overgrowth adds to it like any numeric stat.", StatDefaults.HUNTER_DAMAGE, 0.5, 10000);
        HUNTER_HITS_PER_CYCLE = tierList("hunterHitsPerCycle", "How many mobs Mr. Hunter hits in one work cycle per tier, one hit each, nearest first. Overgrowth adds to it like any numeric stat.", StatDefaults.HUNTER_HITS_PER_CYCLE, 1, 100);
        HUNTER_FUEL_STEPS_PER_HIT = BUILDER.comment("Fuel steps each Mr. Hunter hit costs (a fuel step is what one step of the other farm machines costs). Mr. Hunter stops when its fuel runs out.")
                .defineInRange("hunterFuelStepsPerHit", StatDefaults.HUNTER_FUEL_STEPS_PER_HIT, 0.01, 1000.0);
        HUNTER_POPULATION_CAP = tierList("hunterPopulationCap", "The most hostile mobs standing in Mr. Hunter's field that its bait will allow, per tier (it counts every hostile mob there however it got there; the player can set it lower on the Population tab). Overgrowth adds to it like any numeric stat.", StatDefaults.HUNTER_POPULATION_CAP, 0, 1000);
        HUNTER_WEAPON_WEAR_PER_HIT = BUILDER.comment("Durability a Mr. Hunter hit takes from the weapon in its weapon slot. The weapon is never used up: Mr. Hunter stops using it when one point is left.")
                .defineInRange("hunterWeaponWearPerHit", (int) StatDefaults.HUNTER_WEAPON_WEAR_PER_HIT, 1, 1000);
        SHEPHERD_HARVEST_COOLDOWN_SECONDS = BUILDER.comment("Seconds before Mr. Shepherd can take the same product (milk, stew) from the same animal again. Wool is not affected: a sheep must regrow it.")
                .defineInRange("shepherdHarvestCooldownSeconds", StatDefaults.SHEPHERD_HARVEST_COOLDOWN_SECONDS, 1.0, 1000000.0);
        LOGGER_LEAF_WEAR_LEAVES = BUILDER.comment("Leaf wear, when the logger_leaves data map makes Mr. Logger need a tool: every this many leaves cost loggerLeafWearDurability.")
                .defineInRange("loggerLeafWearLeaves", (int) StatDefaults.LOGGER_LEAF_WEAR_LEAVES, 1, 100000);
        LOGGER_LEAF_WEAR_DURABILITY = BUILDER.comment("Durability taken from the tool every loggerLeafWearLeaves leaves (items used up, for one without durability). 0 means no wear.")
                .defineInRange("loggerLeafWearDurability", (int) StatDefaults.LOGGER_LEAF_WEAR_DURABILITY, 0, 100000);
        BUILDER.pop();

        BUILDER.push("skin_tank");
        SKIN_TANK_CAPACITY_MB = tierList("tankCapacityMb", "Skin Tank capacity, in millibuckets (1000 = 1 bucket), per tier.", StatDefaults.SKIN_TANK_CAPACITY_MB, 1, 100000000);
        BUILDER.pop();

        BUILDER.comment("The Craw (bulk item storage). Left-clicking a Craw withdraws items instead of breaking it, so breaking one takes a held click.")
                .push("craw");
        CRAW_STACKS = tierList("stacks", "Craw capacity in stacks per tier; the item limit is this times the stored item's max stack size.", StatDefaults.CRAW_STACKS, 1, 100000);
        // Read by the client as well as the server (the block's destroy progress), which is why it is in this synced file.
        CRAW_DOUBLE_CLICK_TICKS = BUILDER.comment("Ticks within which a second Craw click with the same item counts as a double click. 20 ticks = 1 second.",
                        "A double click deposits the whole held stack (right click) or withdraws a full stack (left click) instead of one item.")
                .defineInRange("doubleClickTicks", DEFAULT_CRAW_DOUBLE_CLICK_TICKS, 1, 40);
        CRAW_BREAK_HOLD_TICKS = BUILDER.comment("Ticks a left click must be held on a Craw before it breaks, in survival and creative. 20 ticks = 1 second.",
                        "A quick click just withdraws an item. This is read by players' clients as well as the server, which is why it lives in this synced file.")
                .defineInRange("breakHoldTicks", DEFAULT_CRAW_BREAK_HOLD_TICKS, 1, 200);
        BUILDER.pop();

        BUILDER.comment("The Upgrade Stick: a creative-only item that sets a machine's tier, Overgrowth level and hazard tolerances outright.")
                .push("upgrade_stick");
        UPGRADE_STICK_ALLOW_SURVIVAL = BUILDER.comment("Whether the Upgrade Stick works outside creative mode.",
                        "It can only be obtained in creative (it has no recipe), so turning this on lets a creative player or an operator hand one to a survival player and have it keep working.",
                        "Off by default: only creative players can use it.")
                .define("allowSurvival", false);
        BUILDER.pop();

        BUILDER.push("module_stacking");
        BUILDER.comment("How several modules of one kind combine. Modes: ADD (every module counts in full), DIMINISHING (strongest first, each next module counts at 'ratio' times the weight of the one before), MAX (only the strongest counts), MULTIPLY (the bonuses compound). 'ratio' only matters for DIMINISHING.");
        WORK_SPEED_STACKING_MODE = BUILDER.comment("Work Speed Modules.")
                .defineEnum("workSpeedMode", StatDefaults.WORK_SPEED_STACKING.mode());
        WORK_SPEED_STACKING_RATIO = BUILDER.comment("Work Speed Modules: the weight each next module has relative to the one before (DIMINISHING only).")
                .defineInRange("workSpeedRatio", StatDefaults.WORK_SPEED_STACKING.ratio(), 0.0, 1.0);
        CAPACITY_STACKING_MODE = BUILDER.comment("Capacity Modules.")
                .defineEnum("capacityMode", StatDefaults.CAPACITY_STACKING.mode());
        CAPACITY_STACKING_RATIO = BUILDER.comment("Capacity Modules: the weight each next module has relative to the one before (DIMINISHING only).")
                .defineInRange("capacityRatio", StatDefaults.CAPACITY_STACKING.ratio(), 0.0, 1.0);
        BUILDER.pop();

        BUILDER.push("overgrowth");
        OVERGROWTH_PERCENT = BUILDER.comment("Percent of the L4 value each Overgrowth level adds to every numeric stat.")
                .defineInRange("percentPerLevel", StatDefaults.OVERGROWTH_PERCENT, 0.0, 100.0);
        OVERGROWTH_MAX_LEVEL = BUILDER.comment("Highest Overgrowth level a machine can reach (the game's own hard limit is " + StatDefaults.OVERGROWTH_MAX_LEVEL + ").")
                .defineInRange("maxLevel", StatDefaults.OVERGROWTH_MAX_LEVEL, 1, StatDefaults.OVERGROWTH_MAX_LEVEL);
        BUILDER.pop();

        BUILDER.push("evolution");
        EVOLUTION_TIER_SECONDS = sizedList("tierSeconds", "Seconds of real time an Evolution Module takes to raise the tier to L2, L3 and L4.",
                StatDefaults.EVOLUTION_TIER_SECONDS, 1, 10000000, 3, "L2, L3, L4");
        EVOLUTION_HAZARD_NEW_SECONDS = BUILDER.comment("Seconds to add a hazard family the machine does not hold yet.")
                .defineInRange("hazardNewSeconds", StatDefaults.EVOLUTION_HAZARD_NEW_SECONDS, 1.0, 10000000.0);
        EVOLUTION_HAZARD_UPGRADE_SECONDS = BUILDER.comment("Seconds to raise a hazard family already held from Mild to Severe.")
                .defineInRange("hazardUpgradeSeconds", StatDefaults.EVOLUTION_HAZARD_UPGRADE_SECONDS, 1.0, 10000000.0);
        EVOLUTION_OVERGROWTH_SECONDS = BUILDER.comment("Seconds to reach Overgrowth level 1.")
                .defineInRange("overgrowthSeconds", StatDefaults.EVOLUTION_OVERGROWTH_SECONDS, 1.0, 10000000.0);
        EVOLUTION_OVERGROWTH_GROWTH_PERCENT = BUILDER.comment("Each further Overgrowth level takes this many percent of the level 1 time longer than the one before.")
                .defineInRange("overgrowthGrowthPercent", StatDefaults.EVOLUTION_OVERGROWTH_GROWTH_PERCENT, 0.0, 1000.0);
        EVOLUTION_COUNTDOWN_SECONDS = BUILDER.comment("Seconds of the cancel window for blocks that do not process (tanks, the Craw) before an Evolution Module commits.")
                .defineInRange("countdownSeconds", StatDefaults.EVOLUTION_COUNTDOWN_SECONDS, 0.0, 600.0);
        BUILDER.pop();


        BUILDER.push("hazards");
        THERMAL_DAMAGE_MODIFIER = BUILDER.comment("Thermal hazard: a machine processing a Thermal fluid without a Thermal tolerance loses this x (|fluid temperature - reference temperature| - safe range) / 100 HP per cycle (at least 1 once outside the safe range). 0 turns the effect off.")
                .defineInRange("thermalDamageModifier", StatDefaults.THERMAL_DAMAGE_MODIFIER, 0.0, 1000.0);
        THERMAL_REFERENCE_TEMPERATURE = BUILDER.comment("Temperature in kelvin of an ordinary fluid; the Thermal damage grows with the distance from this, hot or cold.")
                .defineInRange("thermalReferenceTemperature", StatDefaults.THERMAL_REFERENCE_TEMPERATURE, 0, 100000);
        THERMAL_SAFE_RANGE = BUILDER.comment("Kelvin either side of the reference temperature that does no Thermal damage (water is 300, so the default 50 means 250 to 350 is harmless). Past the range, damage grows with the distance beyond it.")
                .defineInRange("thermalSafeRange", StatDefaults.THERMAL_SAFE_RANGE, 0, 100000);
        WORLD_FREEZE_AT_OR_BELOW = BUILDER.comment("What a placed Dermicraft fluid does to the world: at or below this temperature in kelvin it freezes adjacent water and grows snow on nearby ground. The temperature is the one machines use, so a fluid_hazard thermal override counts. Defaults to the lower edge of the default safe range.")
                .defineInRange("worldFreezeAtOrBelow", StatDefaults.WORLD_FREEZE_AT_OR_BELOW, 0, 100000);
        WORLD_BURN_AT_OR_ABOVE = BUILDER.comment("At or above this temperature in kelvin a placed Dermicraft fluid melts adjacent ice and snow, scorches nearby blocks and sets entities in it alight. Vanilla lava and other mods' fluids are not affected by this.")
                .defineInRange("worldBurnAtOrAbove", StatDefaults.WORLD_BURN_AT_OR_ABOVE, 0, 100000);
        // Intensity thresholds for the numeric hazards. A fluid's intensity (from the fluid_hazard data map) below the
        // mild start is harmless, from there to the severe start is Mild, from the severe start up is Severe. Tanks,
        // ducts and nodes refuse a fluid whose band is above their tolerance, and effects grow across their band.
        RADIATION_MILD_START = BUILDER.comment("Radiation: the lowest intensity that counts as Mild.")
                .defineInRange("radiationMildStart", StatDefaults.RADIATION_BAND.mildStart(), 1, 100000);
        RADIATION_SEVERE_START = BUILDER.comment("Radiation: the lowest intensity that counts as Severe.")
                .defineInRange("radiationSevereStart", StatDefaults.RADIATION_BAND.severeStart(), 1, 100000);
        RADIATION_MAX = BUILDER.comment("Radiation: the intensity where the Severe effect stops growing.")
                .defineInRange("radiationMax", StatDefaults.RADIATION_BAND.max(), 1, 100000);
        RADIATION_EFFECT_MODIFIER = BUILDER.comment("Radiation effect strength. A machine processing a radioactive fluid without enough tolerance spends more fuel per cycle (up to x2 across the Mild band, up to x3 across the Severe band) and, in the Severe band, loses up to 2 HP per cycle; this scales the extra fuel and the HP loss. 0 turns the effect off.")
                .defineInRange("radiationEffectModifier", StatDefaults.RADIATION_EFFECT_MODIFIER, 0.0, 1000.0);
        BIOHAZARD_START = BUILDER.comment("Biohazard: the lowest intensity that counts as hazardous (Biohazard has a single band).")
                .defineInRange("biohazardStart", StatDefaults.BIOHAZARD_BAND.mildStart(), 1, 100000);
        BIOHAZARD_MAX = BUILDER.comment("Biohazard: the intensity where the effect stops growing.")
                .defineInRange("biohazardMax", StatDefaults.BIOHAZARD_BAND.max(), 1, 100000);
        BIOHAZARD_EFFECT_MODIFIER = BUILDER.comment("Biohazard effect strength. A machine processing a Biohazard fluid without the tolerance works and heals slower, down to x0.5 of both across the band (x1 at the start of it); this scales how far down it goes. 0 turns the effect off.")
                .defineInRange("biohazardEffectModifier", StatDefaults.BIOHAZARD_EFFECT_MODIFIER, 0.0, 1.9);
        METAPHYSICAL_EFFECT_MODIFIER = BUILDER.comment("Metaphysical effect strength. A machine processing a Metaphysical fluid without enough tolerance gets an erratic work speed each cycle (up to +-50% across the Mild band, up to +-100% across the Severe band) and, in the Severe band, also random fuel use (up to +-50%) and random HP swings (up to 2 HP up or down); this scales how wide the swings are. 0 turns the effect off.")
                .defineInRange("metaphysicalEffectModifier", StatDefaults.METAPHYSICAL_EFFECT_MODIFIER, 0.0, 1.9);
        METAPHYSICAL_MILD_START = BUILDER.comment("Metaphysical: the lowest intensity that counts as Mild.")
                .defineInRange("metaphysicalMildStart", StatDefaults.METAPHYSICAL_BAND.mildStart(), 1, 100000);
        METAPHYSICAL_SEVERE_START = BUILDER.comment("Metaphysical: the lowest intensity that counts as Severe.")
                .defineInRange("metaphysicalSevereStart", StatDefaults.METAPHYSICAL_BAND.severeStart(), 1, 100000);
        METAPHYSICAL_MAX = BUILDER.comment("Metaphysical: the intensity where the Severe effect stops growing.")
                .defineInRange("metaphysicalMax", StatDefaults.METAPHYSICAL_BAND.max(), 1, 100000);
        BUILDER.pop();

        // Family tables: one section per family, between the global values and each machine's own. Every value starts
        // empty (lists) or -1 (numbers), which means "use the global value", so a server owner writes only what they
        // want to change for the whole family. A section only has the keys that mean something to the family.
        for (MachineFamily family : MachineFamily.values()) {
            BUILDER.comment("Shared overrides for the " + family.getSectionName() + " family. They replace the global values for these machines, and a machine's own section replaces them in turn. Leave a list empty (or a number at -1) to use the global value.")
                    .push(family.getSectionName());
            FAMILY_SECTIONS.put(family, buildSection(family.usesFuel(), family.usesHealth(), family.handlesHazards(),
                    family.usesPassiveYield(), family.usesField(), family.usesField()));
            BUILDER.pop();
        }

        // Per-machine overrides. Every value starts empty (lists) or -1 (numbers), which means "use the family or
        // global value", so a server owner writes only what they want to change for that machine.
        // A machine's section only has the keys that mean something to it (see MachineStatKey), so the Drooling family's
        // sections leave out fuel use, max health and the hazard times.
        BUILDER.comment("Per-machine overrides. They replace the family table (if the machine is in a family) and the global values. Leave a list empty (or a number at -1) to use those.")
                .push("machines");
        for (MachineStatKey machine : MachineStatKey.values()) {
            BUILDER.push(machine.getSectionName());
            MACHINE_SECTIONS.put(machine, buildSection(machine.usesFuel(), machine.usesHealth(), machine.handlesHazards(),
                    machine.usesPassiveYield(), machine.usesField(), machine.hasInputRow()));
            BUILDER.pop();
        }
        BUILDER.pop();
        SPEC = BUILDER.build();
    }

    /** Ticks inside which a second Craw click counts as a double click; the default until the config has loaded. */
    public static int getCrawDoubleClickTicks() {
        return SPEC.isLoaded() ? CRAW_DOUBLE_CLICK_TICKS.get() : DEFAULT_CRAW_DOUBLE_CLICK_TICKS;
    }

    /** The temperature in kelvin at or below which a placed Dermicraft fluid freezes its surroundings; the default until the config has loaded. */
    public static int getWorldFreezeAtOrBelow() {
        return SPEC.isLoaded() ? WORLD_FREEZE_AT_OR_BELOW.get() : StatDefaults.WORLD_FREEZE_AT_OR_BELOW;
    }

    /** The temperature in kelvin at or above which a placed Dermicraft fluid burns its surroundings; the default until the config has loaded. */
    public static int getWorldBurnAtOrAbove() {
        return SPEC.isLoaded() ? WORLD_BURN_AT_OR_ABOVE.get() : StatDefaults.WORLD_BURN_AT_OR_ABOVE;
    }

    /** Ticks a left click must be held to break a Craw; the default until the config has loaded. */
    public static int getCrawBreakHoldTicks() {
        return SPEC.isLoaded() ? CRAW_BREAK_HOLD_TICKS.get() : DEFAULT_CRAW_BREAK_HOLD_TICKS;
    }

    /** Whether the Upgrade Stick works for a player who is not in creative mode; off until the config has loaded. */
    public static boolean isUpgradeStickAllowedInSurvival() {
        return SPEC.isLoaded() && UPGRADE_STICK_ALLOW_SURVIVAL.get();
    }

    /** A list that is either empty (use the shared values) or exactly {@code size} numbers in {@code [min, max]}. */
    private static ModConfigSpec.ConfigValue<List<? extends Number>> overrideList(
            String name, String comment, double min, double max, int size, String meaning) {
        return BUILDER.comment(comment + " Empty uses the shared values; otherwise exactly " + size + " values, " + meaning + ".")
                .defineList(List.of(name), () -> List.<Double>of(), () -> max,
                        o -> o instanceof Number n && n.doubleValue() >= min && n.doubleValue() <= max,
                        ModConfigSpec.Range.of(0, size));
    }

    /** A number that is -1 (use the shared value) or between 0 and {@code max}. */
    private static ModConfigSpec.DoubleValue overrideNumber(String name, String comment, double max) {
        return BUILDER.comment(comment + " -1 uses the shared value.").defineInRange(name, -1.0, -1.0, max);
    }

    private StatConfig() {}

    private static ModConfigSpec.ConfigValue<List<? extends Number>> tierList(
            String name, String comment, double[] defaults, double min, double max) {
        return sizedList(name, comment, defaults, min, max, TIERS, "L1 to L4");
    }

    /** A list that must have exactly {@code size} numbers in {@code [min, max]}, defaulting to {@code defaults}. */
    private static ModConfigSpec.ConfigValue<List<? extends Number>> sizedList(
            String name, String comment, double[] defaults, double min, double max, int size, String meaning) {
        List<Double> defaultList = Arrays.stream(defaults).boxed().toList();
        return BUILDER.comment(comment + " Exactly " + size + " values, " + meaning + ".")
                .defineList(List.of(name), () -> defaultList, () -> defaultList.get(defaultList.size() - 1),
                        o -> o instanceof Number n && n.doubleValue() >= min && n.doubleValue() <= max,
                        ModConfigSpec.Range.of(size, size));
    }

    private static double[] toDoubles(int[] values) {
        return Arrays.stream(values).asDoubleStream().toArray();
    }

    // ---- The lazy snapshot ----

    private static volatile StatValues snapshot;

    /** The current stat numbers: the config's, once loaded, otherwise the hardcoded defaults. */
    static StatValues getCurrent() {
        StatValues s = snapshot;
        if (s != null) return s;
        if (!SPEC.isLoaded()) return StatDefaults.VALUES;   // not cached: the config may load later
        s = buildFromConfig();
        snapshot = s;
        return s;
    }


    private static StatValues buildFromConfig() {
        return new StatValues(
                table(ITEM_TRANSFER, StatDefaults.ITEM_TRANSFER),
                table(FLUID_TRANSFER, StatDefaults.FLUID_TRANSFER),
                slots(MODULE_SLOTS, StatDefaults.MODULE_SLOTS),
                table(SIMPLE_MACHINE_SPEED, StatDefaults.SIMPLE_MACHINE_SPEED),
                table(SIMPLE_MACHINE_FUEL_USE, StatDefaults.SIMPLE_MACHINE_FUEL_USE),
                table(SIMPLE_MACHINE_MAX_HEALTH, StatDefaults.SIMPLE_MACHINE_MAX_HEALTH),
                table(SIMPLE_MACHINE_TANK_CAPACITY_MB, StatDefaults.SIMPLE_MACHINE_TANK_CAPACITY_MB),
                table(SIMPLE_MACHINE_PASSIVE_YIELD, StatDefaults.SIMPLE_MACHINE_PASSIVE_YIELD),
                table(SKIN_TANK_CAPACITY_MB, StatDefaults.SKIN_TANK_CAPACITY_MB),
                table(CRAW_STACKS, StatDefaults.CRAW_STACKS),
                table(FIELD_SIZE, StatDefaults.FIELD_SIZE), table(FIELD_DISTANCE, StatDefaults.FIELD_DISTANCE),
                table(FIELD_HEIGHT, StatDefaults.FIELD_HEIGHT),
                table(INPUT_SLOTS, StatDefaults.INPUT_SLOTS), LOGS_PER_FUEL_STEP.get(),
                table(HUNTER_DAMAGE, StatDefaults.HUNTER_DAMAGE), table(HUNTER_HITS_PER_CYCLE, StatDefaults.HUNTER_HITS_PER_CYCLE),
                HUNTER_FUEL_STEPS_PER_HIT.get(),
                table(HUNTER_POPULATION_CAP, StatDefaults.HUNTER_POPULATION_CAP),
                HUNTER_WEAPON_WEAR_PER_HIT.get(), SHEPHERD_HARVEST_COOLDOWN_SECONDS.get(), LOGGER_LEAF_WEAR_LEAVES.get(), LOGGER_LEAF_WEAR_DURABILITY.get(),
                new net.scruffy.dermicraft.module.StackingRule(WORK_SPEED_STACKING_MODE.get(), WORK_SPEED_STACKING_RATIO.get()),
                new net.scruffy.dermicraft.module.StackingRule(CAPACITY_STACKING_MODE.get(), CAPACITY_STACKING_RATIO.get()),
                OVERGROWTH_PERCENT.get(), OVERGROWTH_MAX_LEVEL.get(),
                HUNGER_DAMAGE_PER_CYCLE.get(), UNFUELED_SPEED.get().floatValue(),
                table(EVOLUTION_TIER_SECONDS, StatDefaults.EVOLUTION_TIER_SECONDS),
                EVOLUTION_HAZARD_NEW_SECONDS.get(), EVOLUTION_HAZARD_UPGRADE_SECONDS.get(),
                EVOLUTION_OVERGROWTH_SECONDS.get(), EVOLUTION_OVERGROWTH_GROWTH_PERCENT.get(),
                EVOLUTION_COUNTDOWN_SECONDS.get(),
                THERMAL_DAMAGE_MODIFIER.get(), THERMAL_REFERENCE_TEMPERATURE.get(), THERMAL_SAFE_RANGE.get(),
                WORLD_FREEZE_AT_OR_BELOW.get(), WORLD_BURN_AT_OR_ABOVE.get(),
                new HazardBand(RADIATION_MILD_START.get(), RADIATION_SEVERE_START.get(), RADIATION_MAX.get()),
                new HazardBand(BIOHAZARD_START.get(), BIOHAZARD_MAX.get(), BIOHAZARD_MAX.get()),
                new HazardBand(METAPHYSICAL_MILD_START.get(), METAPHYSICAL_SEVERE_START.get(), METAPHYSICAL_MAX.get()),
                RADIATION_EFFECT_MODIFIER.get(), BIOHAZARD_EFFECT_MODIFIER.get(), METAPHYSICAL_EFFECT_MODIFIER.get(),
                buildFamilyOverrides(), buildMachineOverrides());
    }


    /** One section of optional overrides (a family's or a machine's), with only the keys the flags say apply. */
    private static MachineSection buildSection(boolean usesFuel, boolean usesHealth, boolean handlesHazards,
                                               boolean usesPassiveYield, boolean usesField, boolean hasInputRow) {
        return new MachineSection(
                overrideList("speedMultiplier", usesPassiveYield ? "Craft speed multiplier per tier. For the food-boost craft only; the no-input trickle is passiveYield." : "Processing speed multiplier per tier.", 0.1, 1000, TIERS, "L1 to L4"),
                usesFuel ? overrideList("fuelUseMultiplier", "Fuel used per cycle, relative to L1, per tier.", 0.1, 1000, TIERS, "L1 to L4") : null,
                usesHealth ? overrideList("maxHealth", "Maximum machine health per tier.", 1, 1000000, TIERS, "L1 to L4") : null,
                overrideList("tankCapacityMb", "Capacity of each tank, in millibuckets, per tier.", 1, 100000000, TIERS, "L1 to L4"),
                usesPassiveYield ? overrideList("passiveYield", "Millibuckets per second made with no input, per tier.", 0.1, 1000000, TIERS, "L1 to L4") : null,
                overrideList("generalModuleSlots", "General Module slots per tier (0 to 4).", 0, 4, TIERS, "L1 to L4"),
                overrideList("tierSeconds", "Seconds of production an Evolution Module takes to raise the tier.", 1, 10000000, 3, "L2, L3, L4"),
                handlesHazards ? overrideNumber("hazardNewSeconds", "Seconds to add a hazard family the machine does not hold yet.", 10000000) : null,
                handlesHazards ? overrideNumber("hazardUpgradeSeconds", "Seconds to raise a held hazard family from Mild to Severe.", 10000000) : null,
                overrideNumber("overgrowthSeconds", "Seconds to reach Overgrowth level 1.", 10000000),
                overrideNumber("overgrowthGrowthPercent", "Percent of the level 1 time each further Overgrowth level adds.", 1000),
                usesField ? overrideList("fieldSize", "Largest width or length of the field per tier (odd).", 1, 99, TIERS, "L1 to L4") : null,
                usesField ? overrideList("fieldDistance", "Furthest the field may sit from the machine per tier, in blocks.", 1, 99, TIERS, "L1 to L4") : null,
                usesField ? overrideList("fieldHeight", "Tallest the work volume may be per tier, in blocks.", 1, 99, TIERS, "L1 to L4") : null,
                hasInputRow ? overrideList("inputSlots", "Slots in the input row (seeds, saplings or feed) per tier (0 to 12).", 0, 12, TIERS, "L1 to L4") : null);
    }

    private static MachineOverrides toOverrides(MachineSection section) {
        return new MachineOverrides(
                optionalTable(section.speed(), TIERS),
                optionalTable(section.fuelUse(), TIERS),
                optionalTable(section.maxHealth(), TIERS),
                optionalTable(section.tankCapacityMb(), TIERS),
                optionalTable(section.passiveYield(), TIERS),
                optionalSlots(section.moduleSlots()),
                optionalTable(section.evolutionTierSeconds(), 3),
                optionalNumber(section.evolutionHazardNewSeconds()),
                optionalNumber(section.evolutionHazardUpgradeSeconds()),
                optionalNumber(section.evolutionOvergrowthSeconds()),
                optionalNumber(section.evolutionOvergrowthGrowthPercent()),
                optionalSlots(section.fieldSize()),
                optionalSlots(section.fieldDistance()),
                optionalSlots(section.fieldHeight()),
                optionalSlots(section.inputSlots()));
    }

    private static Map<MachineFamily, MachineOverrides> buildFamilyOverrides() {
        Map<MachineFamily, MachineOverrides> overrides = new EnumMap<>(MachineFamily.class);
        for (Map.Entry<MachineFamily, MachineSection> entry : FAMILY_SECTIONS.entrySet()) {
            overrides.put(entry.getKey(), toOverrides(entry.getValue()));
        }
        return overrides;
    }

    private static Map<MachineStatKey, MachineOverrides> buildMachineOverrides() {
        Map<MachineStatKey, MachineOverrides> overrides = new EnumMap<>(MachineStatKey.class);
        for (Map.Entry<MachineStatKey, MachineSection> entry : MACHINE_SECTIONS.entrySet()) {
            overrides.put(entry.getKey(), toOverrides(entry.getValue()));
        }
        return overrides;
    }

    /** The list as a table, or null (use the shared table) if it is empty or not exactly {@code size} values. */
    private static double[] optionalTable(ModConfigSpec.ConfigValue<List<? extends Number>> value, int size) {
        if (value == null) return null; // a key this machine's section does not have
        List<? extends Number> list = value.get();
        if (list.isEmpty()) return null;
        if (list.size() != size) {
            Dermicraft.LOGGER.warn("Stat config list {} has {} values, expected {} or none; using the shared values.",
                    value.getPath(), list.size(), size);
            return null;
        }
        double[] out = new double[size];
        for (int i = 0; i < size; i++) out[i] = list.get(i).doubleValue();
        return out;
    }

    private static int[] optionalSlots(ModConfigSpec.ConfigValue<List<? extends Number>> value) {
        double[] asDoubles = optionalTable(value, TIERS);
        if (asDoubles == null) return null;
        int[] out = new int[asDoubles.length];
        for (int i = 0; i < out.length; i++) out[i] = (int) Math.round(asDoubles[i]);
        return out;
    }

    /** The number, or null (use the shared value) when it is negative. */
    private static Double optionalNumber(ModConfigSpec.DoubleValue value) {
        if (value == null) return null; // a key this machine's section does not have
        double number = value.get();
        return number < 0 ? null : number;
    }

    /** The config list as a table, or the default if it is somehow not exactly one value per tier. */
    private static double[] table(ModConfigSpec.ConfigValue<List<? extends Number>> value, double[] fallback) {
        List<? extends Number> list = value.get();
        if (list.size() != fallback.length) {
            Dermicraft.LOGGER.warn("Stat config list {} has {} values, expected {}; using defaults.",
                    value.getPath(), list.size(), fallback.length);
            return fallback;
        }
        double[] out = new double[list.size()];
        for (int i = 0; i < out.length; i++) out[i] = list.get(i).doubleValue();
        return out;
    }

    private static int[] slots(ModConfigSpec.ConfigValue<List<? extends Number>> value, int[] fallback) {
        double[] asDoubles = table(value, toDoubles(fallback));
        int[] out = new int[asDoubles.length];
        for (int i = 0; i < out.length; i++) out[i] = (int) Math.round(asDoubles[i]);
        return out;
    }

    // ---- Dropping the snapshot when the file changes ----

    @SubscribeEvent
    static void onLoad(ModConfigEvent.Loading event) { dropIfOurs(event); }

    @SubscribeEvent
    static void onReload(ModConfigEvent.Reloading event) { dropIfOurs(event); }

    @SubscribeEvent
    static void onUnload(ModConfigEvent.Unloading event) { dropIfOurs(event); }

    private static void dropIfOurs(ModConfigEvent event) {
        if (event.getConfig().getSpec() == SPEC) snapshot = null;
    }
}