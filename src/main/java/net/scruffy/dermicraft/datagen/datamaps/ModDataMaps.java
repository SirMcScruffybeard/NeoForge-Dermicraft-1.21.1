package net.scruffy.dermicraft.datagen.datamaps;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.registries.datamaps.DataMapType;
import net.neoforged.neoforge.registries.datamaps.RegisterDataMapTypesEvent;
import net.scruffy.dermicraft.component.HazardModuleData;
import net.scruffy.dermicraft.main.Dermicraft;
import net.scruffy.dermicraft.property.*;

@EventBusSubscriber(modid = Dermicraft.MOD_ID)
public class ModDataMaps {
    public static final DataMapType<Fluid, BiofuelProperties> BIOFUELS =
            DataMapType.builder(
                            ResourceLocation.fromNamespaceAndPath(Dermicraft.MOD_ID, "biofuels"),
                            Registries.FLUID,
                            BiofuelProperties.CODEC
                    )
                    .build();

    public static final DataMapType<Fluid, EdibleFluidProperties> EDIBLE_FLUID =
            DataMapType.builder(
                            ResourceLocation.fromNamespaceAndPath(Dermicraft.MOD_ID, "edible_fluid"),
                            Registries.FLUID,
                            EdibleFluidProperties.CODEC
                    )
                    .build();

    /** How hazardous a fluid is, as numbers -- see {@link net.scruffy.dermicraft.hazard.FluidHazardData}. Thresholds
     * come from the server config. Synced so the client can read it for tooltips and the Tablet reveal, and editable
     * by a data pack, which is how another mod's fluids join the hazard rules. */
    public static final DataMapType<Fluid, net.scruffy.dermicraft.hazard.FluidHazardData> FLUID_HAZARD =
            DataMapType.builder(
                            ResourceLocation.fromNamespaceAndPath(Dermicraft.MOD_ID, "fluid_hazard"),
                            Registries.FLUID,
                            net.scruffy.dermicraft.hazard.FluidHazardData.CODEC
                    )
                    .synced(net.scruffy.dermicraft.hazard.FluidHazardData.CODEC, true)
                    .build();

    /** Per-material Sunder chain stats, keyed on the chain Item -- see {@link ChainProperties}. */
    public static final DataMapType<Item, ChainProperties> SUNDER_CHAIN_PROPERTIES =
            DataMapType.builder(
                            ResourceLocation.fromNamespaceAndPath(Dermicraft.MOD_ID, "sunder_chain_properties"),
                            Registries.ITEM,
                            ChainProperties.CODEC
                    )
                    .build();

/** Which hazard family and level a hazard module item grants -- see {@link HazardModuleData}. Safety and     * Evolution hazard modules share it; what the grant does (temporary tolerance, or a permanent evolution) comes     * from the item class. Synced to clients so tooltips and screens can read it, and editable by a datapack. */    public static final DataMapType<Item, HazardModuleData> HAZARD_MODULE =            DataMapType.builder(                            ResourceLocation.fromNamespaceAndPath(Dermicraft.MOD_ID, "hazard_module"),                            Registries.ITEM,                            HazardModuleData.CODEC                    )                    .synced(HazardModuleData.CODEC, true)                    .build();

    /** Which mobs can be mechanically decapitated -- scoped for now to mobs that already have a
     * real vanilla head/skull item (Skeleton, Wither Skeleton, Zombie, Creeper, Piglin), per the
     * design decision not to author brand-new head items for every mob type yet. Bare Item value
     * (no wrapper record) since "does this mob have a head to drop" is the whole question -- no
     * per-mob nuance needed beyond which item that head is. */
    public static final DataMapType<EntityType<?>, Item> DECAPITATION_HEADS =
            DataMapType.builder(
                            ResourceLocation.fromNamespaceAndPath(Dermicraft.MOD_ID, "decapitation_heads"),
                            Registries.ENTITY_TYPE,
                            BuiltInRegistries.ITEM.byNameCodec()
                    )
                    .build();

    /** Per-material Shatter head stats, keyed on the head Item -- see {@link ShatterHeadProperties}. */
    public static final DataMapType<Item, ShatterHeadProperties> SHATTER_HEAD_PROPERTIES =
            DataMapType.builder(
                            ResourceLocation.fromNamespaceAndPath(Dermicraft.MOD_ID, "shatter_head_properties"),
                            Registries.ITEM,
                            ShatterHeadProperties.CODEC
                    )
                    .build();

    /** Per-item speed multiplier for a Work Speed Module -- see {@link WorkSpeedModuleProperties}.
     * Kind (is this a Work Speed Module at all) lives on {@code ModTags.Items.MODULE_WORK_SPEED};
     * this data map is specifically WHAT multiplier a given one grants. */
    public static final DataMapType<Item, WorkSpeedModuleProperties> WORK_SPEED_MODULE_PROPERTIES =
            DataMapType.builder(
                            ResourceLocation.fromNamespaceAndPath(Dermicraft.MOD_ID, "work_speed_module_properties"),
                            Registries.ITEM,
                            WorkSpeedModuleProperties.CODEC
                    )
                    .build();

