package net.scruffy.dermicraft.block.entity.custom;

import net.scruffy.dermicraft.machine.MachineStatKey;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.common.IShearable;
import net.scruffy.dermicraft.datagen.datamaps.ModDataMaps;
import net.scruffy.dermicraft.machine.SimpleMachineStats;
import net.scruffy.dermicraft.property.ShepherdHarvestProperties;
import net.scruffy.dermicraft.property.ShepherdHarvestProperties.Harvest;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.IItemHandler;
import net.scruffy.dermicraft.block.ModBlocks;
import net.scruffy.dermicraft.block.entity.ModBlockEntities;
import net.scruffy.dermicraft.interfaces.Channel;
import net.scruffy.dermicraft.util.DrainOnlyFluidHandler;
import net.scruffy.dermicraft.util.SlotRangeItemHandler;
import net.scruffy.dermicraft.fluid.ModFluids;
import net.scruffy.dermicraft.screen.custom.mr_shepherd.MrShepherdMenu;
import net.scruffy.dermicraft.tank.DroolingTank;
import net.scruffy.dermicraft.tank.FuelTank;
import net.scruffy.dermicraft.tank.ModFluidTank;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.scruffy.dermicraft.block.entity.custom.base.AbstractFarmBlockEntity;

/**
 * Livestock counterpart to Mr. Farmer -- see dermicraft-machine-notes.md -> Mr. Shepherd.
 * Unlike Farmer's block-position wave (crops don't move), Shepherd scans a live AABB each work
 * cycle since animals move freely -- no wave-stepping needed for a first pass. The shared farm
 * machinery (fuel, field size, buffer, preview timer, automation, channels, saving) is in
 * {@link AbstractFarmBlockEntity}; an unfueled Shepherd does nothing.
 */
public class MrShepherdBlockEntity extends AbstractFarmBlockEntity {


    private static final int PICKUP_MARGIN = 1;  // pickup-only overreach on each horizontal side
    // A fuel step pays for this many kinds of work in one cycle (pick-up, XP, harvesting, growing, breeding, culling are the six
    // kinds), so a typical cycle of about three costs one step, as it did when a cycle with any work cost a whole step.
    private static final int WORK_KINDS_PER_STEP = 3;

    // --- Population cap ---
    // The cap is the BREEDING STOCK (adults maintained), not the total population -- a total-population
    // cap goes static by construction: you breed up to it, headroom hits zero, and nothing is ever
    // surplus to harvest. Babies live in a separate pipeline bounded by BABY_HEADROOM, and production
    // is the overflow as they mature past the cap and get culled.
    private static final int DEFAULT_POPULATION_CAP = 8;
    private static final int MIN_POPULATION_CAP = 2;   // always leave a breeding pair as seed stock
    private static final int MAX_POPULATION_CAP = 32;  // hard ceiling, mirrors the range formula's 9x9 cap
    private static final int BASE_POPULATION_CAP = 8;  // cap at Crude Slurry (heal 1.0); scales with heal
    private static final int BABY_HEADROOM = 4;        // babies allowed on top of the breeding stock

    // Extra seconds of maturation granted to each baby per work cycle, per unit of fuel heal. Kept
    // fractional (whole seconds + a probabilistic extra for the remainder) so weak fuel averages a
    // modest boost rather than rounding away to nothing -- same idiom as Mr. Farmer's crop growth.
    // First-pass anchor, open to tuning.
    private static final float GROWTH_SECONDS_PER_HEAL = 1.0f;

    private static final int BUFFER_SLOT_COUNT = 9;

    // XP-gathering tank -- locked to Knowledge Colloid, same fixed-target-fluid lock the Knowledge
    // Vat uses (DroolingTank with a constant supplier, since this tank's target never changes).
    // 1000mB (10 levels at the Vat's own 100mB/level rate) -- a compact catch-tray, not a Vat-sized
    // reservoir; this machine is meant to gather in passing, not act as long-term storage.
    private static final int XP_TANK_CAPACITY = ModFluidTank.BUCKET_VOLUME;
    private static final int XP_SLOT_INDEX = 1 + BUFFER_SLOT_COUNT;
    private static final int INVENTORY_SIZE = XP_SLOT_INDEX + 1;

