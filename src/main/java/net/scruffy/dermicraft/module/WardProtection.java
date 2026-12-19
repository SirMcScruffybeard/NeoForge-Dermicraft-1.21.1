package net.scruffy.dermicraft.module;

import com.mojang.serialization.Codec;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.ItemStack;
import net.scruffy.dermicraft.datagen.datamaps.ModDataMaps;
import net.scruffy.dermicraft.property.WardModuleProperties;

import java.util.List;

/**
 * The protections a Ward Module can grant. Java defines what exists (each one has its own event handler in
 * {@code WardEvents}); the {@code ward_module} data map says which items grant which ({@link WardModuleProperties}), so a
 * new item or a combination of protections is data only, and a new protection is one constant here plus its handler.
 */
public enum WardProtection implements StringRepresentable {
    /** Explosions of mobs (creepers, ghast fireballs) whose centre is inside the host's area, cancelled whole. */
    EXPLOSION("explosion"),
    /** Mobs breaking or changing blocks (the mob-griefing check). */
    MOB_GRIEF("mob_grief"),
    /** Farmland turning back to dirt when something lands on it. */
    FARMLAND_TRAMPLE("farmland_trample"),
    /** The Wither's blasts and block breaking, kept apart from EXPLOSION and MOB_GRIEF on purpose. */
    WITHER("wither"),
    /** Mob fireballs, lightning not caused by a player, and fire left burning in the area. */
    FIRE("fire");

    public static final Codec<WardProtection> CODEC = StringRepresentable.fromEnum(WardProtection::values);

    private final String name;

    WardProtection(String name) {
        this.name = name;
    }

    @Override
    public String getSerializedName() {
        return name;
    }

    /** The player-facing name, from the lang key {@code ward_protection.dermicraft.<name>}. */
    public net.minecraft.network.chat.Component getDisplayName() {
        return net.minecraft.network.chat.Component.translatable("ward_protection.dermicraft." + name);
    }

    /** The protections this module grants (empty when it is not a Ward Module). */
    public static List<WardProtection> getGranted(ItemStack module) {
        if (module.isEmpty()) return List.of();
        WardModuleProperties data = module.getItemHolder().getData(ModDataMaps.WARD_MODULE);
        return data == null ? List.of() : data.protections();
    }

    public static boolean grants(ItemStack module, WardProtection protection) {
        return getGranted(module).contains(protection);
    }
}
