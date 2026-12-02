package net.scruffy.dermicraft.block.entity.custom.base;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.Containers;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.scruffy.dermicraft.component.EvolutionStateData;
import net.scruffy.dermicraft.component.ModDataComponentTypes;
import net.scruffy.dermicraft.main.Dermicraft;
import net.scruffy.dermicraft.tank.ModFluidTank;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import java.util.List;
import net.scruffy.dermicraft.tank.VulnerableTank;
import org.jetbrains.annotations.Nullable;

public abstract class MachineBaseBlockEntity extends BlockEntity implements net.scruffy.dermicraft.module.IModuleHost {

    // A machine whose modules act on a region of the world (an IAreaModuleHost) is listed with AreaModuleHosts while it is loaded.
    @Override
    public void onLoad() {
        super.onLoad();
        if (this instanceof net.scruffy.dermicraft.module.IAreaModuleHost host && level != null && !level.isClientSide) {
            net.scruffy.dermicraft.module.AreaModuleHosts.register(host, level.dimension());
        }
    }

    @Override
    public void setRemoved() {
        if (this instanceof net.scruffy.dermicraft.module.IAreaModuleHost host && level != null && !level.isClientSide) {
            net.scruffy.dermicraft.module.AreaModuleHosts.unregister(host, level.dimension());
        }
        super.setRemoved();
    }

    @Override
    public void onChunkUnloaded() {
        if (this instanceof net.scruffy.dermicraft.module.IAreaModuleHost host && level != null && !level.isClientSide) {
            net.scruffy.dermicraft.module.AreaModuleHosts.unregister(host, level.dimension());
        }
        super.onChunkUnloaded();
    }

    protected static final int CRAFT_TICKS = 10;

    protected int progress = 0;
    protected int maxProgress = 0;

    // Health mechanic is opt-in: maxHealth stays 0 (disabled) unless a subclass sets it.
    protected int health = 0;
    protected int maxHealth = 0;
    /** Latched when health reaches 0 and cleared only when it is full again, so a machine that has broken down stays
     * down while it heals instead of resuming at 1 HP. Saved with the health (see AbstractFueledMachineBlockEntity). */
    protected boolean brokenDown = false;

    // Auto-drain toggle -- mirrors CrawBlockEntity's own item auto-push toggle, but for the fluid
    // side and hoisted here since every machine with an output tank that pushes to its neighbour
    // (Masticator/Effluentcer/their Charred variants, Skin Tank/Charred Tank, Drooling
    // Cauldron/Crucible) already extends this class. Harmless no-op on machines with no auto-push
    // tank -- nothing ever reads it there.
    protected boolean autoDrainEnabled = true;

    private static final String EVOLUTION_STATE_KEY = "evolution_state";

    /** Tier, Overgrowth level and hazard tolerances. Saved in this block entity's own data and carried
     * on the machine's item as the EVOLUTION_STATE component (see {@link #collectImplicitComponents}).
     * Nothing reads the tier from here yet -- stats still come from the block's {@code MachineTier}. */
    private EvolutionStateData evolutionState = EvolutionStateData.DEFAULT;

    /** Set whenever the evolution state may have changed (a change, a load, a placed item's state) so the machine's next
     * tick writes it into the block's properties. Starts set, so a freshly loaded machine syncs once. Not saved. */
    private boolean evolutionBlockStateDirty = true;