    private final DroolingTank XP_TANK = createDroolingTank(XP_TANK_CAPACITY, XP_SLOT_INDEX, ModFluids.SOURCE_KNOWLEDGE_COLLOID::get);
    // The bottom face is an output: the XP tank as a drain-only view (see getTank).
    private final IFluidHandler XP_DRAIN = new DrainOnlyFluidHandler(XP_TANK);
    // slot 0 = fuel container, 1..BUFFER_SLOT_COUNT = pickup/wool buffer, last slot = XP tank's own fill/drain container.
    // The breeding food is the input row (INPUT_INVENTORY in the base), sized by the tier. The Gate sees the feed as fill-only
    // and the buffer as drain-only -- the fuel container slot is deliberately in neither, staying player-only.

    private int waveTimer = 0;
    private int populationCap = DEFAULT_POPULATION_CAP;

    // Options tab toggles. With breedAndCull off the machine neither feeds for breeding nor kills.
    private boolean harvestEnabled = true;
    private boolean breedAndCull = true;

    // Last real fuel's heal value, and which fluid it came from. FuelTank.getHeal() returns 0.0 on an
    // EMPTY tank, which would collapse the max cap to the minimum and destructively clamp the player's
    // selection every single time the tank ran dry. So an empty tank deliberately keeps the last fuel's
    // numbers; the value only changes when a genuinely DIFFERENT fluid is loaded. (FuelTank rejects a
    // non-matching biofuel while non-empty, so a fuel change can only ever happen from empty.)
    private float rememberedHeal = 1.0f;
    private Fluid rememberedFuel = Fluids.EMPTY;

    public MrShepherdBlockEntity(BlockPos pos, BlockState blockState) {
        super(ModBlockEntities.MR_SHEPHERD_BE.get(), pos, blockState,
                INVENTORY_SIZE, 1, BUFFER_SLOT_COUNT);
    }

    @Override
    public DeferredBlock<Block> getFarmBlock() {
        return ModBlocks.MR_SHEPHERD;
    }

    @Override
    protected String getMachineName() {
        return "mr_shepherd";
    }

    /** A pen starts two blocks tall: the machine's own layer and the one above it. */
    @Override
    protected int getDefaultFieldHeight() {
        return 2;
    }

    @Override
    protected MachineStatKey getStatKey() {
        return MachineStatKey.MR_SHEPHERD;
    }

    /** Picks up a fuel swap; an empty tank keeps the last fuel's numbers. */
    @Override
    protected void onFuelContentsChanged() {
        refreshFuelMemory();
    }

    public DroolingTank getXpTank() {
        return XP_TANK;
    }

    public int getPopulationCap() {
        return populationCap;
    }

    /** Fuel-driven ceiling on the breeding stock the player is allowed to select. */
    public int getMaxPopulationCap() {
        int scaled = Math.round(BASE_POPULATION_CAP * rememberedHeal);
        return Math.max(MIN_POPULATION_CAP, Math.min(MAX_POPULATION_CAP, scaled));
    }

    /** Steps the player's selection. updateBlock() so the GUI readout changes live, not on reopen. */
    public void changePopulationCap(int delta) {
        int updated = Math.max(MIN_POPULATION_CAP, Math.min(getMaxPopulationCap(), populationCap + delta));
        if (updated == populationCap) return;
        populationCap = updated;
        setChanged();
        updateBlock();
    }

    public boolean isHarvestEnabled() {
        return harvestEnabled;
    }

    public void toggleHarvest() {
        harvestEnabled = !harvestEnabled;
        setChanged();
        updateBlock();
    }

    public boolean isBreedAndCull() {
        return breedAndCull;
    }

