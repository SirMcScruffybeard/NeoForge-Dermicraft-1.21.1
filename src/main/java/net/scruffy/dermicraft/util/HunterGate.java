package net.scruffy.dermicraft.util;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.registries.DeferredItem;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.scruffy.dermicraft.datagen.tag.ModTags;
import net.scruffy.dermicraft.item.ModItems;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.function.Supplier;

/**
 * The three Gate modules of Mr. Hunter: one per world, each standing for that world's mob pool (an entity-type tag a data pack
 * can edit). With any Gate installed the Hunter lets only the installed Gates' pools, and the always-allowed mobs (endermen),
 * spawn naturally in its box, and a bait's mob must belong to the Hunter's home dimension or to an installed Gate's pool.
 */
public enum HunterGate {
    OVERWORLD(() -> ModItems.OVERWORLD_GATE_MODULE, Level.OVERWORLD, ModTags.EntityTypes.HUNTER_POOL_OVERWORLD),
    NETHER(() -> ModItems.NETHER_GATE_MODULE, Level.NETHER, ModTags.EntityTypes.HUNTER_POOL_NETHER),
    END(() -> ModItems.END_GATE_MODULE, Level.END, ModTags.EntityTypes.HUNTER_POOL_END);

    private final Supplier<DeferredItem<Item>> item;
    private final ResourceKey<Level> home;
    private final TagKey<EntityType<?>> pool;

    HunterGate(Supplier<DeferredItem<Item>> item, ResourceKey<Level> home, TagKey<EntityType<?>> pool) {
        this.item = item;
        this.home = home;
        this.pool = pool;
    }

    public boolean isPoolMember(EntityType<?> type) {
        return type.is(pool);
    }

    /** The Gate a Gate Module stack is, or null for any other item. */
    @Nullable
    public static HunterGate fromStack(ItemStack stack) {
        if (stack.isEmpty()) return null;
        for (HunterGate gate : values()) {
            if (stack.is(gate.item.get())) return gate;
        }
        return null;
    }

    /** The Gate whose home is this dimension, or null in a dimension none of them is home to (a modded one). */
    @Nullable
    public static HunterGate homeOf(ResourceKey<Level> dimension) {
        for (HunterGate gate : values()) {
            if (gate.home.equals(dimension)) return gate;
        }
        return null;
    }

    /** Whether a mob of this type may spawn naturally in a box with these Gates installed (no Gate: anything may). */
    public static boolean allowsNaturalSpawn(Collection<HunterGate> installed, EntityType<?> type) {
        if (installed.isEmpty() || type.is(ModTags.EntityTypes.HUNTER_GATE_ALWAYS_ALLOWED)) return true;
        for (HunterGate gate : installed) {
            if (gate.isPoolMember(type)) return true;
        }
        return false;
    }

    /** Whether a bait for this mob may be used: it is native to the dimension the Hunter stands in, or an installed Gate unlocks it. */
    public static boolean allowsBait(Collection<HunterGate> installed, ResourceKey<Level> dimension, EntityType<?> type) {
        HunterGate home = homeOf(dimension);
        if (home != null && home.isPoolMember(type)) return true;
        if (type.is(ModTags.EntityTypes.HUNTER_GATE_ALWAYS_ALLOWED)) return true;
        for (HunterGate gate : installed) {
            if (gate.isPoolMember(type)) return true;
        }
        return false;
    }
}
