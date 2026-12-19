package net.scruffy.dermicraft.module;

import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.scruffy.dermicraft.datagen.tag.ModTags;
import net.scruffy.dermicraft.machine.SimpleMachineStats;

/**
 * The kinds of module. Java decides what a host can do with a kind (each host declares the kinds it supports); data decides
 * which items are of a kind (the item tag) and how much each grants (a data map). A kind's stacking rule comes from the server
 * config, behind {@link #getStacking()} so nothing else cares where it is stored.
 *
 * <p>Evolution Modules are not a kind: they live in a machine's own Evolution slot, never in the general Module slots.
 */
public enum ModuleKind {
    WORK_SPEED(ModTags.Items.MODULE_WORK_SPEED),
    CAPACITY(ModTags.Items.MODULE_CAPACITY),
    /** The hazard Safety Modules (the Safety Module Frame is inert and not of this kind). */
    SAFETY(ModTags.Items.MODULE_HAZARD_SAFETY),
    KEEP_ON_DEATH(ModTags.Items.MODULE_KEEP_ON_DEATH),
    SMELTING(ModTags.Items.MODULE_SMELTING),
    AGGREGATE(ModTags.Items.MODULE_AGGREGATE),
    BEAM(ModTags.Items.MODULE_BEAM),
    FLUID_BYPASS(ModTags.Items.MODULE_FLUID_BYPASS),
    GATE(ModTags.Items.MODULE_GATE),
    ENDERDICTION(ModTags.Items.MODULE_ENDERDICTION),
    /** The Ward Modules: protections against mobs, fire and the world, each item granting some (see {@link WardProtection}). */
    WARD(ModTags.Items.MODULE_WARD),
    /** Mr. Hunter's Amnesia Module: a mob it hits forgets it (see {@link Amnesia}). */
    AMNESIA(ModTags.Items.MODULE_AMNESIA);

    private final TagKey<Item> tag;

    ModuleKind(TagKey<Item> tag) {
        this.tag = tag;
    }

    public TagKey<Item> getTag() {
        return tag;
    }

    public boolean isOfKind(ItemStack stack) {
        return !stack.isEmpty() && stack.is(tag);
    }

    /** How several modules of this kind combine. A kind with no numbers to stack just adds. */
    public StackingRule getStacking() {
        return switch (this) {
            case WORK_SPEED -> SimpleMachineStats.getWorkSpeedStacking();
            case CAPACITY -> SimpleMachineStats.getCapacityStacking();
            default -> StackingRule.ADD;
        };
    }
}
