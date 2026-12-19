package net.scruffy.dermicraft.event;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.minecraft.world.item.ItemStack;
import net.scruffy.dermicraft.component.FluidData;
import net.scruffy.dermicraft.interfaces.IHaveFluidData;
import net.scruffy.dermicraft.machine.HazardTooltips;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.scruffy.dermicraft.block.ModBlocks;
import net.scruffy.dermicraft.component.FluidData;
import net.scruffy.dermicraft.component.ModDataComponentTypes;
import net.scruffy.dermicraft.fluid.ModFluidTypes;
import net.scruffy.dermicraft.fluid.ModFluids;
import net.scruffy.dermicraft.item.ModItems;
import net.scruffy.dermicraft.main.Dermicraft;
import net.neoforged.neoforge.fluids.FluidType;

import java.util.function.Supplier;

@EventBusSubscriber(modid = Dermicraft.MOD_ID, value = Dist.CLIENT)
public class ModClientEvents {

    /** Adds the "Hazard:" lines to the tooltip of any item holding a hazardous fluid: buckets, Beakers, Glass Flasks,
     * Syringes and the rest, whatever the way they store it. */
    @SubscribeEvent
    public static void onItemTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        FluidStack fluid = FluidUtil.getFluidContained(stack).orElse(FluidStack.EMPTY);
        if (fluid.isEmpty() && stack.getItem() instanceof IHaveFluidData holder) {
            fluid = stack.getOrDefault(holder.getDataType(), FluidData.EMPTY).getFluidStack();
        }
        event.getToolTip().addAll(HazardTooltips.getLines(fluid));
    }

    @SubscribeEvent
    public static void registerItemColors(RegisterColorHandlersEvent.Item event) {
        registerFluidTint(event, ModItems.SYRINGE.get());
        registerFluidTint(event, ModItems.GLASS_FLASK.get());
        registerFluidTint(event, ModBlocks.BEAKER_ITEM.get());
        registerFluidTint(event, ModItems.BLADDER.get());
        registerFluidTint(event, ModItems.FUEL_BLADDER.get());
        registerFluidTint(event, ModItems.FEEDER_BLADDER.get());

        ////////////////////Buckets\\\\\\\\\\\\\\\\\\\\
        registerBucketTint(event, ModFluids.CALCIUM_PULP_BUCKET.get(), ModFluidTypes.CALCIUM_PULP_FLUID_TYPE);
        registerBucketTint(event, ModFluids.CARBON_PULP_BUCKET.get(), ModFluidTypes.CARBON_PULP_FLUID_TYPE);
        registerBucketTint(event, ModFluids.PROTEIN_PULP_BUCKET.get(), ModFluidTypes.PROTEIN_PULP_FLUID_TYPE);

        registerBucketTint(event, ModFluids.CRUDE_SLURRY_BUCKET.get(), ModFluidTypes.CRUDE_SLURRY_FLUID_TYPE);
        registerBucketTint(event, ModFluids.CONCENTRATED_SLURRY_BUCKET.get(), ModFluidTypes.CONCENTRATED_SLURRY_FLUID_TYPE);

        registerBucketTint(event, ModFluids.PRIMITIVE_CATALYST_BUCKET.get(), ModFluidTypes.PRIMITIVE_CATALYST_FLUID_TYPE);
        registerBucketTint(event, ModFluids.REINFORCING_CATALYST_BUCKET.get(), ModFluidTypes.REINFORCING_CATALYST_FLUID_TYPE);
        registerBucketTint(event, ModFluids.SYNAPSE_CATALYST_BUCKET.get(), ModFluidTypes.SYNAPSE_CATALYST_FLUID_TYPE);
        registerBucketTint(event, ModFluids.KNOWLEDGE_COLLOID_BUCKET.get(), ModFluidTypes.KNOWLEDGE_COLLOID_FLUID_TYPE);
        registerBucketTint(event, ModFluids.KINETIC_CATALYST_BUCKET.get(), ModFluidTypes.KINETIC_CATALYST_FLUID_TYPE);
        registerBucketTint(event, ModFluids.EVOLUTION_CATALYST_BUCKET.get(), ModFluidTypes.EVOLUTION_CATALYST_FLUID_TYPE);

        registerBucketTint(event, ModFluids.STONE_PULP_BUCKET.get(), ModFluidTypes.STONE_PULP_FLUID_TYPE);
        registerBucketTint(event, ModFluids.SILICA_PULP_BUCKET.get(), ModFluidTypes.SILICA_PULP_FLUID_TYPE);
        registerBucketTint(event, ModFluids.CLAY_PULP_BUCKET.get(), ModFluidTypes.CLAY_PULP_FLUID_TYPE);

        registerBucketTint(event, ModFluids.FERROUS_PULP_BUCKET.get(), ModFluidTypes.FERROUS_PULP_FLUID_TYPE);
        registerBucketTint(event, ModFluids.CUPROUS_PULP_BUCKET.get(), ModFluidTypes.CUPROUS_PULP_FLUID_TYPE);
        registerBucketTint(event, ModFluids.AUROUS_PULP_BUCKET.get(), ModFluidTypes.AUROUS_PULP_FLUID_TYPE);

        registerBucketTint(event, ModFluids.CELLULOSE_PULP_BUCKET.get(), ModFluidTypes.CELLULOSE_PULP_FLUID_TYPE);

        registerBucketTint(event, ModFluids.F_STUFF_BUCKET.get(), ModFluidTypes.F_STUFF_FLUID_TYPE);
        registerBucketTint(event, ModFluids.C_STUFF_BUCKET.get(), ModFluidTypes.C_STUFF_FLUID_TYPE);

        registerBucketTint(event, ModFluids.MOLTEN_REDSTONE_BUCKET.get(), ModFluidTypes.MOLTEN_REDSTONE_FLUID_TYPE);
        registerBucketTint(event, ModFluids.MOLTEN_QUARTZ_BUCKET.get(), ModFluidTypes.MOLTEN_QUARTZ_FLUID_TYPE);
        registerBucketTint(event, ModFluids.MOLTEN_GLOWSTONE_BUCKET.get(), ModFluidTypes.MOLTEN_GLOWSTONE_FLUID_TYPE);
        registerBucketTint(event, ModFluids.MOLTEN_AMETHYST_BUCKET.get(), ModFluidTypes.MOLTEN_AMETHYST_FLUID_TYPE);
        registerBucketTint(event, ModFluids.MOLTEN_DIAMOND_BUCKET.get(), ModFluidTypes.MOLTEN_DIAMOND_FLUID_TYPE);        registerBucketTint(event, ModFluids.MOLTEN_LAPIS_BUCKET.get(), ModFluidTypes.MOLTEN_LAPIS_FLUID_TYPE);
        registerBucketTint(event, ModFluids.MOLTEN_EMERALD_BUCKET.get(), ModFluidTypes.MOLTEN_EMERALD_FLUID_TYPE);
        registerBucketTint(event, ModFluids.DIRTY_MOLTEN_NETHERITE_BUCKET.get(), ModFluidTypes.DIRTY_MOLTEN_NETHERITE_FLUID_TYPE);
        registerBucketTint(event, ModFluids.MOLTEN_NETHERITE_BUCKET.get(), ModFluidTypes.MOLTEN_NETHERITE_FLUID_TYPE);
        registerBucketTint(event, ModFluids.BLAZE_COLLOID_BUCKET.get(), ModFluidTypes.BLAZE_COLLOID_FLUID_TYPE);
        registerBucketTint(event, ModFluids.GHAST_COLLOID_BUCKET.get(), ModFluidTypes.GHAST_COLLOID_FLUID_TYPE);
        registerBucketTint(event, ModFluids.WITHER_COLLOID_BUCKET.get(), ModFluidTypes.WITHER_COLLOID_FLUID_TYPE);
        registerBucketTint(event, ModFluids.ENDER_COLLOID_BUCKET.get(), ModFluidTypes.ENDER_COLLOID_FLUID_TYPE);
        registerBucketTint(event, ModFluids.MOLTEN_SOUL_SILICA_BUCKET.get(), ModFluidTypes.MOLTEN_SOUL_SILICA_FLUID_TYPE);
        registerBucketTint(event, ModFluids.FLUX_BUCKET.get(), ModFluidTypes.FLUX_FLUID_TYPE);
        registerBucketTint(event, ModFluids.DIRTY_FERROUS_PULP_BUCKET.get(), ModFluidTypes.DIRTY_FERROUS_PULP_FLUID_TYPE);
        registerBucketTint(event, ModFluids.DIRTY_CUPROUS_PULP_BUCKET.get(), ModFluidTypes.DIRTY_CUPROUS_PULP_FLUID_TYPE);
        registerBucketTint(event, ModFluids.DIRTY_AUROUS_PULP_BUCKET.get(), ModFluidTypes.DIRTY_AUROUS_PULP_FLUID_TYPE);
        registerBucketTint(event, ModFluids.LUMINOUS_ICHOR_BUCKET.get(), ModFluidTypes.LUMINOUS_ICHOR_FLUID_TYPE);
        registerBucketTint(event, ModFluids.INFERNAL_ICHOR_BUCKET.get(), ModFluidTypes.INFERNAL_ICHOR_FLUID_TYPE);
        registerBucketTint(event, ModFluids.WITHER_ICHOR_BUCKET.get(), ModFluidTypes.WITHER_ICHOR_FLUID_TYPE);

        ////////////////////Shatter Heads\\\\\\\\\\\\\\\\\\\\
        registerShatterHeadTint(event, ModItems.IRON_SHATTER_HEAD.get());
        registerShatterHeadTint(event, ModItems.GOLD_SHATTER_HEAD.get());
        registerShatterHeadTint(event, ModItems.COPPER_SHATTER_HEAD.get());
        registerShatterHeadTint(event, ModItems.NETHERITE_SHATTER_HEAD.get());
        registerShatterHeadTint(event, ModItems.EMERALD_SHATTER_HEAD.get());
        registerShatterHeadTint(event, ModItems.BLAZE_SHATTER_HEAD.get());
        registerShatterHeadTint(event, ModItems.KNOWLEDGE_SHATTER_HEAD.get());

        ////////////////////Sunder Chains\\\\\\\\\\\\\\\\\\\\
        // Knowledge only -- every other chain has its own dedicated painted icon (see
        // ModItemModelProvider's singleTextureItem calls), so no generic handler is registered for
        // them; doing so would suddenly apply their own (currently icon-inert) ChainProperties tint
        // on top of hand-painted art that was never designed to be multiplied. Knowledge instead
        // reuses Iron's own texture file, so it needs this tint to read as its own material at all.
        registerKnowledgeSunderChainTint(event, ModItems.KNOWLEDGE_SUNDER_CHAIN.get());
    }

    //////////////HelperMethods\\\\\\\\\\\\\\
    private static void registerFluidTint(RegisterColorHandlersEvent.Item event, Item item) {
        event.register((stack, tintIndex) -> {
            if (tintIndex != 0) return -1;

            FluidData data = stack.getOrDefault(getFluidDataType(), FluidData.EMPTY);
            if (data.isFluidEmpty()) return -1;

            Fluid fluid = data.getFluid();

            if (fluid.isSame(Fluids.LAVA)) return getLavaTint();

            // Fluid Type's color
            int color = IClientFluidTypeExtensions.of(fluid).getTintColor(data.fluidStack());

            //If the ingredientFluid returns "no color" (like -1), give it a default gray or water-blue
            return color == -1 ? getDefaultTint() : color;
        }, item);
    }

    // layer0 (bucket body) stays untinted; layer1 (fill overlay) is tinted with the fluid's color.
    private static void registerBucketTint(RegisterColorHandlersEvent.Item event, Item bucket, Supplier<FluidType> fluidType) {
        event.register((stack, tintIndex) -> {
            if (tintIndex != 1) return -1;
            return IClientFluidTypeExtensions.of(fluidType.get()).getTintColor();
        }, bucket);
    }

    // layer0 (face/tail) is tinted per-material via ModDataMaps.SHATTER_HEAD_PROPERTIES; layer1
    // (piston) stays untinted -- no handler registered for index 1, same "only register the index
    // that needs tinting" shape registerBucketTint uses.
    private static void registerShatterHeadTint(RegisterColorHandlersEvent.Item event, Item head) {
        event.register((stack, tintIndex) -> {
            if (tintIndex != 0) return -1;

            net.scruffy.dermicraft.property.ShatterHeadProperties properties =
                    net.minecraft.core.registries.BuiltInRegistries.ITEM.wrapAsHolder(stack.getItem())
                            .getData(net.scruffy.dermicraft.datagen.datamaps.ModDataMaps.SHATTER_HEAD_PROPERTIES);
            return properties == null ? getDefaultTint() : (0xFF000000 | properties.tint().getValue());
        }, head);
    }

    // layer0 (the whole reused-Iron icon) tinted per-material via ModDataMaps.SUNDER_CHAIN_PROPERTIES
    // -- mirrors registerShatterHeadTint's exact shape, just reading the chain data map instead.
    // Scoped to a single explicit item (Knowledge) rather than a generic per-item helper every chain
    // could opt into -- see the call site's own comment for why the others must NOT get this.
    private static void registerKnowledgeSunderChainTint(RegisterColorHandlersEvent.Item event, Item chain) {
        event.register((stack, tintIndex) -> {
            if (tintIndex != 0) return -1;

            net.scruffy.dermicraft.property.ChainProperties properties =
                    net.minecraft.core.registries.BuiltInRegistries.ITEM.wrapAsHolder(stack.getItem())
                            .getData(net.scruffy.dermicraft.datagen.datamaps.ModDataMaps.SUNDER_CHAIN_PROPERTIES);
            return properties == null ? getDefaultTint() : (0xFF000000 | properties.tint().getValue());
        }, chain);
    }

    private static DataComponentType<FluidData> getFluidDataType() {
        return ModDataComponentTypes.FLUID_DATA.get();
    }

    private static int getDefaultTint() {
        return 0xFFFFFFFF;
    }

    private static int getLavaTint(){
       // return 0xFFD45400; //Used with grayscale backing
        return getDefaultTint();
    }

}
