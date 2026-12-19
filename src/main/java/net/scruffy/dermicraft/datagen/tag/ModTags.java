package net.scruffy.dermicraft.datagen.tag;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.Fluid;
import net.scruffy.dermicraft.main.Dermicraft;

import java.util.List;

public class ModTags {

    public static class Blocks {

        public static final TagKey<Block> COLLECTIBLE = createTag("collectible");
        public static final TagKey<Block> EXTRACTABLE = createTag("harvestable");
        public static final TagKey<Block> INJECTABLE = createTag("injectable");
        public static final TagKey<Block> HAS_SCREEN = createTag("has_screen");
        /** Machines the Upgrade Stick can set and copy. Add a machine here once it is brought up to the overhauled spec. */
        public static final TagKey<Block> UPGRADE_STICK_TARGETS = createTag("upgrade_stick_targets");
        public static final TagKey<Block> SUTABLE = createTag("sutable");
        public static final TagKey<Block> TUMORS = createTag("tumors");
        public static final TagKey<Block> DIPPING_TANKS = createTag("dipping_tanks");

        // Every Lab Floor variant -- what FloorNetwork walks across to find a station's shared pool.
        // A tag rather than a hardcoded block list so the walk needs no changes when a new floor
        // variant is added, and so a future tier split can just become child tags of this one
        // (tier lives on the block TYPE, which is why floors need no block entity at all).
        public static final TagKey<Block> LAB_FLOOR = createTag("lab_floor");

        // What the Aggregate Module lets Eater vacuum directly (see dermicraft-gadget-notes.md ->
        // Eater's material categories) -- loose dirt/sand/gravel/clay/snow, not an exhaustive variant
        // list. A tag rather than a hardcoded block check so the roster can grow (a future dirt/sand
        // variant, e.g.) with a datapack addition, no code change.
        public static final TagKey<Block> AGGREGATE = createTag("aggregate");

        // Aggregate targets that are hazardous to mine plain -- membership alone doesn't make them
        // minable, unlike AGGREGATE above. EaterItem additionally requires the gadget's installed
        // Safety Module hazard tolerance to cover the relevant hazard (THERMAL for this tag) --
        // see the Thermal Safety Module's design note in dermicraft-gadget-notes.md.
        public static final TagKey<Block> AGGREGATE_HOT = createTag("aggregate_hot");

        // Aggregate targets hazardous in a metaphysical rather than thermal sense -- same shape as
        // AGGREGATE_HOT, just gated on Metaphysical tolerance instead of Thermal. Members:
        // Soul Sand and Soul Soil, both tied thematically (and tag-wise) to the Molten Soul Silica
        // fluid's own Metaphysical hazard -- see the fluid_hazard data map.
        public static final TagKey<Block> AGGREGATE_METAPHYSICAL = createTag("aggregate_metaphysical");

        // What the Beam Module lets Eater target instead -- regular stone/ore, independent of
        // Aggregate (see MODULE_BEAM in Items below: the two Modules gate two unrelated material
        // roosters, neither implies the other). Beam mining doesn't hazard-gate the way AGGREGATE_HOT
        // does; the metaphysical destabilization mechanic doesn't care about heat the way a physical
        // vacuum would (see the beam design discussion).
        public static final TagKey<Block> STONE_ORE = createTag("stone_ore");


        private static TagKey<Block> createTag(String name) {
            return BlockTags.create(ResourceLocation.fromNamespaceAndPath(Dermicraft.MOD_ID, name));
        }
    }

    public static class Items {
        public static final TagKey<Item> COLLECTION_TOOLS = createTag("collection_tools");
        public static final TagKey<Item> EXTRACTION_TOOLS = createTag("harvest_tools");
        public static final TagKey<Item> INJECTION_TOOLS = createTag("injection_tools");
        public static final TagKey<Item> SUTURE_TOOLS = createTag("suture_tools");

        /** What may go in Mr. Hunter's weapon slot: every sword and axe, plus Sunder and Shatter. Add an item here (or in a datapack) to allow it. */
        public static final TagKey<Item> HUNTER_WEAPONS = createTag("hunter_weapons");


        public static final TagKey<Item> ANIMAL_MEATS = createTag("animal_meats");


        public static final TagKey<Item> PLANT_FOOD = createTag("plant_food");
        public static final TagKey<Item> MEAT_FOOD = createTag("meat_food");

        public static final TagKey<Item> PART_ITEMS = createTag("part_items");

        public static final TagKey<Item> BIOFUELS = createTag("biofuels");

