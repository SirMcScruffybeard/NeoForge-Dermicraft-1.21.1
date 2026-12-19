package net.scruffy.dermicraft.datagen.tag;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.ItemTagsProvider;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.scruffy.dermicraft.fluid.ModFluids;
import net.scruffy.dermicraft.item.ModItems;
import net.scruffy.dermicraft.item.custom.module.HazardModuleVariant;
import net.scruffy.dermicraft.main.Dermicraft;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.CompletableFuture;

public class ModItemTagProvider extends ItemTagsProvider {
    public ModItemTagProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider, CompletableFuture<TagLookup<Block>> blockTags, @Nullable ExistingFileHelper existingFileHelper) {
        super(output, lookupProvider, blockTags, Dermicraft.MOD_ID, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {

        tag(ModTags.Items.COLLECTION_TOOLS)
                .add(ModItems.FORCEPS.get())
                .add(ModItems.PRIMITIVE_FORCEPS.get())

        ;

        tag(ModTags.Items.EXTRACTION_TOOLS)
                .add(ModItems.SCALPEL.get())
                .add(ModItems.PRIMITIVE_SCALPEL.get())
        ;

        tag(ModTags.Items.HUNTER_WEAPONS)
                .addTag(ItemTags.SWORDS)
                .addTag(ItemTags.AXES)
                .add(ModItems.SUNDER.get())
                .add(ModItems.SHATTER.get())
        ;

        tag(ModTags.Items.INJECTION_TOOLS)
                .add(ModItems.SYRINGE.get())
                .add(ModItems.PRIMITIVE_SYRINGE.get())

        ;

        tag(ModTags.Items.SUTURE_TOOLS)
                .add(ModItems.SUTURE_KIT.get())
                .add(ModItems.PRIMITIVE_SUTURE_KIT.get());

        // Sunder is a chainsaw-style sword/axe hybrid -- vanilla's own is-this-a-sword/is-this-an-axe
        // tags, not just the Tool component below, so enchantment compatibility, mob AI checks, etc.
        // treat it the same as a real sword and a real axe.
        tag(ItemTags.SWORDS).add(ModItems.SUNDER.get());
        tag(ItemTags.AXES).add(ModItems.SUNDER.get());


        tag(ModTags.Items.ANIMAL_MEATS)
                .addTag(Tags.Items.FOODS_RAW_MEAT)
                .addTag(Tags.Items.FOODS_RAW_FISH)
                .add(Items.ROTTEN_FLESH)
        ;

        tag(ModTags.Items.PLANT_FOOD)
                .addTag(Tags.Items.FOODS_BREAD)
                .addTag(Tags.Items.FOODS_FRUIT)
                .addTag(Tags.Items.FOODS_BERRY)
                .addTag(Tags.Items.FOODS_VEGETABLE)
                .addTag(Tags.Items.FOODS_PIE)
                .add(Items.BAKED_POTATO)
        ;

        tag(ModTags.Items.MEAT_FOOD)
                .addTag(ModTags.Items.ANIMAL_MEATS)
                .addTag(Tags.Items.FOODS_COOKED_MEAT)
                .addTag(Tags.Items.FOODS_COOKED_FISH)
                .add(ModItems.MEAT_FLAVORED_MEAT.get())
                .add(ModItems.BLOOD_NUGGET.get())
        ;

        tag(ModTags.Items.PART_ITEMS)
                .add(ModItems.EYE.get())
                .add(ModItems.DENSE_MUSCLE.get())
                .add(ModItems.NERVE_CLUSTER.get())
        ;

        tag(ModTags.Items.BIOFUELS)
                .add(ModFluids.CRUDE_SLURRY_BUCKET.get())
                .add(ModFluids.CONCENTRATED_SLURRY_BUCKET.get())

        ;

        tag(ModTags.Items.FUEL_CONSUMING_GADGETS)
                .add(ModItems.SUNDER.get())
                .add(ModItems.SHATTER.get())
                .add(ModItems.EATER.get())
        ;

        tag(ModTags.Items.MODULES)
                .add(ModItems.AGGREGATE_MODULE.get())
                .add(ModItems.BEAM_MODULE.get())
                .add(ModItems.FLUID_BYPASS_MODULE.get())
                .add(ModItems.SAFETY_MODULE_FRAME.get())
                .addTag(ModTags.Items.MODULE_HAZARD_SAFETY)
                .add(ModItems.EVOLUTION_MODULE_FRAME.get())
                .add(ModItems.TIER_EVOLUTION_MODULE.get())
                .add(ModItems.OVERGROWTH_EVOLUTION_MODULE.get())
                .addTag(ModTags.Items.MODULE_HAZARD_EVOLUTION)
                .add(ModItems.WORK_SPEED_MODULE.get())
                .add(ModItems.SALVAGE_MODULE.get())
                .add(ModItems.ANCHOR_MODULE.get())
                .add(ModItems.CAPACITY_MODULE.get())
                .add(ModItems.SMELTING_MODULE.get())
                .add(ModItems.GATE_MODULE_FRAME.get())
                .add(ModItems.WARD_MODULE_FRAME.get())
                .add(ModItems.CONTROL_MODULE_FRAME.get())
                .addTag(ModTags.Items.MODULE_GATE)
                .addTag(ModTags.Items.MODULE_ENDERDICTION)
                .addTag(ModTags.Items.MODULE_WARD)
                .addTag(ModTags.Items.MODULE_AMNESIA)
        ;

        tag(ModTags.Items.MODULE_ENDERDICTION)
                .add(ModItems.ENDERDICTION_MODULE.get());

        tag(ModTags.Items.MODULE_AMNESIA)
                .add(ModItems.AMNESIA_MODULE.get());

        tag(ModTags.Items.MODULE_WARD)
                .add(ModItems.EXPLOSION_WARD_MODULE.get())
                .add(ModItems.MOB_GRIEF_WARD_MODULE.get())
                .add(ModItems.FARMLAND_TRAMPLE_WARD_MODULE.get())
                .add(ModItems.WITHER_WARD_MODULE.get())
                .add(ModItems.FIRE_WARD_MODULE.get())
                .add(ModItems.ENVIRONMENTAL_WARD_MODULE.get());

        tag(ModTags.Items.MODULE_GATE)
                .add(ModItems.OVERWORLD_GATE_MODULE.get())
                .add(ModItems.NETHER_GATE_MODULE.get())
                .add(ModItems.END_GATE_MODULE.get());

        // Hazard modules by kind: the six variants of each (see HazardModuleVariant).
        for (HazardModuleVariant variant : HazardModuleVariant.values()) {
            tag(ModTags.Items.MODULE_HAZARD_SAFETY).add(ModItems.getHazardSafetyModule(variant));
            tag(ModTags.Items.MODULE_HAZARD_EVOLUTION).add(ModItems.getHazardEvolutionModule(variant));
        }

        tag(ModTags.Items.MODULE_AGGREGATE)
                .add(ModItems.AGGREGATE_MODULE.get())
        ;

        tag(ModTags.Items.SAPLINGS_2X2)
                .add(Items.DARK_OAK_SAPLING);

        tag(ModTags.Items.MODULE_BEAM)
                .add(ModItems.BEAM_MODULE.get())
        ;

        tag(ModTags.Items.MODULE_FLUID_BYPASS)
                .add(ModItems.FLUID_BYPASS_MODULE.get())
        ;

        tag(ModTags.Items.MODULE_WORK_SPEED)
                .add(ModItems.WORK_SPEED_MODULE.get())
        ;

        tag(ModTags.Items.MODULE_KEEP_ON_DEATH)
                .add(ModItems.SALVAGE_MODULE.get())
                .add(ModItems.ANCHOR_MODULE.get())
        ;

        tag(ModTags.Items.MODULE_CAPACITY)
                .add(ModItems.CAPACITY_MODULE.get())
        ;

        tag(ModTags.Items.MODULE_SMELTING)
                .add(ModItems.SMELTING_MODULE.get())
        ;

        tag(ModTags.Items.STONE_PULP_SOLID)
                .add(Items.STONE)
                .add(Items.SMOOTH_STONE)
                .add(Items.ANDESITE)
                .add(Items.DIORITE)
                .add(Items.GRANITE)
                .add(Items.DEEPSLATE)
                .add(Items.CALCITE)
                .add(Items.TUFF)
                .add(Items.DRIPSTONE_BLOCK)
        ;

        tag(ModTags.Items.STONE_PULP_COBBLE)
                .add(Items.COBBLESTONE)
                .add(Items.COBBLED_DEEPSLATE)
        ;

        tag(ModTags.Items.STONE_PULP_AGGREGATE)
                .add(Items.GRAVEL)
                .add(Items.POINTED_DRIPSTONE)
        ;

        tag(ModTags.Items.SILICA_PULP_SOLID)
                .add(Items.SANDSTONE)
                .add(Items.RED_SANDSTONE)
        ;

        tag(ModTags.Items.SILICA_PULP_AGGREGATE)
                .add(Items.SAND)
                .add(Items.RED_SAND)
        ;

        // The four-unit clay items: the Clay Block and every plain and glazed terracotta, 360 mB each. Brick, Bricks, Flower Pot
        // and Clay Ball deliberately stay out (different amounts), so they have their own Masticator recipes in ModRecipeProvider.
        tag(ModTags.Items.CLAY_PULP_SOLID)
                .add(Items.CLAY)
                .add(Items.TERRACOTTA)
                .add(Items.WHITE_TERRACOTTA)
                .add(Items.ORANGE_TERRACOTTA)
                .add(Items.MAGENTA_TERRACOTTA)
                .add(Items.LIGHT_BLUE_TERRACOTTA)
                .add(Items.YELLOW_TERRACOTTA)
                .add(Items.LIME_TERRACOTTA)
                .add(Items.PINK_TERRACOTTA)
                .add(Items.GRAY_TERRACOTTA)
                .add(Items.LIGHT_GRAY_TERRACOTTA)
                .add(Items.CYAN_TERRACOTTA)
                .add(Items.PURPLE_TERRACOTTA)
                .add(Items.BLUE_TERRACOTTA)
                .add(Items.BROWN_TERRACOTTA)
                .add(Items.GREEN_TERRACOTTA)
                .add(Items.RED_TERRACOTTA)
                .add(Items.BLACK_TERRACOTTA)
                .add(Items.WHITE_GLAZED_TERRACOTTA)
                .add(Items.ORANGE_GLAZED_TERRACOTTA)
                .add(Items.MAGENTA_GLAZED_TERRACOTTA)
                .add(Items.LIGHT_BLUE_GLAZED_TERRACOTTA)
                .add(Items.YELLOW_GLAZED_TERRACOTTA)
                .add(Items.LIME_GLAZED_TERRACOTTA)
                .add(Items.PINK_GLAZED_TERRACOTTA)
                .add(Items.GRAY_GLAZED_TERRACOTTA)
                .add(Items.LIGHT_GRAY_GLAZED_TERRACOTTA)
                .add(Items.CYAN_GLAZED_TERRACOTTA)
                .add(Items.PURPLE_GLAZED_TERRACOTTA)
                .add(Items.BLUE_GLAZED_TERRACOTTA)
                .add(Items.BROWN_GLAZED_TERRACOTTA)
                .add(Items.GREEN_GLAZED_TERRACOTTA)
                .add(Items.RED_GLAZED_TERRACOTTA)
                .add(Items.BLACK_GLAZED_TERRACOTTA)
        ;

    }
}