    public void toggleBreedAndCull() {
        breedAndCull = !breedAndCull;
        setChanged();
        updateBlock();
    }

    /**
     * Recomputes the remembered fuel stats when a different fuel is loaded, and clamps the player's
     * selection down if the new fuel's ceiling is lower. The clamp is deliberately destructive --
     * going back to better fuel does NOT restore the old selection.
     */
    private void refreshFuelMemory() {
        if (FUEL_TANK.isEmpty()) return; // empty keeps the last fuel's numbers, by design
        Fluid current = FUEL_TANK.getFluid().getFluid();
        if (current == rememberedFuel) return; // same fuel topped up -- nothing to recompute

        rememberedFuel = current;
        rememberedHeal = FUEL_TANK.getHeal();

        int max = getMaxPopulationCap();
        if (populationCap > max) populationCap = max;
        setChanged();
    }

    // ---- Work ---------------------------------------------------------------------------------

    @Override
    protected void tickFarmWork(Level level) {
        if (waveTimer > 0) {
            waveTimer--;
            return;
        }
        waveTimer = currentWaveStepTicks();

        if (!(level instanceof ServerLevel serverLevel)) return;

        // Harvesting runs before culling so a sheep is normally shorn before it can be culled.
        AABB area = workArea();
        int kindsOfWork = 0; // fuel follows the work: each kind of work that did something this cycle is paid for
        if (collectItems(serverLevel, pickupArea())) kindsOfWork++; // wider than the rest -- see pickupArea()
        if (collectXp(serverLevel, pickupArea())) kindsOfWork++; // same area, same cadence as item pickup
        if (harvestEnabled && harvestAnimals(serverLevel, area)) kindsOfWork++;
        if (growBabies(serverLevel, area)) kindsOfWork++;
        if (breedAndCull && breedAnimals(serverLevel, area)) kindsOfWork++;
        if (breedAndCull && cullOverpopulation(serverLevel, area)) kindsOfWork++;

        if (kindsOfWork > 0) {
            burnFuel(kindsOfWork / (float) WORK_KINDS_PER_STEP);
            tickGradualProgress(currentWaveStepTicks()); // a cycle that did work is real production toward an evolution
            setChanged();
        }
    }

    // ---- Growth acceleration (fuel heal rate) --------------------------------------------------
    // Only babies maturing is accelerated -- NOT the adult post-breeding cooldown. Speeding up both
    // was judged overpowered; maturation is the longer timer and the one that actually gates
    // throughput, so the untouched parent cooldown stays a natural brake on herd turnover.

    private boolean growBabies(ServerLevel level, AABB area) {
        float heal = FUEL_TANK.getHeal();
        if (heal <= 0) return false;

        // Fractional average -> whole seconds plus a probabilistic extra for the remainder, so weak
        // fuel means "usually some, sometimes more" rather than always rounding down.
        float expected = heal * GROWTH_SECONDS_PER_HEAL;
        int seconds = (int) expected;
        if (level.getRandom().nextFloat() < expected - seconds) seconds++;
        if (seconds <= 0) return false;

        boolean any = false;
        for (Animal animal : level.getEntitiesOfClass(Animal.class, area, Animal::isAlive)) {
            if (!animal.isBaby()) continue;
            animal.ageUp(seconds); // vanilla takes seconds and converts to ticks internally
            any = true;
        }
        return any;
    }

    /**
     * The working volume, the player's field. Horizontal mounts cover from {@code distance - 1} blocks ahead (the machine's
     * OWN row at the default distance of 1) through {@code length} blocks further, {@code width} blocks across, centered on
     * the machine. Vertical mounts cover a width (X) x length (Z) box centered {@code distance} blocks out along the facing,
     * the layer the animals stand on. Both reach from that layer up to the field's height (the pen's height).
     */
    private AABB workArea() {
        return getVolumeBox(); // shared with Mr. Hunter, see AbstractFarmBlockEntity#getVolumeBox
    }

