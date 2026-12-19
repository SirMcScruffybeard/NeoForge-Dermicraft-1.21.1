package net.scruffy.dermicraft.datagen.tag;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.FluidTagsProvider;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.scruffy.dermicraft.fluid.ModFluids;
import net.scruffy.dermicraft.main.Dermicraft;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.CompletableFuture;

public class ModFluidTagProvider extends FluidTagsProvider {
    public ModFluidTagProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> provider, @Nullable ExistingFileHelper existingFileHelper) {
        super(output, provider, Dermicraft.MOD_ID, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {

        tag(FluidTags.WATER)

        ;

        tag(FluidTags.LAVA)

        ;

        tag(ModTags.Fluids.BIOFUELS)
                .add(ModFluids.SOURCE_CRUDE_SLURRY.get())
                .add(ModFluids.SOURCE_CONCENTRATED_SLURRY.get())
        ;

        tag(ModTags.Fluids.THICK)
                .add(ModFluids.SOURCE_CALCIUM_PULP.get())
                .add(ModFluids.SOURCE_CARBON_PULP.get())
                .add(ModFluids.SOURCE_PROTEIN_PULP.get())

                .add(ModFluids.SOURCE_CRUDE_SLURRY.get())
                .add(ModFluids.SOURCE_CONCENTRATED_SLURRY.get())

                .add(ModFluids.SOURCE_STONE_PULP.get())
                .add(ModFluids.SOURCE_SILICA_PULP.get())
                .add(ModFluids.SOURCE_CLAY_PULP.get())

                .add(ModFluids.SOURCE_FERROUS_PULP.get())
                .add(ModFluids.SOURCE_CUPROUS_PULP.get())
                .add(ModFluids.SOURCE_AUROUS_PULP.get())

                .add(ModFluids.SOURCE_CELLULOSE_PULP.get())

                .add(ModFluids.SOURCE_MOLTEN_REDSTONE.get())
                .add(ModFluids.SOURCE_MOLTEN_QUARTZ.get())
                .add(ModFluids.SOURCE_MOLTEN_GLOWSTONE.get())
                .add(ModFluids.SOURCE_MOLTEN_AMETHYST.get())
                .add(ModFluids.SOURCE_MOLTEN_DIAMOND.get())                .add(ModFluids.SOURCE_MOLTEN_LAPIS.get())
                .add(ModFluids.SOURCE_MOLTEN_EMERALD.get())
                .add(ModFluids.SOURCE_DIRTY_MOLTEN_NETHERITE.get())
                .add(ModFluids.SOURCE_MOLTEN_NETHERITE.get())
                .add(ModFluids.SOURCE_MOLTEN_SOUL_SILICA.get())
                .add(ModFluids.SOURCE_DIRTY_FERROUS_PULP.get())
                .add(ModFluids.SOURCE_DIRTY_CUPROUS_PULP.get())
                .add(ModFluids.SOURCE_DIRTY_AUROUS_PULP.get())
                .add(ModFluids.SOURCE_LUMINOUS_ICHOR.get())
                .add(ModFluids.SOURCE_INFERNAL_ICHOR.get())
                .add(ModFluids.SOURCE_WITHER_ICHOR.get())
        ;

        tag(ModTags.Fluids.THIN)
                .add(Fluids.WATER)
                .add(ModFluids.SOURCE_PRIMITIVE_CATALYST.get())
                .add(ModFluids.SOURCE_SYNAPSE_CATALYST.get())
                .add(ModFluids.SOURCE_EVOLUTION_CATALYST.get())
                .add(ModFluids.SOURCE_FLUX.get())
                .add(ModFluids.SOURCE_KNOWLEDGE_COLLOID.get())
        ;
    }

}