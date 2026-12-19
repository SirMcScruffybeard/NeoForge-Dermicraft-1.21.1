package net.scruffy.dermicraft.property;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

/**
 * What a module costs its host in fuel when it acts, looked up through {@code ModDataMaps.MODULE_FUEL} (keyed on the module
 * item). A module with no entry costs nothing. The cost is in fuel steps, the same unit a machine's own work is measured in
 * (see {@code AbstractFarmBlockEntity#burnFuel}), so a host turns it into whatever "fuel" means to it.
 *
 * <p>{@code perEvent} is paid each time the module acts: an Enderdiction Module stopping a teleport, a Gate vetoing a spawn,
 * a Ward Module preventing a blast, an Amnesia Module wiping a mob's memory. When the host cannot pay, the module does
 * nothing that time. A per-second upkeep field can be added later as another optional field without touching existing data.
 */
public record ModuleFuelProperties(float perEvent) {

    public static final ModuleFuelProperties FREE = new ModuleFuelProperties(0f);

    public static final Codec<ModuleFuelProperties> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                    Codec.floatRange(0f, 1000f).fieldOf("per_event").forGetter(ModuleFuelProperties::perEvent))
            .apply(instance, ModuleFuelProperties::new));
}