    /**
     * Item collection reaches one block further out than the working area on every horizontal side.
     * Drops physically drift and settle, so an item produced well inside the range can come to rest
     * against a fence post or pen wall just outside it -- and would then sit there permanently, since
     * nothing ever moves it back in. The margin applies to <em>pickup only</em>: breeding, shearing,
     * growth and culling all stay bounded by the real working area, so this widens what the machine
     * cleans up without widening what it manages.
     */
    private AABB pickupArea() {
        return workArea().inflate(PICKUP_MARGIN, 0, PICKUP_MARGIN);
    }

    // ---- Item pickup ----------------------------------------------------------------------------


    // ---- XP pickup ------------------------------------------------------------------------------
    // Same pickup area and work cycle as collectItems() -- called right alongside it in tick(), so
    // XP gathering happens exactly when/where item gathering does, not on its own separate timer.

    // 1:1 with XP_TANK's own real point-cost convention (KnowledgeVatBlockEntity) -- must match
    // exactly, or fluid collected here would be worth a different amount of real XP than the same
    // fluid deposited by hand through the Vat, letting orb collection silently inflate or deflate a
    // player's XP the moment it's converted back.
    private static final int MB_PER_XP_POINT = 1;

    private boolean collectXp(ServerLevel level, AABB area) {
        boolean any = false;
        for (ExperienceOrb orb : level.getEntitiesOfClass(ExperienceOrb.class, area, ExperienceOrb::isAlive)) {
            int value = orb.getValue();
            if (value <= 0) continue;

            // All-or-nothing per orb, same as a real player pickup -- a nearly-full tank shouldn't
            // split one orb's worth across two work cycles, so this simulates first and skips the
            // orb entirely (leaving it for a later cycle, or a player, to take) if it doesn't fully fit.
            FluidStack offer = new FluidStack(ModFluids.SOURCE_KNOWLEDGE_COLLOID.get(), value * MB_PER_XP_POINT);
            if (XP_TANK.fill(offer, IFluidHandler.FluidAction.SIMULATE) < offer.getAmount()) continue;

            XP_TANK.fill(offer, IFluidHandler.FluidAction.EXECUTE);
            orb.discard();
            any = true;
        }
        return any;
    }

    // ---- Non-lethal harvests ------------------------------------------------------------------------
    // What each mob gives, and what the feed row must hold for it, is the shepherd_harvest data map. A harvest with a result
    // (milk, stew) is on a per-animal, per-product cooldown; one without is shearing, which waits for the mob to regrow.

    private static final String HARVEST_TIME_KEY = "dermicraft_harvested_";

    private boolean harvestAnimals(ServerLevel level, AABB area) {
        boolean any = false;
        for (Animal animal : level.getEntitiesOfClass(Animal.class, area, Animal::isAlive)) {
            if (animal.isBaby()) continue;
            for (Harvest harvest : harvestsOf(animal)) {
                any |= harvest.result().isPresent()
                        ? collectProduct(level, animal, harvest, harvest.result().get())
                        : shear(level, animal, harvest);
            }
        }
        return any;
    }

    private static List<Harvest> harvestsOf(Animal animal) {
        ShepherdHarvestProperties properties = animal.getType().builtInRegistryHolder().getData(ModDataMaps.SHEPHERD_HARVEST);
        return properties == null ? List.of() : properties.harvests();
    }

    private boolean collectProduct(ServerLevel level, Animal animal, Harvest harvest, ItemStack result) {
        String key = HARVEST_TIME_KEY + BuiltInRegistries.ITEM.getKey(result.getItem());
        CompoundTag data = animal.getPersistentData();
        long now = level.getGameTime();
        if (data.contains(key) && now - data.getLong(key) < SimpleMachineStats.getShepherdHarvestCooldownTicks()) return false;

        int slot = findHarvestItem(harvest);
        if (harvest.item().isPresent() && slot < 0) return false;
        if (!canBuffer(result)) return false; // don't use up a container for a product with nowhere to go

        payHarvestItem(level, slot);
        insertIntoBuffer(result.copy());
        data.putLong(key, now);
        level.playSound(null, animal.getX(), animal.getY(), animal.getZ(),
                SoundEvents.COW_MILK, animal.getSoundSource(), 1.0F, 1.0F);
        return true;
    }

