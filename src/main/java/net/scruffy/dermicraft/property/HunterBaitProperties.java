package net.scruffy.dermicraft.property;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;

/**
 * What a bait item brings to Mr. Hunter's field. Every number lives here, none in the server config:
 * <ul>
 *   <li>{@code mob} -- what the bait spawns;</li>
 *   <li>{@code mobs} -- how many of it one spawn event makes (fewer if the Population cap leaves less room), default 1;</li>
 *   <li>{@code items} -- how many of the bait item one spawn event uses up, default 1;</li>
 *   <li>{@code fuel_steps} -- fuel steps one spawn event costs, however many mobs it makes, default 1.</li>
 * </ul>
 */
public record HunterBaitProperties(EntityType<?> mob, int mobs, int items, float fuelSteps) {

    public static final Codec<HunterBaitProperties> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    BuiltInRegistries.ENTITY_TYPE.byNameCodec().fieldOf("mob").forGetter(HunterBaitProperties::mob),
                    Codec.intRange(1, 64).optionalFieldOf("mobs", 1).forGetter(HunterBaitProperties::mobs),
                    Codec.intRange(1, 64).optionalFieldOf("items", 1).forGetter(HunterBaitProperties::items),
                    Codec.floatRange(0f, 1000f).optionalFieldOf("fuel_steps", 1f).forGetter(HunterBaitProperties::fuelSteps)
            ).apply(instance, HunterBaitProperties::new));

    /** One mob, one item and one fuel step per spawn event. */
    public static HunterBaitProperties of(EntityType<?> mob) {
        return new HunterBaitProperties(mob, 1, 1, 1f);
    }
}
