package net.scruffy.dermicraft.property;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.Optional;

/**
 * What Mr. Logger needs to harvest a kind of leaves (its "Harvest leaves" setting), keyed by block in
 * {@code ModDataMaps.LOGGER_LEAVES}. With no {@code item} the leaves are taken as if by shears at no cost. With one, it must
 * be in the input row; it is the tool the leaves' loot is rolled with, and it wears (or is used up) at the rate in the server
 * config. Without it the leaves are broken by hand.
 */
public record LoggerLeafProperties(Optional<Ingredient> item) {

    public static final Codec<LoggerLeafProperties> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    Ingredient.CODEC_NONEMPTY.optionalFieldOf("item").forGetter(LoggerLeafProperties::item)
            ).apply(instance, LoggerLeafProperties::new));

    public static LoggerLeafProperties free() {
        return new LoggerLeafProperties(Optional.empty());
    }
}