    /** Shears the mob through NeoForge's shared shearing interface; the drops land as world items for the pickup pass. */
    private boolean shear(ServerLevel level, Animal animal, Harvest harvest) {
        if (animal.isBaby() || !(animal instanceof IShearable target)) return false;
        int slot = findHarvestItem(harvest);
        if (harvest.item().isPresent() && slot < 0) return false;

        ItemStack tool = slot < 0 ? ItemStack.EMPTY : INPUT_INVENTORY.getStackInSlot(slot).copy();
        BlockPos pos = animal.blockPosition();
        if (!target.isShearable(null, tool, level, pos)) return false;

        for (ItemStack drop : target.onSheared(null, tool, level, pos)) {
            target.spawnShearedDrop(level, pos, drop);
        }
        payHarvestItem(level, slot);
        return true;
    }

    /** The feed-row slot holding what this harvest needs, or -1 (also when it needs nothing). */
    private int findHarvestItem(Harvest harvest) {
        if (harvest.item().isEmpty()) return -1;
        for (int slot = 0; slot < INPUT_INVENTORY.getSlots(); slot++) {
            ItemStack stack = INPUT_INVENTORY.getStackInSlot(slot);
            if (!stack.isEmpty() && harvest.item().get().test(stack)) return slot;
        }
        return -1;
    }

    /** An item with durability wears by 1 (Unbreaking applies); anything else is used up. -1 pays nothing. */
    private void payHarvestItem(ServerLevel level, int slot) {
        if (slot < 0) return;
        ItemStack stack = INPUT_INVENTORY.getStackInSlot(slot);
        if (stack.isDamageableItem()) {
            ItemStack worn = stack.copy();
            worn.hurtAndBreak(1, level, (LivingEntity) null, item -> {});
            INPUT_INVENTORY.setStackInSlot(slot, worn);
        } else {
            INPUT_INVENTORY.extractItem(slot, 1, false);
        }
    }

    private boolean canBuffer(ItemStack stack) {
        ItemStack remaining = stack.copy();
        for (int i = 0; i < getBufferSlotCount() && !remaining.isEmpty(); i++) {
            remaining = INVENTORY.insertItem(getBufferStartSlot() + i, remaining, true);
        }
        return remaining.isEmpty();
    }

    // ---- Breeding -------------------------------------------------------------------------------
    // Breeding intentionally runs even when adults are AT the cap -- the breed->cull cycle IS the
    // product (that's the meat farm), not a bug to suppress. What has to be controlled is the RATE:
    // an earlier version set every eligible adult in love each cycle (8 cows -> 4 babies per ~2s)
    // while culling only one per cycle, a 4:1 imbalance that made the cap unenforceable. Hence:
    // strict pairing, ONE pair per species per work cycle, and a total ceiling of cap + BABY_HEADROOM
    // so the baby pipeline stays bounded.