        /** Stone Pulp items by the amount they are worth: the four-unit blocks (360), the cobble class (270) and the single-unit aggregates (90). */
        public static final TagKey<Item> STONE_PULP_SOLID = createTag("stone_pulp_solid");
        public static final TagKey<Item> STONE_PULP_COBBLE = createTag("stone_pulp_cobble");
        public static final TagKey<Item> STONE_PULP_AGGREGATE = createTag("stone_pulp_aggregate");
        public static final TagKey<Item> SILICA_PULP_SOLID = createTag("silica_pulp_solid");
        public static final TagKey<Item> SILICA_PULP_AGGREGATE = createTag("silica_pulp_aggregate");

        public static final TagKey<Item> CLAY_PULP_SOLID = createTag("clay_pulp_solid");

        // Gadgets with a genuine onboard fuel tank (biofuel-only capability, same restriction Fuel
        // Bladder uses) -- what Workbench Duty 2's passive auto-refill targets. Deliberately NOT
        // every IGadget with a fluid capability: Drinker/Sipping's tanks hold arbitrary payload
        // fluid (drink content, vacuumed liquid) rather than fuel, and would accept a passive
        // biofuel top-off same as any other fluid, silently draining the shared pool dry for a tank
        // that was never meant to burn fuel at all. See Sunder's own fluid-handler registration in
        // ModBusEvents for the capability-side counterpart of this restriction.
        public static final TagKey<Item> FUEL_CONSUMING_GADGETS = createTag("fuel_consuming_gadgets");

        // Gadget Modules (see dermicraft-gadget-notes.md -> Gadget upgrade points -> Modules
        // direction note). Deliberately tags, not a Java enum, so a third-party mod's item can join
        // an existing category via a datapack tag add alone -- e.g. Eater should be able to pick up
        // another mod's tagged item as a working module with zero code on either side.
        public static final TagKey<Item> MODULES = createTag("modules");

        // "Target" family (material/specialty modules -- what Eater's mouth is currently configured
        // to do). Each kind gets its own specific tag; membership IS the whole behavior, no extra
        // data map needed the way Safety Modules need one below.
        public static final TagKey<Item> MODULE_AGGREGATE = createTag("module/aggregate");

        // Beam mining -- targets ModTags.Blocks.STONE_ORE, independently of Aggregate (see that
        // tag's own comment). Drops/break-speed simulate a stone pickaxe at base level regardless of
        // the block's real requirement (always breaks; higher-tier ores just won't drop their
        // resource until Eater itself gets strengthened later -- see the beam design discussion).
        public static final TagKey<Item> MODULE_BEAM = createTag("module/beam");

        /** Saplings that only grow as a 2 x 2 of four (dark oak). Mr. Logger plants these only as a full 2 x 2 and never alone.
         * No vanilla or common tag covers this (only minecraft:saplings, which lists them all), so it is ours. */
        public static final TagKey<Item> SAPLINGS_2X2 = createTag("saplings_2x2");

        // "Fluid" family -- mundane "can target through plain fluid at all," kept deliberately
        // separate from hazard tolerance (see the Safety Modules) so kelp/fish-style combos (which
        // live in ordinary water) stay cheap regardless of hazard progression.
        public static final TagKey<Item> MODULE_FLUID_BYPASS = createTag("module/fluid_bypass");

        // Hazard modules, by kind -- so a recipe or a pack can ask for "any Safety Module" or "any hazard Evolution
        // Module". WHICH hazard each grants lives in the hazard_module item data map.
        public static final TagKey<Item> MODULE_HAZARD_SAFETY = createTag("module/hazard_safety");
        public static final TagKey<Item> MODULE_HAZARD_EVOLUTION = createTag("module/hazard_evolution");

        // "Work Speed" family -- same kind-vs-data split as the other property-driven modules: generic membership only
        // here, WHICH multiplier a specific one grants lives in
        // ModDataMaps.WORK_SPEED_MODULE_PROPERTIES.
        public static final TagKey<Item> MODULE_WORK_SPEED = createTag("module/work_speed");

        // "Keep on Death" family -- same kind-vs-data split as Safety/Work Speed Modules: generic
        // membership only here, WHICH tier (consumed Salvage vs. permanent Anchor) a specific one
        // is lives in ModDataMaps.KEEP_ON_DEATH_MODULE_PROPERTIES.
        public static final TagKey<Item> MODULE_KEEP_ON_DEATH = createTag("module/keep_on_death");

