package net.scruffy.dermicraft.property;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;

import java.util.List;
import java.util.Optional;

/**
 * What Mr. Shepherd can take from a mob without killing it, keyed by entity type in {@code ModDataMaps.SHEPHERD_HARVEST}.
 * Each {@link Harvest} has:
 * <ul>
 *   <li>{@code item} -- what must be in the feed row, optional. An item with durability takes 1 damage (Unbreaking
 *       applies); any other item is used up.</li>
 *   <li>{@code result} -- what the harvest makes (on a per-animal cooldown from the server config). Left out, the mob is
 *       sheared instead and gives whatever shearing it gives, again once it has regrown.</li>
 * </ul>
 */
public record ShepherdHarvestProperties(List<Harvest> harvests) {

    public record Harvest(Optional<Ingredient> item, Optional<ItemStack> result) {

        public static final Codec<Harvest> CODEC = RecordCodecBuilder.create(instance ->
                instance.group(
                        Ingredient.CODEC_NONEMPTY.optionalFieldOf("item").forGetter(Harvest::item),
                        ItemStack.STRICT_CODEC.optionalFieldOf("result").forGetter(Harvest::result)
                ).apply(instance, Harvest::new));

        /** The item is used on the mob to get the result (a bucket for milk). */
        public static Harvest of(ItemLike item, ItemLike result) {
            return new Harvest(Optional.of(Ingredient.of(item)), Optional.of(new ItemStack(result)));
        }

        /** Shearing with nothing needed. A server owner adds an "item" to make shears a requirement. */
        public static Harvest shearFree() {
            return new Harvest(Optional.empty(), Optional.empty());
        }
    }

    public static final Codec<ShepherdHarvestProperties> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    Harvest.CODEC.listOf().fieldOf("harvests").forGetter(ShepherdHarvestProperties::harvests)
            ).apply(instance, ShepherdHarvestProperties::new));

    public static ShepherdHarvestProperties of(Harvest... harvests) {
        return new ShepherdHarvestProperties(List.of(harvests));
    }
}