    private boolean breedAnimals(ServerLevel level, AABB area) {
        Map<EntityType<?>, List<Animal>> bySpecies = groupBySpecies(level, area);
        boolean any = false;
        for (List<Animal> group : bySpecies.values()) {
            int inLove = 0;
            List<Animal> eligible = new ArrayList<>();
            for (Animal a : group) {
                if (a.isInLove()) {
                    inLove++;
                } else if (!a.isBaby() && a.getAge() == 0 && a.canFallInLove()) {
                    eligible.add(a);
                }
            }
            if (eligible.size() < 2) continue; // nothing to pair with

            // Total ceiling = breeding stock + baby pipeline, projected forward by the babies already
            // on the way from pairs put in love on an earlier cycle (two in-love parents = one baby).
            int projected = group.size() + inLove / 2;
            if (projected >= populationCap + BABY_HEADROOM) continue;

            // Exactly one pair per cycle -- the rate limit that keeps breeding from outrunning the
            // culler and letting the population run away.
            Animal first = eligible.get(0);
            Animal second = eligible.get(1);

            int slotA = findMatchingFood(first);
            if (slotA < 0) continue; // out of matching food for this species
            ItemStack takenA = INPUT_INVENTORY.extractItem(slotA, 1, false);
            int slotB = findMatchingFood(second);
            if (slotB < 0) {
                INPUT_INVENTORY.insertItem(slotA, takenA, false); // don't waste food on a half-pair
                continue;
            }
            INPUT_INVENTORY.extractItem(slotB, 1, false);

            first.setInLove(null);
            second.setInLove(null);
            any = true;
        }
        return any;
    }

    private int findMatchingFood(Animal animal) {
        for (int slot = 0; slot < INPUT_INVENTORY.getSlots(); slot++) {
            ItemStack stack = INPUT_INVENTORY.getStackInSlot(slot);
            if (!stack.isEmpty() && animal.isFood(stack)) return slot;
        }
        return -1;
    }

    // ---- Culling --------------------------------------------------------------------------------
    // Harvests surplus ADULTS -- the cap counts breeding stock, so babies are the pipeline feeding
    // this, not candidates for it (vanilla babies drop nothing, so culling one is pure waste).
    // One per work cycle, matching breeding's one-pair-per-cycle rate so the two stay balanced.
    // Target: the most-overpopulated species, then its oldest member -- culling worn-out breeders
    // and keeping the freshly matured. Drops land as world items and are swept up by collectItems().

    private boolean cullOverpopulation(ServerLevel level, AABB area) {
        Map<EntityType<?>, List<Animal>> bySpecies = groupBySpecies(level, area);

        List<Animal> worstAdults = null;
        for (List<Animal> group : bySpecies.values()) {
            List<Animal> adults = new ArrayList<>();
            for (Animal a : group) {
                if (!a.isBaby()) adults.add(a);
            }
            if (adults.size() > populationCap
                    && (worstAdults == null || adults.size() > worstAdults.size())) {
                worstAdults = adults;
            }
        }
        if (worstAdults == null) return false;

        Animal oldest = null;
        for (Animal a : worstAdults) {
            if (oldest == null || a.tickCount > oldest.tickCount) oldest = a;
        }
        if (oldest == null) return false;

        // Shear before killing so no wool is lost. A required tool that is missing does not stall culling.
        if (harvestEnabled) {
            for (Harvest harvest : harvestsOf(oldest)) {
                if (harvest.result().isEmpty()) shear(level, oldest, harvest);
            }
        }

        oldest.hurt(level.damageSources().generic(), Float.MAX_VALUE);
        return true;
    }

    // ---- Range preview -----------------------------------------------------------------------------
    // The particle box is the shared one (AbstractFarmBlockEntity#tickPreview); only the volume is the Shepherd's: its real work area.

    @Override
    protected AABB getFieldBox(Level level) {
        return workArea();
    }

    private Map<EntityType<?>, List<Animal>> groupBySpecies(ServerLevel level, AABB area) {
        Map<EntityType<?>, List<Animal>> map = new HashMap<>();
        for (Animal a : level.getEntitiesOfClass(Animal.class, area, Animal::isAlive)) {
            map.computeIfAbsent(a.getType(), t -> new ArrayList<>()).add(a);
        }
        return map;
    }

    // ---- Slots, automation and Gate integration -----------------------------------------------

    // The XP tank's own container slot is a second fluid-container slot beside the fuel one.
    @Nullable
    @Override
    protected ModFluidTank getTankForSlot(int slot) {
        return slot == XP_TANK.SLOT ? XP_TANK : super.getTankForSlot(slot);
    }

