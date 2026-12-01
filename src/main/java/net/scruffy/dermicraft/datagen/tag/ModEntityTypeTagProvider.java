package net.scruffy.dermicraft.datagen.tag;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.EntityTypeTagsProvider;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.entity.EntityType;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.scruffy.dermicraft.main.Dermicraft;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.CompletableFuture;

public class ModEntityTypeTagProvider extends EntityTypeTagsProvider {
    public ModEntityTypeTagProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider, @Nullable ExistingFileHelper existingFileHelper) {
        super(output, lookupProvider, Dermicraft.MOD_ID, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        // Pulls in the whole vanilla SKELETONS tag (Skeleton/Stray/WitherSkeleton/Bogged) rather
        // than listing variants by hand, plus golems, which have no equivalent vanilla tag.
        tag(ModTags.EntityTypes.NOT_BLEEDABLE)
                .addTag(EntityTypeTags.SKELETONS)
                .add(EntityType.IRON_GOLEM)
                .add(EntityType.SNOW_GOLEM)

        ;

        tag(ModTags.EntityTypes.HUNTER_IGNORES)
                .addTag(net.neoforged.neoforge.common.Tags.EntityTypes.BOSSES)
                .add(EntityType.WARDEN);

        // The Gate pools of Mr. Hunter: the hostile mobs each world spawns on its own.
        tag(ModTags.EntityTypes.HUNTER_POOL_OVERWORLD)
                .add(EntityType.ZOMBIE, EntityType.ZOMBIE_VILLAGER, EntityType.HUSK, EntityType.DROWNED,
                        EntityType.SKELETON, EntityType.STRAY, EntityType.BOGGED,
                        EntityType.SPIDER, EntityType.CAVE_SPIDER, EntityType.CREEPER, EntityType.WITCH,
                        EntityType.SLIME, EntityType.PHANTOM, EntityType.SILVERFISH);
        tag(ModTags.EntityTypes.HUNTER_POOL_NETHER)
                .add(EntityType.GHAST, EntityType.ZOMBIFIED_PIGLIN, EntityType.MAGMA_CUBE, EntityType.PIGLIN,
                        EntityType.PIGLIN_BRUTE, EntityType.HOGLIN, EntityType.BLAZE, EntityType.WITHER_SKELETON);
        tag(ModTags.EntityTypes.HUNTER_POOL_END)
                .add(EntityType.SHULKER, EntityType.ENDERMITE);
        tag(ModTags.EntityTypes.HUNTER_GATE_ALWAYS_ALLOWED)
                .add(EntityType.ENDERMAN);
        tag(ModTags.EntityTypes.ENDERDICTION_AFFECTED)
                .add(EntityType.ENDERMAN, EntityType.SHULKER);
    }
}
