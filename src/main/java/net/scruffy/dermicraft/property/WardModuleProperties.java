package net.scruffy.dermicraft.property;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.scruffy.dermicraft.module.WardProtection;

import java.util.List;

/**
 * Which protections a Ward Module grants, looked up through {@code ModDataMaps.WARD_MODULE} (keyed on the module item). A list of
 * names rather than a flag per protection, so a new protection never changes the shape of this record or its data files. The
 * Environmental Ward is not special: it is the item whose list holds every protection. Installed modules combine as a union.
 */
public record WardModuleProperties(List<WardProtection> protections) {

    public static final Codec<WardModuleProperties> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                    WardProtection.CODEC.listOf().fieldOf("protections").forGetter(WardModuleProperties::protections))
            .apply(instance, WardModuleProperties::new));

    public static WardModuleProperties of(WardProtection... protections) {
        return new WardModuleProperties(List.of(protections));
    }
}