    // The bottom face is an output only: Knowledge Colloid out of the XP tank and the output buffer out, nothing in
    // (not the fuel, not the feed). Every other face is as before: the fuel tank, and the food slots and buffer.
    @Override
    public IFluidHandler getTank(@Nullable Direction direction) {
        return direction == Direction.DOWN ? XP_DRAIN : super.getTank(direction);
    }

    @Override
    public IItemHandler getAutomationItemHandler(@Nullable Direction direction) {
        return direction == Direction.DOWN ? BUFFER_CHANNEL : super.getAutomationItemHandler(direction);
    }

    // The Gate describes each face from these, so they mirror the capabilities above.
    @Override
    public Component describeFace(Direction face) {
        return face == Direction.DOWN
                ? Component.translatable("tooltip.dermicraft.idep.face.mr_shepherd.bottom")
                : super.describeFace(face);
    }

    @Override
    public Component describeFluidFace(Direction face) {
        return face == Direction.DOWN
                ? Component.translatable("tooltip.dermicraft.gauge.xp")
                : super.describeFluidFace(face);
    }

    /** The output buffer as usual, plus the Knowledge Colloid into the block below. */
    @Override
    protected void drainOutputs(Level level) {
        super.drainOutputs(level);
        if (!XP_TANK.isEmpty()) XP_TANK.pushFluidToBelowNeighbour(level, worldPosition);
    }

    /** Any item may sit in the feed row (a stack that is not food for any animal just stays unused), as before. */
    @Override
    protected boolean isInputItemValid(ItemStack stack) {
        return true;
    }

    /**
     * Self-described channels for the Gate. All are exposed on all six faces, since both capabilities are registered
     * face-agnostically. Order is the Gate's priority order, so the convention is starvation-risk-first: fuel (machine
     * stops dead without it), then feed (breeding stalls without it), then the output buffer (only backs up). The fuel
     * *container* slot is never a channel -- it stays player-only, exactly as the automation handler already enforces.
     */
    @Override
    protected void addChannels(List<Channel> channels, boolean exposeFluid, boolean exposeItem) {
        if (exposeFluid) {
            channels.add(fuelChannel());
        }
        if (exposeItem) {
            channels.add(inputChannel("feed", "Animal Feed"));
            channels.add(new Channel.ItemChannel("output", Component.literal("Output Buffer"), Channel.IO.OUT, BUFFER_CHANNEL));
        }
        if (exposeFluid) {
            // Last in priority order -- a passive gather buffer, nothing stalls without it, unlike
            // fuel starving the whole machine.
            channels.add(new Channel.FluidChannel("xp", Component.literal("Knowledge Colloid"), Channel.IO.OUT, XP_TANK));
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("xp_tank", XP_TANK.writeToNBT(registries, new CompoundTag()));
        tag.putInt("populationCap", populationCap);
        tag.putBoolean("harvestEnabled", harvestEnabled);
        tag.putBoolean("breedAndCull", breedAndCull);
        // Persisted so an empty tank still remembers its last fuel's cap across a reload.
        tag.putFloat("rememberedHeal", rememberedHeal);
        tag.putString("rememberedFuel", BuiltInRegistries.FLUID.getKey(rememberedFuel).toString());
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("xp_tank")) XP_TANK.readFromNBT(registries, tag.getCompound("xp_tank"));
        if (tag.contains("populationCap")) populationCap = tag.getInt("populationCap");
        harvestEnabled = !tag.contains("harvestEnabled") || tag.getBoolean("harvestEnabled");
        breedAndCull = !tag.contains("breedAndCull") || tag.getBoolean("breedAndCull");
        if (tag.contains("rememberedHeal")) rememberedHeal = tag.getFloat("rememberedHeal");
        if (tag.contains("rememberedFuel")) {
            rememberedFuel = BuiltInRegistries.FLUID.get(ResourceLocation.parse(tag.getString("rememberedFuel")));
        }
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new MrShepherdMenu(containerId, playerInventory, this);
    }
}