    public MachineBaseBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState blockState) {
        super(type, pos, blockState);
    }

    public boolean isAutoDrainEnabled() {
        return autoDrainEnabled;
    }

    public void toggleAutoDrain() {
        autoDrainEnabled = !autoDrainEnabled;
        setChanged();
        updateBlock();
    }

    public EvolutionStateData getEvolutionState() {
        return evolutionState;
    }

    /** Replaces the evolution state, saving and syncing it to clients. Server-side use; a no-op when
     * the state is unchanged. */
    public void setEvolutionState(EvolutionStateData state) {
        if (state.equals(evolutionState)) return;
        evolutionState = state;
        evolutionBlockStateDirty = true;
        onEvolutionStateChanged();
        setChanged();
        updateBlock();
    }

    /**
     * Mirrors the evolution state into the block's {@link net.scruffy.dermicraft.block.custom.EvolutionBlockProperties}
     * (tier and Overgrowth stage) so models can read it. A machine calls this from the top of its
     * server tick; it does nothing unless the state changed or the machine just loaded, and a block without these
     * properties is left alone. Done on a tick, not inside the load or the change itself, since changing the block
     * state while a chunk is loading or mid-evolution is not safe.
     */
    protected final void syncEvolutionBlockState() {
        if (!evolutionBlockStateDirty || level == null || level.isClientSide) return;
        evolutionBlockStateDirty = false;

        BlockState current = getBlockState();
        BlockState wanted = net.scruffy.dermicraft.block.custom.EvolutionBlockProperties.apply(current, evolutionState);
        if (wanted != current) level.setBlock(worldPosition, wanted, net.minecraft.world.level.block.Block.UPDATE_CLIENTS);
    }

    protected void onEvolutionStateChanged(){
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putBoolean("auto_drain_enabled", autoDrainEnabled);
        // Written only when it differs from the default, so plain machines save no extra data.
        if (!evolutionState.equals(EvolutionStateData.DEFAULT)) {
            EvolutionStateData.CODEC.encodeStart(NbtOps.INSTANCE, evolutionState)
                    .ifSuccess(encoded -> tag.put(EVOLUTION_STATE_KEY, encoded));
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        // Defaults ON for worlds saved before this existed, same as Craw's auto-push flag.
        autoDrainEnabled = !tag.contains("auto_drain_enabled") || tag.getBoolean("auto_drain_enabled");
        // A missing or unreadable entry means a plain L1 machine.
        evolutionState = tag.contains(EVOLUTION_STATE_KEY)
                ? EvolutionStateData.CODEC.parse(NbtOps.INSTANCE, tag.get(EVOLUTION_STATE_KEY))
                        .result().orElse(EvolutionStateData.DEFAULT)
                : EvolutionStateData.DEFAULT;
        evolutionBlockStateDirty = true;
        onEvolutionStateChanged();
    }

    /** Puts the evolution state on the machine's item (Forceps pickup and creative pick block reach
     * this through the block's {@code getCloneItemStack}). Skipped for a plain L1 machine so that item
     * keeps stacking with ones from recipes and the creative tab. */
    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        if (!evolutionState.equals(EvolutionStateData.DEFAULT)) {
            components.set(ModDataComponentTypes.EVOLUTION_STATE.get(), evolutionState);
        }
    }

    /** Restores the evolution state from a placed item; an item without the component is a plain L1
     * machine. Runs after the item's saved block entity data is loaded, so the component wins. */
    @Override
    protected void applyImplicitComponents(DataComponentInput componentInput) {
        super.applyImplicitComponents(componentInput);
        evolutionState = componentInput.getOrDefault(ModDataComponentTypes.EVOLUTION_STATE.get(), EvolutionStateData.DEFAULT);
        evolutionBlockStateDirty = true;
        onEvolutionStateChanged();
    }

    /** The component carries the state, so drop the duplicate copy from the item's saved block entity
     * data (the vanilla pattern for implicit components). */
    @Override
    public void removeComponentsFromTag(CompoundTag tag) {
        super.removeComponentsFromTag(tag);
        tag.remove(EVOLUTION_STATE_KEY);
    }

    /** How many Module slots this machine instance has -- 1 by default. A Charred/evolved variant
     * overrides this to grant more (the "Charred machines get extra Module slots" upgrade) --
     * public so a menu can read it too, since the slot count varies per instance, not per class. */
    public int getModuleSlotCount() {
        return 1;
    }

    /** Called whenever any Module slot's contents change at all -- no-op by default, mirrors
     * {@link #onTankContentsChanged()}'s "generic hook, opt-in override" shape. {@code slot} is
     * relative to the Module handler itself (0-based), not the machine's other slots. */
    protected void onModuleSlotChanged(int slot) {
    }

    /** Dedicated Module-only inventory, deliberately separate from a machine's own general
     * INVENTORY (input/output/fuel-passthrough slots) -- one handler, sized per
     * {@link #getModuleSlotCount()}, shared by every Module-slot-bearing machine (Skin Tank today;
     * the fueled machines still keep their Module slot inside their own combined INVENTORY as of
     * this writing, not yet migrated). Validated to {@code ModTags.Items.MODULES} same as every
     * other Module slot in the mod. */
    protected ItemStackHandler createModuleInventory(int size) {
        return createModuleInventory(size, this::acceptsModule);
    }

    /** Same as {@link #createModuleInventory(int)}, but with the caller's own rule for which items a slot accepts
     * (the Skin Tank keeps Evolution Modules out of its general slots, they have their own). */
    protected ItemStackHandler createModuleInventory(int size, java.util.function.Predicate<net.minecraft.world.item.ItemStack> validator) {
        return new ItemStackHandler(size) {
            @Override
            public boolean isItemValid(int slot, net.minecraft.world.item.ItemStack stack) {
                return validator.test(stack);
            }

            // Modules are not stackable resources: one per slot, as the gadget loadouts already have it.
            @Override
            public int getSlotLimit(int slot) {
                return 1;
            }

            // Locks a Capacity Module in place while removing it would leave a tank over its
            // would-be-smaller capacity -- see #canRemoveModule. Blocked for simulate too, so a
            // shift-click preview correctly refuses rather than silently no-oping.
            @Override
            public net.minecraft.world.item.ItemStack extractItem(int slot, int amount, boolean simulate) {
                if (!canRemoveModule(slot)) return net.minecraft.world.item.ItemStack.EMPTY;
                return super.extractItem(slot, amount, simulate);
            }

            @Override
            protected void onContentsChanged(int slot) {
                if (level != null && !level.isClientSide) {
                    onModuleSlotChanged(slot);
                    applyCapacityBonus();
                    setChanged();
                    updateBlock();
                }
            }
        };
    }

    /** Whether the Module currently in {@code slot} may be removed right now -- true by default
     * (every non-capacity Module, and any slot on a consumer with no fluid tanks at all). A
     * consumer with fluid tanks overrides this to refuse removing a Capacity Module while any tank
     * is still holding more than the capacity that would result once this specific Module's own
     * bonus is subtracted -- see {@link #capacityModuleBonus}/{@link #getCapacityBonus}. */
    protected boolean canRemoveModule(int slot) {
        List<? extends FluidTank> tanks = getCapacityTanks();
        if (tanks.isEmpty()) return true;
        int thisBonus = capacityModuleBonus(getModules().get(slot));
        if (thisBonus == 0) return true;
        int newCapacity = getBaseModuleCapacity() + (getCapacityBonus() - thisBonus);
        for (FluidTank tank : tanks) {
            if (tank.getFluid().getAmount() > newCapacity) return false;
        }
        return true;
    }

    /** The tanks a Capacity Module widens: none by default. A machine with tanks lists them here, and the shared code applies the
     * bonus to each and locks a Capacity Module in place while a tank holds more than it would hold without it. */
    protected List<? extends FluidTank> getCapacityTanks() {
        return List.of();
    }

    /** The capacity each of {@link #getCapacityTanks()} has with no Capacity Module. */
    protected int getBaseModuleCapacity() {
        return 0;
    }

    /** Re-applies {@link #getCapacityBonus} to every tank a Capacity-Module-bearing consumer has --
     * no-op by default. Called whenever a Module slot's contents change and once after NBT load
     * (a saved consumer's tanks are freshly constructed at base capacity before load, so an
     * already-installed Capacity Module needs re-applying). */
    protected void applyCapacityBonus() {
        List<? extends FluidTank> tanks = getCapacityTanks();
        if (tanks.isEmpty()) return;
        int capacity = getBaseModuleCapacity() + getCapacityBonus();
        for (FluidTank tank : tanks) {
            tank.setCapacity(capacity);
        }
    }

    /** Total mB every currently-installed Capacity Module grants, summed linearly (no diminishing
     * returns -- see the design discussion for why Capacity doesn't need Work Speed's curve) -- 0
     * by default. A consumer with fluid tanks and a Module slot overrides this to sum over its own
     * {@code MODULE_INVENTORY}. */
    protected int getCapacityBonus() {
        return getInstalledCapacityBonus();
    }

    /** The module stacks in this machine's general Module slots (empty for a machine with none). */
    @Override
    public java.util.List<net.minecraft.world.item.ItemStack> getModules() {
        java.util.List<net.minecraft.world.item.ItemStack> stacks = new java.util.ArrayList<>();
        if (this instanceof net.scruffy.dermicraft.interfaces.IModuleTabMachine tabMachine) {
            net.neoforged.neoforge.items.ItemStackHandler handler = tabMachine.getModuleInventory();
            for (int slot = 0; slot < handler.getSlots(); slot++) {
                stacks.add(handler.getStackInSlot(slot));
            }
        }
        return stacks;
    }

    private static final java.util.Set<net.scruffy.dermicraft.module.ModuleKind> MACHINE_MODULE_KINDS = java.util.EnumSet.of(
            net.scruffy.dermicraft.module.ModuleKind.WORK_SPEED, net.scruffy.dermicraft.module.ModuleKind.CAPACITY,
            net.scruffy.dermicraft.module.ModuleKind.SAFETY);

    /** The kinds a processing machine does something with by default: speed, capacity and hazard tolerance. */
    @Override
    public java.util.Set<net.scruffy.dermicraft.module.ModuleKind> getSupportedModuleKinds() {
        return MACHINE_MODULE_KINDS;
    }

    /** Reads {@code ModDataMaps.CAPACITY_MODULE_PROPERTIES} off a single Module stack -- 0 if
     * empty or not a Capacity Module. Shared by every {@link #getCapacityBonus}/
     * {@link #canRemoveModule} override so the data-map lookup lives in exactly one place. */
    protected static int capacityModuleBonus(net.minecraft.world.item.ItemStack module) {
        return net.scruffy.dermicraft.module.ModuleMath.capacityOf(module);
    }

    /** One-time migration helper for a machine moving its Module slot out of a combined INVENTORY
     * (where it used to be the trailing slot) into {@link #createModuleInventory}'s own dedicated
     * handler -- otherwise a world saved before the split silently loses whatever was in that slot
     * the moment the old combined handler shrinks (see {@link #loadItemHandler}'s own shrink
     * behavior, which only preserves slots that still fit in the new, smaller size). Deserializes
     * the OLD tag into a throwaway scratch handler (sized off its own saved Size, never the live
     * INVENTORY) purely to read back whatever sat at {@code legacySlot}, so this never disturbs
     * whichever handler is actually being loaded elsewhere in the same {@code loadAdditional} call. */
    protected static net.minecraft.world.item.ItemStack extractLegacyModuleStack(
            HolderLookup.Provider registries, CompoundTag oldInventoryTag, int legacySlot) {
        if (oldInventoryTag == null || oldInventoryTag.isEmpty()) return net.minecraft.world.item.ItemStack.EMPTY;

        ItemStackHandler scratch = new ItemStackHandler();
        scratch.deserializeNBT(registries, oldInventoryTag);
        if (legacySlot < 0 || legacySlot >= scratch.getSlots()) return net.minecraft.world.item.ItemStack.EMPTY;
        return scratch.getStackInSlot(legacySlot);
    }

    public boolean hasTank() {
        return false;
    }

    /**
     * Deserializes a saved handler, then re-asserts {@code expectedSize}.
     *
     * <p>Use this instead of calling {@code handler.deserializeNBT} directly whenever a machine's
     * slot count has EVER changed, or might. NeoForge's {@code ItemStackHandler#deserializeNBT}
     * calls {@code setSize(tag.getInt("Size"))} whenever the saved NBT carries a Size, trusting the
     * saved value over the size the handler was just constructed with -- so a block saved before a
     * new slot was added silently shrinks its freshly-built handler back to the old count on load.
     * The menu then throws adding a slot past the end ("Slot N not in valid range - [0,N)"), which
     * surfaces as a crash on WORLD LOAD rather than on opening the screen, and only in worlds that
     * predate the change (never in a fresh test world -- which is exactly why it is easy to miss).
     *
     * <p><b>{@code setSize} does NOT preserve existing contents</b> -- it unconditionally replaces
     * the backing list with a fresh all-empty one (verified against the real NeoForge 21.1.228
     * bytecode, not assumed). Calling it straight after {@code deserializeNBT} would silently
     * DELETE whatever had just been loaded into the surviving slots, turning a crash into a quieter
     * and worse item-loss bug. This copies the loaded stacks out first and writes them back after
     * resizing, up to however many still fit -- the same technique
     * {@code WorkbenchBlockEntity}'s own hand-rolled STORAGE fix already used (this generalizes
     * that one, not the other way around).
     */
    protected static void loadItemHandler(ItemStackHandler handler, int expectedSize,
                                          HolderLookup.Provider registries, CompoundTag tag) {
        handler.deserializeNBT(registries, tag);
        if (handler.getSlots() == expectedSize) return;

        int loadedSlots = handler.getSlots();
        net.minecraft.world.item.ItemStack[] loaded = new net.minecraft.world.item.ItemStack[loadedSlots];
        for (int i = 0; i < loadedSlots; i++) {
            loaded[i] = handler.getStackInSlot(i);
        }

        handler.setSize(expectedSize);

        for (int i = 0; i < Math.min(loadedSlots, expectedSize); i++) {
            handler.setStackInSlot(i, loaded[i]);
        }
    }

    /**
     * Resizes a live Module handler to {@code newSize}, keeping every stack that still fits (the Module
     * count follows the evolution state, so it can change after the handler was built). Growing is always
     * safe. When shrinking (only a lowered config or tier), stacks in the removed slots are dropped in the
     * world if the level is available; while a chunk is loading there is no level yet, so the handler is
     * left at its larger size rather than losing the items.
     */
    protected void resizeModuleInventory(ItemStackHandler handler, int newSize) {
        int oldSize = handler.getSlots();
        if (newSize == oldSize) return;
        boolean canDrop = level != null && !level.isClientSide;
        if (newSize < oldSize && !canDrop) {
            boolean removedSlotsEmpty = true;
            for (int i = newSize; i < oldSize; i++) {
                if (!handler.getStackInSlot(i).isEmpty()) removedSlotsEmpty = false;
            }
            if (!removedSlotsEmpty) return;
        }

        net.minecraft.world.item.ItemStack[] old = new net.minecraft.world.item.ItemStack[oldSize];
        for (int i = 0; i < oldSize; i++) {
            old[i] = handler.getStackInSlot(i);
        }

        handler.setSize(newSize);

        for (int i = 0; i < oldSize; i++) {
            if (old[i].isEmpty()) continue;
            if (i < newSize) {
                handler.setStackInSlot(i, old[i]);
            } else {
                Containers.dropItemStack(level, worldPosition.getX() + 0.5, worldPosition.getY() + 0.5,
                        worldPosition.getZ() + 0.5, old[i]);
            }
        }
    }

    protected ItemStackHandler createItemHandler(int size, int limitedSlot) {
        return new ItemStackHandler(size) {
            @Override
            protected void onContentsChanged(int slot) {
                setChanged();
                updateBlock();
            }

            @Override
            public int getSlotLimit(int slot) {
                return slot == limitedSlot ? 1 : super.getSlotLimit(slot);
            }
        };
    }

    protected VulnerableTank createVulnerableTank(int capacity, int slot) {
        return new VulnerableTank(capacity, slot) {
            @Override
            protected void onContentsChanged()
            {
                if (!level.isClientSide) {
                    setChanged();
                    updateBlock();
                }
            }
        };
    }

    /** Same as {@link #createVulnerableTank(int, int)}, but the hazard profile is read fresh from
     * {@code profileSupplier} on every fill/drain instead of fixed at Tier 1 forever -- see
     * {@link VulnerableTank}'s own supplier constructor. For a machine whose Module slot can grant
     * extra hazard tolerance (Decision Point #2, dermicraft-progression-notes.md). */
    protected VulnerableTank createVulnerableTank(int capacity, int slot, java.util.function.Supplier<net.scruffy.dermicraft.hazard.HazardProfile> profileSupplier) {
        return new VulnerableTank(capacity, slot, profileSupplier) {
            @Override
            protected void onContentsChanged()
            {
                if (!level.isClientSide) {
                    setChanged();
                    updateBlock();
                }
            }
        };
    }

    /** For the Drooling machine family -- see {@link net.scruffy.dermicraft.tank.DroolingTank}'s
     * own javadoc for why this reads the target fluid fresh on every fill rather than fixing it at
     * construction. */
    protected net.scruffy.dermicraft.tank.DroolingTank createDroolingTank(int capacity, int slot, java.util.function.Supplier<net.minecraft.world.level.material.Fluid> currentTarget) {
        return new net.scruffy.dermicraft.tank.DroolingTank(capacity, slot, currentTarget) {
            @Override
            protected void onContentsChanged()
            {
                if (!level.isClientSide) {
                    // Restores the original Cauldron-only WaterTank's own onContentsChanged, lost
                    // when this factory was generalized out of it -- passive generation filling the
                    // tank should keep auto-pushing downward, same as before. Hazard-safe for free:
                    // pushFluidToBelowNeighbour's own FluidUtil.tryFluidTransfer simulates the fill
                    // against the destination first, so a hazard-gated tank below (e.g. a
                    // VulnerableTank) still correctly refuses lava on its own -- no extra gating
                    // needed here, the destination already decides.
                    if (autoDrainEnabled) {
                        this.pushFluidToBelowNeighbour(level, worldPosition);
                    }
                    setChanged();
                    updateBlock();
                    onTankContentsChanged();
                }
            }
        };
    }

    /** Called whenever a machine's own tank contents change -- no-op by default, generic across
     * every machine (not just the Drooling family), for a subclass that wants to react without
     * needing its own tank-factory override. Currently only wired into {@link #createDroolingTank},
     * for the Drooling family's dynamic light level -- see
     * {@code DroolingMachineBlockEntity#updateLightLevel}. */
    protected void onTankContentsChanged() {
    }

    protected ModFluidTank createFluidTank(int capacity, int slot) {
        return new ModFluidTank(capacity, slot) {
            @Override
            protected void onContentsChanged() {
                if (!level.isClientSide) {
                    setChanged();
                    updateBlock();
                }
            }
        };
    }

    public void drops(IItemHandler itemHandler) {
        if (level != null) {
            SimpleContainer inventory = new SimpleContainer(itemHandler.getSlots());

            for (int i = 0; i < itemHandler.getSlots(); i++) {
                inventory.setItem(i, itemHandler.getStackInSlot(i));
            }
            Containers.dropContents(this.level, this.worldPosition, inventory);
        }
    }

    protected boolean isRecipeValid(RecipeHolder<?> recipe) {
        return recipe != null;
    }

    protected boolean isMaxProgressValid() {
        return maxProgress > 0;
    }

    public int getScaledProgress(int scale) {
        return getScaledProgress(scale, progress, maxProgress);
    }

    public int getScaledProgress(int scale, int progress, int maxProgress) {
        if (maxProgress <= 0 || progress <= 0) {
            return 0;
        }
        return (progress * scale) / maxProgress;
    }


    public Component getDisplayName(DeferredBlock<Block> block) {
        return Component.translatable("blockentity." + Dermicraft.MOD_ID + "." + block.getId());
    }

    protected void resetProgress() {
        progress = 0;
    }

    protected void resetMaxProgress() {
        maxProgress = 0;
    }

    public boolean isStillCrafting() {
        return progress < maxProgress;
    }

    protected void damageMachine(int amount) {
        health = Math.max(0, health - amount);
        if (maxHealth > 0 && health <= 0) brokenDown = true;
    }

    protected void healMachine(int amount) {
        health = Math.min(maxHealth, health + amount);
        if (health >= maxHealth) brokenDown = false;
    }

    /** Whether the machine is broken down: its health reached 0 and it has not yet healed back to full. A broken-down
     * machine does not work (see {@link #isStarved()}) and shows the BROKEN_DOWN status. */
    public boolean isBrokenDown() {
        return brokenDown;
    }

    /** Whether the machine cannot work for lack of health: broken down, which starts at 0 health and lasts until the
     * machine is full again. (Named for the old "starved" rule, where only 0 health stopped work.) */
    protected boolean isStarved() {
        return maxHealth > 0 && (health <= 0 || brokenDown);
    }

    public int getHealth() {
        return health;
    }

    public int getMaxHealth() {
        return maxHealth;
    }

    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider pRegistries) {
        return saveWithoutMetadata(pRegistries);
    }

    @Override
    public void onDataPacket(Connection net, ClientboundBlockEntityDataPacket pkt, HolderLookup.Provider pRegistries) {
        super.onDataPacket(net, pkt, pRegistries);
    }

    public void updateBlock() {
        if (level != null) {
            updateBlock(level);
        }

    }

    protected void updateBlock(Level level) {
        if (!level.isClientSide) {
            level.sendBlockUpdated(getBlockPos(), getBlockState(), getBlockState(), 3);
        }
    }
}