    /** Which tier a Keep-on-Death Module is -- see {@link KeepOnDeathModuleProperties}. Kind (is
     * this a Keep-on-Death Module at all) lives on {@code ModTags.Items.MODULE_KEEP_ON_DEATH}. */
    public static final DataMapType<Item, KeepOnDeathModuleProperties> KEEP_ON_DEATH_MODULE_PROPERTIES =
            DataMapType.builder(
                            ResourceLocation.fromNamespaceAndPath(Dermicraft.MOD_ID, "keep_on_death_module_properties"),
                            Registries.ITEM,
                            KeepOnDeathModuleProperties.CODEC
                    )
                    .build();

    /** How much mB a Capacity Module adds -- see {@link CapacityModuleProperties}. Kind lives on
     * {@code ModTags.Items.MODULE_CAPACITY}. */
    public static final DataMapType<Item, CapacityModuleProperties> CAPACITY_MODULE_PROPERTIES =
            DataMapType.builder(
                            ResourceLocation.fromNamespaceAndPath(Dermicraft.MOD_ID, "capacity_module_properties"),
                            Registries.ITEM,
                            CapacityModuleProperties.CODEC
                    )
                    .build();

    /** Which mob a bait item spawns in Mr. Hunter's field, and how many of the item a spawn uses -- see {@link HunterBaitProperties}. */
    public static final DataMapType<Item, net.scruffy.dermicraft.property.HunterBaitProperties> HUNTER_BAIT =
            DataMapType.builder(
                            ResourceLocation.fromNamespaceAndPath(Dermicraft.MOD_ID, "hunter_bait"),
                            Registries.ITEM,
                            net.scruffy.dermicraft.property.HunterBaitProperties.CODEC
                    )
                    // Synced: the bait slots check it on the client too, or a bait could not be placed by hand.
                    .synced(net.scruffy.dermicraft.property.HunterBaitProperties.CODEC, false)
                    .build();

    /** What a module costs its host in fuel each time it acts -- see {@link net.scruffy.dermicraft.property.ModuleFuelProperties}. Server-side only. */
    public static final DataMapType<Item, net.scruffy.dermicraft.property.ModuleFuelProperties> MODULE_FUEL =
            DataMapType.builder(
                            ResourceLocation.fromNamespaceAndPath(Dermicraft.MOD_ID, "module_fuel"),
                            Registries.ITEM,
                            net.scruffy.dermicraft.property.ModuleFuelProperties.CODEC
                    )
                    .build();

    /** Which protections a Ward Module grants -- see {@link net.scruffy.dermicraft.property.WardModuleProperties}. Kind lives on {@code ModTags.Items.MODULE_WARD}. */
    public static final DataMapType<Item, net.scruffy.dermicraft.property.WardModuleProperties> WARD_MODULE =
            DataMapType.builder(
                            ResourceLocation.fromNamespaceAndPath(Dermicraft.MOD_ID, "ward_module"),
                            Registries.ITEM,
                            net.scruffy.dermicraft.property.WardModuleProperties.CODEC
                    )
                    // Synced: the module's tooltip lists the protections it grants, and it is built on the client.
                    .synced(net.scruffy.dermicraft.property.WardModuleProperties.CODEC, false)
                    .build();

    /** What Mr. Shepherd can harvest from a mob without killing it -- see {@link net.scruffy.dermicraft.property.ShepherdHarvestProperties}. */
    public static final DataMapType<EntityType<?>, net.scruffy.dermicraft.property.ShepherdHarvestProperties> SHEPHERD_HARVEST =
            DataMapType.builder(
                            ResourceLocation.fromNamespaceAndPath(Dermicraft.MOD_ID, "shepherd_harvest"),
                            Registries.ENTITY_TYPE,
                            net.scruffy.dermicraft.property.ShepherdHarvestProperties.CODEC
                    )
                    // Synced: the Harvest option's tooltip lists what this gives, and it is built on the client.
                    .synced(net.scruffy.dermicraft.property.ShepherdHarvestProperties.CODEC, false)
                    .build();

    /** What Mr. Logger needs to harvest a kind of leaves -- see {@link net.scruffy.dermicraft.property.LoggerLeafProperties}. */
    public static final DataMapType<net.minecraft.world.level.block.Block, net.scruffy.dermicraft.property.LoggerLeafProperties> LOGGER_LEAVES =
            DataMapType.builder(
                            ResourceLocation.fromNamespaceAndPath(Dermicraft.MOD_ID, "logger_leaves"),
                            Registries.BLOCK,
                            net.scruffy.dermicraft.property.LoggerLeafProperties.CODEC
                    )
                    // Synced: the input row checks it on the client, and the leaf option's tooltip lists it.
                    .synced(net.scruffy.dermicraft.property.LoggerLeafProperties.CODEC, false)
                    .build();

    @SubscribeEvent
    public static void register(RegisterDataMapTypesEvent event) {
        event.register(LOGGER_LEAVES);
        event.register(SHEPHERD_HARVEST);
        event.register(BIOFUELS);
        event.register(EDIBLE_FLUID);
        event.register(FLUID_HAZARD);
        event.register(SUNDER_CHAIN_PROPERTIES);
        event.register(HAZARD_MODULE);
        event.register(DECAPITATION_HEADS);
        event.register(SHATTER_HEAD_PROPERTIES);
        event.register(WORK_SPEED_MODULE_PROPERTIES);
        event.register(KEEP_ON_DEATH_MODULE_PROPERTIES);
        event.register(CAPACITY_MODULE_PROPERTIES);
        event.register(HUNTER_BAIT);
        event.register(MODULE_FUEL);
        event.register(WARD_MODULE);
    }
}
