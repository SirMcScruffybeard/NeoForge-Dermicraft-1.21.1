package net.scruffy.dermicraft.main;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.scruffy.dermicraft.block.ModBlocks;
import net.scruffy.dermicraft.fluid.ModFluids;
import net.scruffy.dermicraft.item.ModItems;
import net.scruffy.dermicraft.item.custom.module.ModuleFamilies;
import net.scruffy.dermicraft.util.ModItemUtil;

import java.util.function.Supplier;

public class ModCreativeModeTabs {

    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TAB =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Dermicraft.MOD_ID);

    public static void register(IEventBus eventBus) {
        CREATIVE_MODE_TAB.register(eventBus);
    }

    public static final Supplier<CreativeModeTab> DERMICRAFT_BLOCKS_TAB = CREATIVE_MODE_TAB.register(Dermicraft.MOD_ID + "_blocks_tab",
            () -> CreativeModeTab.builder()
                    .icon(() -> new ItemStack(ModBlocks.INERT_TUMOR.get()))
                    .title(Component.translatable("creativetab.dermicraft.dermicraft_blocks"))
                    .displayItems((itemDisplayParameters, output) -> {

                        // Families are grouped and the families themselves, and the blocks inside each, are in
                        // alphabetical order by display name. "Machines" is the simple machines, tank and craw included;
                        // multiblock machines (the Workbench so far) are their own family after them; the Beaker family (the empty Beaker, then one per fluid) is one unit.

                        ////////////////////Beaker\\\\\\\\\\\\\\\\\\\\
                        buildBeakerContents(output);

                        ////////////////////Calcium Glass\\\\\\\\\\\\\\\\\\\\
                        output.accept(ModBlocks.CALCIUM_GLASS);

                        ////////////////////Flesh Lab Floor\\\\\\\\\\\\\\\\\\\\
                        output.accept(ModBlocks.ANDESITE_LAB_FLOOR);
                        output.accept(ModBlocks.COBBLED_DEEPSLATE_LAB_FLOOR);
                        output.accept(ModBlocks.COBBLESTONE_LAB_FLOOR);
                        output.accept(ModBlocks.DEEPSLATE_LAB_FLOOR);
                        output.accept(ModBlocks.DIORITE_LAB_FLOOR);
                        output.accept(ModBlocks.GRANITE_LAB_FLOOR);
                        output.accept(ModBlocks.STONE_LAB_FLOOR);

                        ////////////////////Innards Duct\\\\\\\\\\\\\\\\\\\\
                        output.accept(ModBlocks.CHARRED_INNARDS_DUCT);
                        output.accept(ModBlocks.CHARRED_INNARDS_NODE);
                        output.accept(ModBlocks.INNARDS_DUCT);
                        output.accept(ModBlocks.INNARDS_NODE);

                        ////////////////////Innards Gate\\\\\\\\\\\\\\\\\\\\
                        output.accept(ModBlocks.INNARDS_GATE_BUFFER);
                        output.accept(ModBlocks.INNARDS_GATE_CONTROLLER);
                        output.accept(ModBlocks.INNARDS_GATE_PORT);

                        ////////////////////Machines\\\\\\\\\\\\\\\\\\\\
                        output.accept(ModBlocks.BRAIN);
                        output.accept(ModBlocks.CRAW);
                        output.accept(ModBlocks.DROOLING_CAULDRON);
                        // No craft recipe yet -- standalone-reachable Evolution/Catalyst path isn't
                        // built (dermicraft-machine-notes.md). Visible in creative for testing only.
                        output.accept(ModBlocks.DROOLING_CRUCIBLE);
                        output.accept(ModBlocks.DROOLING_GEODE);
                        output.accept(ModBlocks.EFFLUENTCER);
                        output.accept(ModBlocks.GRAFTING_TABLE);
                        output.accept(ModBlocks.KNOWLEDGE_VAT);
                        output.accept(ModBlocks.MASTICATOR);
                        output.accept(ModBlocks.METASTASIZER);
                        output.accept(ModBlocks.MR_FARMER);
                        output.accept(ModBlocks.MR_SHEPHERD);
                        output.accept(ModBlocks.MR_LOGGER);
                        output.accept(ModBlocks.MR_HUNTER);
                        output.accept(ModBlocks.MUTATOR);
                        output.accept(ModBlocks.OUTERFACE);
                        output.accept(ModBlocks.RENDER_FURNACE);
                        output.accept(ModBlocks.RENDER_KILN);
                        output.accept(ModBlocks.SKIN_TANK);

                        ////////////////////Multiblock Machines\\\\\\\\\\\\\\\\\\\\
                        // WORKBENCH_TOP is deliberately not offered here -- it's not meant to be
                        // placed by hand, WorkbenchBlock#setPlacedBy auto-places it above the bottom.
                        output.accept(ModBlocks.WORKBENCH);

                        ////////////////////Tumors\\\\\\\\\\\\\\\\\\\\
                        output.accept(ModBlocks.CHARRED_TUMOR);
                        output.accept(ModBlocks.EYE_TUMOR);
                        output.accept(ModBlocks.HOT_BONE); // no craft recipe yet
                        output.accept(ModBlocks.INERT_TUMOR);
                        output.accept(ModBlocks.MARRED_TUMOR);
                        output.accept(ModBlocks.MUSCLE_TUMOR);
                        output.accept(ModBlocks.NERVE_TUMOR);
                        output.accept(ModBlocks.STITCHED_TUMOR);

                    }).build());

    public static final Supplier<CreativeModeTab> DERMICRAFT_ITEMS_TAB = CREATIVE_MODE_TAB.register(Dermicraft.MOD_ID + "_items_tab",
            () -> CreativeModeTab.builder()
                    .icon(() -> new ItemStack(ModItems.SCALPEL.get()))
                    .title(Component.translatable("creativetab.dermicraft.dermicraft_items"))
                    .displayItems((itemDisplayParameters, output) -> {

                        ////////////////////Basic Tools\\\\\\\\\\\\\\\\\\\\
                        output.accept(ModItems.SCALPEL);
                        output.accept(ModItems.PRIMITIVE_SCALPEL);
                        output.accept(ModItems.SUTURE_KIT);
                        output.accept(ModItems.PRIMITIVE_SUTURE_KIT);
                        output.accept(ModItems.FORCEPS);
                        output.accept(ModItems.PRIMITIVE_FORCEPS);
                        output.accept(ModItems.IDEP);
                        output.accept(ModItems.SCRENCH);
                        output.accept(ModItems.UPGRADE_STICK);
                        output.accept(ModItems.DRINKER);
                        output.accept(ModItems.EATER);
                        output.accept(ModItems.SIPPING);
                        output.accept(ModItems.AID);
                        output.accept(ModItems.SUNDER);
                        output.accept(ModItems.SHATTER);
                        output.accept(ModItems.BONE_SHATTER_HEAD);
                        output.accept(ModItems.COPPER_SHATTER_HEAD);
                        output.accept(ModItems.GOLD_SHATTER_HEAD);
                        output.accept(ModItems.EMERALD_SHATTER_HEAD);
                        output.accept(ModItems.IRON_SHATTER_HEAD);
                        output.accept(ModItems.BLAZE_SHATTER_HEAD);
                        output.accept(ModItems.DIAMOND_SHATTER_HEAD);
                        output.accept(ModItems.KNOWLEDGE_SHATTER_HEAD);
                        output.accept(ModItems.NETHERITE_SHATTER_HEAD);
                        output.accept(ModItems.BLADDER);
                        output.accept(ModItems.CHARRED_BLADDER);
                        output.accept(ModItems.FUEL_BLADDER);
                        output.accept(ModItems.CHARRED_FUEL_BLADDER);
                        output.accept(ModItems.FEEDER_BLADDER);
                        output.accept(ModItems.CHARRED_FEEDER_BLADDER);
                        output.accept(ModItems.IRON_SUNDER_CHAIN);
                        output.accept(ModItems.BLAZE_SUNDER_CHAIN);
                        output.accept(ModItems.COPPER_SUNDER_CHAIN);
                        output.accept(ModItems.GOLD_SUNDER_CHAIN);
                        output.accept(ModItems.EMERALD_SUNDER_CHAIN);
                        output.accept(ModItems.DIAMOND_SUNDER_CHAIN);
                        output.accept(ModItems.KNOWLEDGE_SUNDER_CHAIN);
                        output.accept(ModItems.BONE_SUNDER_CHAIN);
                        output.accept(ModItems.NETHERITE_SUNDER_CHAIN);

                        ////////////////////Gadget Modules\\\\\\\\\\\\\\\\\\\\
                        output.accept(ModItems.AGGREGATE_MODULE);
                        output.accept(ModItems.BEAM_MODULE);
                        output.accept(ModItems.FLUID_BYPASS_MODULE);

                        // Safety Modules
                        // The Safety Module Frame, then the six hazard Safety Modules.
                        output.accept(ModItems.SAFETY_MODULE_FRAME);
                        ModItems.HAZARD_SAFETY_MODULES.values().forEach(output::accept);

                        // Gate Modules -- the Frame, then one per world.
                        output.accept(ModItems.GATE_MODULE_FRAME);
                        output.accept(ModItems.OVERWORLD_GATE_MODULE);
                        output.accept(ModItems.NETHER_GATE_MODULE);
                        output.accept(ModItems.END_GATE_MODULE);
                        output.accept(ModItems.CONTROL_MODULE_FRAME);
                        output.accept(ModItems.WARD_MODULE_FRAME);
                        output.accept(ModItems.ENDERDICTION_MODULE);
                        output.accept(ModItems.AMNESIA_MODULE);
                        output.accept(ModItems.EXPLOSION_WARD_MODULE);
                        output.accept(ModItems.MOB_GRIEF_WARD_MODULE);
                        output.accept(ModItems.FARMLAND_TRAMPLE_WARD_MODULE);
                        output.accept(ModItems.WITHER_WARD_MODULE);
                        output.accept(ModItems.FIRE_WARD_MODULE);
                        output.accept(ModItems.ENVIRONMENTAL_WARD_MODULE);
                        output.accept(ModItems.WITHER_BAIT);

                        // Evolution Modules -- the Frame, then one stack per variant of each loaded module (see
                        // ModuleFamilies); Overgrowth is level 1, other levels come from commands.
                        output.accept(ModItems.EVOLUTION_MODULE_FRAME);
                        ModuleFamilies.TIER.createStacks().stream().skip(1).forEach(output::accept); // skip Tier 1: display-only
                        ModuleFamilies.OVERGROWTH.createStacks().forEach(output::accept);
                        ModItems.HAZARD_EVOLUTION_MODULES.values().forEach(output::accept);

                        // Work Speed Modules
                        output.accept(ModItems.WORK_SPEED_MODULE);

                        // Keep-on-Death Modules
                        output.accept(ModItems.SALVAGE_MODULE);
                        output.accept(ModItems.ANCHOR_MODULE);

                        // Capacity Module
                        output.accept(ModItems.CAPACITY_MODULE);

                        // Smelting Module
                        output.accept(ModItems.SMELTING_MODULE);

                        buildFlaskContents(output);
                        buildSyringeContents(output);

                        ////////////////////Parts\\\\\\\\\\\\\\\\\\\\
                        output.accept(ModItems.EYE);
                        output.accept(ModItems.NERVE_CLUSTER);
                        output.accept(ModItems.DENSE_MUSCLE);
                        output.accept(ModItems.BLOOD_NUGGET);
                        output.accept(ModItems.PROTO_BRAIN);
                        output.accept(ModItems.CHASSIS);
                        output.accept(ModItems.MODULE_FRAME);

                        ////////////////////Food\\\\\\\\\\\\\\\\\\\\
                        output.accept(ModItems.MRE);
                        output.accept(ModItems.MEAT_FLAVORED_MEAT);


                        ////////////////////Buckets\\\\\\\\\\\\\\\\\\\\
                        output.accept(ModFluids.CALCIUM_PULP_BUCKET);
                        output.accept(ModFluids.CARBON_PULP_BUCKET);
                        output.accept(ModFluids.PROTEIN_PULP_BUCKET);
                        output.accept(ModFluids.F_STUFF_BUCKET);
                        output.accept(ModFluids.C_STUFF_BUCKET);

                        output.accept(ModFluids.CRUDE_SLURRY_BUCKET);
                        output.accept(ModFluids.CONCENTRATED_SLURRY_BUCKET);

                        output.accept(ModFluids.PRIMITIVE_CATALYST_BUCKET);
                        output.accept(ModFluids.REINFORCING_CATALYST_BUCKET);
                        output.accept(ModFluids.SYNAPSE_CATALYST_BUCKET);
                        output.accept(ModFluids.KINETIC_CATALYST_BUCKET);
                        output.accept(ModFluids.EVOLUTION_CATALYST_BUCKET);
                        output.accept(ModFluids.KNOWLEDGE_COLLOID_BUCKET);

                        output.accept(ModFluids.STONE_PULP_BUCKET);
                        output.accept(ModFluids.SILICA_PULP_BUCKET);
                        output.accept(ModFluids.CLAY_PULP_BUCKET);

                        output.accept(ModFluids.FERROUS_PULP_BUCKET);
                        output.accept(ModFluids.CUPROUS_PULP_BUCKET);
                        output.accept(ModFluids.AUROUS_PULP_BUCKET);

                        output.accept(ModFluids.CELLULOSE_PULP_BUCKET);

                        output.accept(ModFluids.MOLTEN_REDSTONE_BUCKET);
                        output.accept(ModFluids.MOLTEN_QUARTZ_BUCKET);
                        output.accept(ModFluids.MOLTEN_GLOWSTONE_BUCKET);
                        output.accept(ModFluids.MOLTEN_AMETHYST_BUCKET);
                        output.accept(ModFluids.MOLTEN_DIAMOND_BUCKET);                        output.accept(ModFluids.MOLTEN_LAPIS_BUCKET);
                        output.accept(ModFluids.MOLTEN_EMERALD_BUCKET);
                        output.accept(ModFluids.DIRTY_MOLTEN_NETHERITE_BUCKET);
                        output.accept(ModFluids.MOLTEN_NETHERITE_BUCKET);
                        output.accept(ModFluids.BLAZE_COLLOID_BUCKET);
                        output.accept(ModFluids.GHAST_COLLOID_BUCKET);
                        output.accept(ModFluids.WITHER_COLLOID_BUCKET);
                        output.accept(ModFluids.ENDER_COLLOID_BUCKET);
                        output.accept(ModFluids.MOLTEN_SOUL_SILICA_BUCKET);
                        output.accept(ModFluids.FLUX_BUCKET);
                        output.accept(ModFluids.DIRTY_FERROUS_PULP_BUCKET);
                        output.accept(ModFluids.DIRTY_CUPROUS_PULP_BUCKET);
                        output.accept(ModFluids.DIRTY_AUROUS_PULP_BUCKET);
                        output.accept(ModFluids.LUMINOUS_ICHOR_BUCKET);
                        output.accept(ModFluids.INFERNAL_ICHOR_BUCKET);
                        output.accept(ModFluids.WITHER_ICHOR_BUCKET);


                    }).build());


    ////////////////////Helper Methods\\\\\\\\\\\\\\\\\\\\
    private static void buildSyringeContents(CreativeModeTab.Output output) {
        output.accept(ModItems.SYRINGE.get());
        output.accept(ModItems.PRIMITIVE_SYRINGE.get());

        //output.accept(ModItemUtil.buildSyringeStack(Fluids.WATER));
        //output.accept(ModItemUtil.buildSyringeStack(Fluids.LAVA));

        //output.accept(ModItemUtil.buildSyringeStack(ModFluids.SOURCE_CALCIUM_PULP.get()));
        output.accept(ModItemUtil.buildSyringeStack(ModFluids.SOURCE_CRUDE_SLURRY.get()));

        output.accept(ModItemUtil.buildSyringeStack(ModFluids.SOURCE_PRIMITIVE_CATALYST.get()));
        output.accept(ModItemUtil.buildSyringeStack(ModFluids.SOURCE_SYNAPSE_CATALYST.get()));
        output.accept(ModItemUtil.buildSyringeStack(ModFluids.SOURCE_EVOLUTION_CATALYST.get()));
    }

    private static void buildBeakerContents(CreativeModeTab.Output output) {
        output.accept(ModBlocks.BEAKER_ITEM.get());

        output.accept(ModItemUtil.buildBeakerStack(Fluids.WATER));
        output.accept(ModItemUtil.buildBeakerStack(Fluids.LAVA));

        output.accept(ModItemUtil.buildBeakerStack(ModFluids.SOURCE_CALCIUM_PULP.get()));
        output.accept(ModItemUtil.buildBeakerStack(ModFluids.SOURCE_CARBON_PULP.get()));
        output.accept(ModItemUtil.buildBeakerStack(ModFluids.SOURCE_PROTEIN_PULP.get()));
        output.accept(ModItemUtil.buildBeakerStack(ModFluids.SOURCE_F_STUFF.get()));
        output.accept(ModItemUtil.buildBeakerStack(ModFluids.SOURCE_C_STUFF.get()));

        output.accept(ModItemUtil.buildBeakerStack(ModFluids.SOURCE_CRUDE_SLURRY.get()));
        output.accept(ModItemUtil.buildBeakerStack(ModFluids.SOURCE_CONCENTRATED_SLURRY.get()));

        output.accept(ModItemUtil.buildBeakerStack(ModFluids.SOURCE_PRIMITIVE_CATALYST.get()));
        output.accept(ModItemUtil.buildBeakerStack(ModFluids.SOURCE_REINFORCING_CATALYST.get()));
        output.accept(ModItemUtil.buildBeakerStack(ModFluids.SOURCE_SYNAPSE_CATALYST.get()));
        output.accept(ModItemUtil.buildBeakerStack(ModFluids.SOURCE_KINETIC_CATALYST.get()));
        output.accept(ModItemUtil.buildBeakerStack(ModFluids.SOURCE_EVOLUTION_CATALYST.get()));
        output.accept(ModItemUtil.buildBeakerStack(ModFluids.SOURCE_KNOWLEDGE_COLLOID.get()));

        output.accept(ModItemUtil.buildBeakerStack(ModFluids.SOURCE_STONE_PULP.get()));
        output.accept(ModItemUtil.buildBeakerStack(ModFluids.SOURCE_SILICA_PULP.get()));
        output.accept(ModItemUtil.buildBeakerStack(ModFluids.SOURCE_CLAY_PULP.get()));

        output.accept(ModItemUtil.buildBeakerStack(ModFluids.SOURCE_CELLULOSE_PULP.get()));

        output.accept(ModItemUtil.buildBeakerStack(ModFluids.SOURCE_FERROUS_PULP.get()));
        output.accept(ModItemUtil.buildBeakerStack(ModFluids.SOURCE_CUPROUS_PULP.get()));
        output.accept(ModItemUtil.buildBeakerStack(ModFluids.SOURCE_AUROUS_PULP.get()));

        output.accept(ModItemUtil.buildBeakerStack(ModFluids.SOURCE_MOLTEN_REDSTONE.get()));
        output.accept(ModItemUtil.buildBeakerStack(ModFluids.SOURCE_MOLTEN_QUARTZ.get()));
        output.accept(ModItemUtil.buildBeakerStack(ModFluids.SOURCE_MOLTEN_GLOWSTONE.get()));
        output.accept(ModItemUtil.buildBeakerStack(ModFluids.SOURCE_MOLTEN_AMETHYST.get()));
        output.accept(ModItemUtil.buildBeakerStack(ModFluids.SOURCE_MOLTEN_DIAMOND.get()));
        output.accept(ModItemUtil.buildBeakerStack(ModFluids.SOURCE_MOLTEN_LAPIS.get()));
        output.accept(ModItemUtil.buildBeakerStack(ModFluids.SOURCE_MOLTEN_EMERALD.get()));
        output.accept(ModItemUtil.buildBeakerStack(ModFluids.SOURCE_DIRTY_MOLTEN_NETHERITE.get()));
        output.accept(ModItemUtil.buildBeakerStack(ModFluids.SOURCE_MOLTEN_NETHERITE.get()));
        output.accept(ModItemUtil.buildBeakerStack(ModFluids.SOURCE_BLAZE_COLLOID.get()));
        output.accept(ModItemUtil.buildBeakerStack(ModFluids.SOURCE_GHAST_COLLOID.get()));
        output.accept(ModItemUtil.buildBeakerStack(ModFluids.SOURCE_WITHER_COLLOID.get()));
        output.accept(ModItemUtil.buildBeakerStack(ModFluids.SOURCE_ENDER_COLLOID.get()));
        output.accept(ModItemUtil.buildBeakerStack(ModFluids.SOURCE_MOLTEN_SOUL_SILICA.get()));
        output.accept(ModItemUtil.buildBeakerStack(ModFluids.SOURCE_FLUX.get()));
        output.accept(ModItemUtil.buildBeakerStack(ModFluids.SOURCE_DIRTY_FERROUS_PULP.get()));
        output.accept(ModItemUtil.buildBeakerStack(ModFluids.SOURCE_DIRTY_CUPROUS_PULP.get()));
        output.accept(ModItemUtil.buildBeakerStack(ModFluids.SOURCE_DIRTY_AUROUS_PULP.get()));
        output.accept(ModItemUtil.buildBeakerStack(ModFluids.SOURCE_LUMINOUS_ICHOR.get()));
        output.accept(ModItemUtil.buildBeakerStack(ModFluids.SOURCE_INFERNAL_ICHOR.get()));
        output.accept(ModItemUtil.buildBeakerStack(ModFluids.SOURCE_WITHER_ICHOR.get()));

    }

    private static void buildFlaskContents(CreativeModeTab.Output output) {
        output.accept(ModItems.GLASS_FLASK.get());

        output.accept(ModItemUtil.buildFlaskStack(Fluids.WATER));
        output.accept(ModItemUtil.buildFlaskStack(Fluids.LAVA));

        //output.accept(ModItemUtil.buildFlaskStack(ModFluids.SOURCE_CALCIUM_PULP.get()));
        output.accept(ModItemUtil.buildFlaskStack(ModFluids.SOURCE_CARBON_PULP.get()));
        //output.accept(ModItemUtil.buildFlaskStack(ModFluids.SOURCE_PROTEIN_PULP.get()));

        output.accept(ModItemUtil.buildFlaskStack(ModFluids.SOURCE_CRUDE_SLURRY.get()));

        //output.accept(ModItemUtil.buildFlaskStack(ModFluids.SOURCE_PRIMITIVE_CATALYST.get()));
    }
}