        // "Capacity" family -- generic membership only, WHICH mB bonus a specific one grants lives
        // in ModDataMaps.CAPACITY_MODULE_PROPERTIES. Fluid-only for now; item-capacity is an
        // explicitly deferred future extension.
        public static final TagKey<Item> MODULE_CAPACITY = createTag("module/capacity");

        // "Smelting" family -- generic membership only, no data map needed (unlike Safety/Work Speed/
        // Capacity): the effect is uniform (substitute a real SmeltingRecipe result, same as Blaze
        // Colloid's own auto-smelt trait) with no per-material variation to key off of. Universal
        // slot -- competes with every other Module for the same slot(s), not a dedicated reservation.
        public static final TagKey<Item> MODULE_SMELTING = createTag("module/smelting");

        // Mr. Hunter's Gate modules (Overworld, Nether, End); which one is which comes from HunterGate, not a data map.
        public static final TagKey<Item> MODULE_GATE = createTag("module/gate");

        // Mr. Hunter's Enderdiction Module: kind only, the effect is uniform.
        public static final TagKey<Item> MODULE_ENDERDICTION = createTag("module/enderdiction");

        // The Ward Modules (Explosion, Mob Grief, Farmland Trample, Wither, Fire and the Environmental Ward); which protections each
        // grants comes from the ward_module data map.
        public static final TagKey<Item> MODULE_WARD = createTag("module/ward");

        // Mr. Hunter's Amnesia Module: kind only, the effect is uniform (see Amnesia); the mobs it skips are the amnesia_immune entity tag.
        public static final TagKey<Item> MODULE_AMNESIA = createTag("module/amnesia");

        private static TagKey<Item> createTag(String name) {
            return ItemTags.create(ResourceLocation.fromNamespaceAndPath(Dermicraft.MOD_ID, name));
        }
    }

    public static class EntityTypes {
        // Denylist, not an allowlist -- most living things bleed, so exceptions are named
        // explicitly rather than requiring every bleedable mob to be tagged in. A new mob added to
        // the game (or another mod) is bleedable by default without needing to be added here.
        public static final TagKey<EntityType<?>> NOT_BLEEDABLE = createTag("not_bleedable");

        /** Hostile mobs Mr. Hunter never hits: bosses (the common {@code c:bosses} tag) and the Warden. Add an entity type here
         * (or in a datapack) to make Hunter leave it alone. */
        public static final TagKey<EntityType<?>> HUNTER_IGNORES = createTag("hunter_ignores");

        /** The hostile mobs each Gate module of Mr. Hunter stands for (see {@code HunterGate}). A data pack can add a modded
         * dimension's mobs to the Overworld pool (the Overworld Gate is the one meant for modded dimensions). */
        public static final TagKey<EntityType<?>> HUNTER_POOL_OVERWORLD = createTag("hunter_pool/overworld");
        public static final TagKey<EntityType<?>> HUNTER_POOL_NETHER = createTag("hunter_pool/nether");
        public static final TagKey<EntityType<?>> HUNTER_POOL_END = createTag("hunter_pool/end");
        /** Mobs a Gate never blocks from spawning naturally in Hunter's box, and whose bait needs no Gate: endermen spawn in all three worlds. */
        public static final TagKey<EntityType<?>> HUNTER_GATE_ALWAYS_ALLOWED = createTag("hunter_gate_always_allowed");

        /** The mobs an Enderdiction Module affects inside Mr. Hunter's box: they cannot teleport (any mob whose teleport fires
         * NeoForge's ender-teleport event, as endermen and shulkers do) and cannot pick up or place blocks (any mob that asks the
         * mob-griefing event first). A data pack can add a modded teleporter. */
        public static final TagKey<EntityType<?>> ENDERDICTION_AFFECTED = createTag("enderdiction_affected");

        /** Mobs an Amnesia Module cannot make forget a hit: the bosses and the Warden. They keep their target and retaliate normally. */
        public static final TagKey<EntityType<?>> AMNESIA_IMMUNE = createTag("amnesia_immune");

        private static TagKey<EntityType<?>> createTag(String name) {
            return TagKey.create(Registries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath(Dermicraft.MOD_ID, name));
        }
    }

    public static class Fluids {
        public static final TagKey<Fluid> BIOFUELS = createTag("biofuels");

        public static final TagKey<Fluid> THICK = createTag("thick");
        public static final TagKey<Fluid> THIN = createTag("thin");

        private static TagKey<Fluid> createTag(String name) {
            return FluidTags.create(ResourceLocation.fromNamespaceAndPath(Dermicraft.MOD_ID, name));
        }
    }
}
