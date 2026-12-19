package net.scruffy.dermicraft.block.entity.custom;

import com.mojang.authlib.GameProfile;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.scruffy.dermicraft.block.ModBlocks;
import net.scruffy.dermicraft.block.entity.ModBlockEntities;
import net.scruffy.dermicraft.block.entity.custom.base.AbstractFarmBlockEntity;
import net.scruffy.dermicraft.datagen.datamaps.ModDataMaps;
import net.scruffy.dermicraft.datagen.tag.ModTags;
import net.scruffy.dermicraft.module.ModuleKind;
import net.scruffy.dermicraft.event.HunterKillEvents;
import net.scruffy.dermicraft.util.HunterGate;
import net.minecraft.world.entity.monster.hoglin.Hoglin;
import net.minecraft.world.entity.monster.piglin.AbstractPiglin;
import net.scruffy.dermicraft.fluid.ModFluids;
import net.scruffy.dermicraft.interfaces.Channel;
import net.scruffy.dermicraft.machine.MachineStatKey;
import net.scruffy.dermicraft.machine.SimpleMachineStats;
import net.scruffy.dermicraft.screen.custom.mr_hunter.MrHunterMenu;
import net.scruffy.dermicraft.tank.DroolingTank;
import net.scruffy.dermicraft.tank.ModFluidTank;
import net.scruffy.dermicraft.property.HunterBaitProperties;
import net.scruffy.dermicraft.util.DrainOnlyFluidHandler;
import net.scruffy.dermicraft.util.HunterWeapons;
import org.jetbrains.annotations.Nullable;

import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Mr. Hunter: strikes the hostile mobs in its field. Each work cycle it picks the nearest hostile mobs in its box (as many as the
 * tier allows) and hurts each once, a hit that just happens (no swing, no projectile) and costs fuel. The hit is a player's
 * attack, made by a fake player, so a mob that dies of it dies the ordinary way: its own loot table, the player-only drops and
 * its XP. {@link HunterKillEvents} hands that loot to the output buffer and the XP to the XP tank (Knowledge Colloid, as Mr.
 * Shepherd's), so nothing lands on the ground unless the buffer is full.
 *
 * <p>It works a box, like Mr. Shepherd's pen (width, length, height; the box starts at the machine's own layer) and produces no
 * light. It stops when its fuel runs out. A weapon in its weapon slot adds its damage to every hit (see {@link HunterWeapons}),
 * and bait in its input row makes mobs spawn in the box, one a cycle, while fewer hostile mobs than the population cap stand
 * there. It never hits a player, a boss or anything in the
 * {@link ModTags.EntityTypes#HUNTER_IGNORES} tag, and "hostile" means the game's own {@link Enemy} (monsters, slimes, ghasts,
 * phantoms, hoglins and the like), so animals, villagers and golems are safe.
 */
public class MrHunterBlockEntity extends AbstractFarmBlockEntity implements net.scruffy.dermicraft.module.IAreaModuleHost {

    private static final int BUFFER_SLOT_COUNT = 9;

    // The XP tank is Mr. Shepherd's, the same lock to Knowledge Colloid and the same one bucket: a catch-tray, not a store.
    private static final int XP_TANK_CAPACITY = ModFluidTank.BUCKET_VOLUME;
    private static final int XP_SLOT_INDEX = 1 + BUFFER_SLOT_COUNT;
    /** The weapon slot: one weapon from the {@link ModTags.Items#HUNTER_WEAPONS} tag, held in the fake player's hand for every hit. */
    public static final int WEAPON_SLOT_INDEX = XP_SLOT_INDEX + 1;
    private static final int INVENTORY_SIZE = WEAPON_SLOT_INDEX + 1;
    // The population cap a new Hunter starts on, below its tier's largest so the player has room to turn it up.
    private static final int DEFAULT_POPULATION_CAP = 4;
    private static final int SPAWN_ATTEMPTS = 10;
    // 1:1 with the Knowledge Vat and Mr. Shepherd, so XP is worth the same fluid wherever it is gathered.
    private static final int MB_PER_XP_POINT = 1;

    /** The fake player whose attack every Hunter hit is, so a kill counts as a player kill. */
    private static final GameProfile HUNTER_PROFILE = new GameProfile(UUID.fromString("5d3c1f0e-7a41-4b8e-9c1b-6f0d2a8e4b17"), "[Mr. Hunter]");

    private final DroolingTank XP_TANK = createDroolingTank(XP_TANK_CAPACITY, XP_SLOT_INDEX, ModFluids.SOURCE_KNOWLEDGE_COLLOID::get);
    // The bottom face is an output: the XP tank as a drain-only view (see getTank).
    private final IFluidHandler XP_DRAIN = new DrainOnlyFluidHandler(XP_TANK);

    private int waveTimer = 0;
    private int populationCap = DEFAULT_POPULATION_CAP;

    public MrHunterBlockEntity(BlockPos pos, BlockState blockState) {
        super(ModBlockEntities.MR_HUNTER_BE.get(), pos, blockState, INVENTORY_SIZE, 1, BUFFER_SLOT_COUNT);
    }

    @Override
    public DeferredBlock<Block> getFarmBlock() {
        return ModBlocks.MR_HUNTER;
    }

    @Override
    protected String getMachineName() {
        return "mr_hunter";
    }

    @Override
    protected MachineStatKey getStatKey() {
        return MachineStatKey.MR_HUNTER;
    }

    /** A mob stands on the layer and is up to three blocks tall (an enderman), so the box starts that tall. */
    @Override
    protected int getDefaultFieldHeight() {
        return 3;
    }

    public DroolingTank getXpTank() {
        return XP_TANK;
    }

    // ---- Population cap -----------------------------------------------------------------------------

    public int getPopulationCap() {
        return populationCap;
    }

    /** The tier's ceiling on the cap the player may select (the config's table, plus Overgrowth). */
    public int getMaxPopulationCap() {
        return SimpleMachineStats.getHunterPopulationCap(getEvolutionState());
    }

    /** Steps the player's selection, 0 (no baiting) to the tier's ceiling; updateBlock() so the readout changes live. */
    public void changePopulationCap(int delta) {
        int updated = Math.max(0, Math.min(getMaxPopulationCap(), populationCap + delta));
        if (updated == populationCap) return;
        populationCap = updated;
        setChanged();
        updateBlock();
    }

    // ---- The input row is the bait ------------------------------------------------------------------

    /** Only an item with a {@code hunter_bait} entry goes in the bait row. */
    @Override
    protected boolean isInputItemValid(ItemStack stack) {
        return getBait(stack) != null;
    }

    @Nullable
    private static HunterBaitProperties getBait(ItemStack stack) {
        return stack.isEmpty() ? null : stack.getItemHolder().getData(ModDataMaps.HUNTER_BAIT);
    }

    // ---- Gates --------------------------------------------------------------------------------------------

    private static final Set<ModuleKind> HUNTER_MODULE_KINDS =
            EnumSet.of(ModuleKind.WORK_SPEED, ModuleKind.GATE, ModuleKind.ENDERDICTION, ModuleKind.WARD, ModuleKind.AMNESIA);

    /** Work Speed Modules, the Gate, Enderdiction and Amnesia modules, and the Ward Modules. */
    @Override
    public Set<ModuleKind> getSupportedModuleKinds() {
        return HUNTER_MODULE_KINDS;
    }

    /** The box Mr. Hunter works: where its Gate and Enderdiction modules act. */
    @Override
    public net.minecraft.world.phys.AABB getModuleArea() {
        return getVolumeBox();
    }

    public boolean hasEnderdiction() {
        return hasModule(ModuleKind.ENDERDICTION);
    }

    /** Whether this Hunter's Enderdiction Module holds a mob of this type standing here: the type is in the affected tag, the
     * spot is inside the box and the module is installed. Like the Gates, it works without fuel unless the module fuel data map gives it a cost. */
    public boolean enderdicts(EntityType<?> type) {
        return type.is(ModTags.EntityTypes.ENDERDICTION_AFFECTED) && hasEnderdiction();
    }

    /** The Gates in the Module slots (each world at most once). */
    public Set<HunterGate> getInstalledGates() {
        Set<HunterGate> gates = EnumSet.noneOf(HunterGate.class);
        for (net.minecraft.world.item.ItemStack module : getModules(ModuleKind.GATE)) {
            HunterGate gate = HunterGate.fromStack(module);
            if (gate != null) gates.add(gate);
        }
        return gates;
    }

    /**
     * Whether this Hunter's Gates stop a natural spawn of this type in its box (the caller has already found that the spot is
     * inside it, through {@link net.scruffy.dermicraft.module.AreaModuleHosts}): the type has to be outside every installed Gate's
     * pool and not always allowed. A Hunter with no Gate stops nothing; one without fuel still does while the Gates are free (the default), since they are not a
     * work step.
     */
    public boolean blocksNaturalSpawn(EntityType<?> type) {
        Set<HunterGate> gates = getInstalledGates();
        return !gates.isEmpty() && !HunterGate.allowsNaturalSpawn(gates, type);
    }

    // ---- Work -------------------------------------------------------------------------------------------

    @Override
    protected void tickFarmWork(Level level) {
        if (!(level instanceof ServerLevel serverLevel)) return;
        if (waveTimer > 0) {
            waveTimer--;
            return;
        }
        waveTimer = currentWaveStepTicks();

        // Loot that spilled because the buffer was full is swept up again once there is room (it costs nothing).
        collectItems(serverLevel, getVolumeBox().inflate(1, 0, 1));

        List<LivingEntity> targets = findTargets(serverLevel);
        int hits = Math.min(targets.size(), SimpleMachineStats.getHunterHitsPerCycle(getEvolutionState()));
        float damage = SimpleMachineStats.getHunterDamage(getEvolutionState());
        float fuelPerHit = SimpleMachineStats.getHunterFuelStepsPerHit();

        int struck = 0;
        for (int i = 0; i < hits; i++) {
            if (!FUEL_TANK.hasEnoughFuel(fuelPerStep())) break; // out of fuel part way through a cycle: stop there
            strike(serverLevel, targets.get(i), damage);
            burnFuel(fuelPerHit);
            struck++;
        }

        // One baited spawn a cycle, after the hits, so a cycle that clears the field also refills it.
        boolean spawned = spawnBaited(serverLevel);

        if (struck > 0 || spawned) {
            tickGradualProgress(currentWaveStepTicks()); // a cycle that struck is real production toward an evolution
            setChanged();
        }
    }

    /** The hostile mobs in the box, nearest to the machine first. */
    private List<LivingEntity> findTargets(ServerLevel level) {
        Vec3 from = Vec3.atCenterOf(worldPosition);
        List<LivingEntity> found = level.getEntitiesOfClass(LivingEntity.class, getVolumeBox(), MrHunterBlockEntity::isTarget);
        found.sort(Comparator.comparingDouble(mob -> mob.distanceToSqr(from)));
        return found;
    }

    /** Hostile (the game's {@link Enemy}), alive and hittable, not a player, not in the ignore tag (empty by default, so bosses are targets). */
    private static boolean isTarget(LivingEntity mob) {
        return mob instanceof Enemy
                && !(mob instanceof Player)
                && mob.isAlive()
                && !mob.isInvulnerable()
                && !mob.getType().is(ModTags.EntityTypes.HUNTER_IGNORES);
    }

    /**
     * One hit: the damage of a player's attack, so loot and XP are a player kill's. The fake player is moved onto the machine
     * first (a hit knocks the mob away from its attacker), and the mob's invulnerability from an earlier hit is cleared, so a
     * hit is never lost to the half-second grace a mob gets after being hurt.
     */
    private void strike(ServerLevel level, LivingEntity target, float damage) {
        FakePlayer hunter = FakePlayerFactory.get(level, HUNTER_PROFILE);
        hunter.setPos(worldPosition.getX() + 0.5, worldPosition.getY(), worldPosition.getZ() + 0.5);

        // The weapon goes in the fake player's hand for the hit, the same stack as the slot's so what it does to itself (Sunder's
        // chain, Shatter's head) lands on the stack the player sees. It goes in the inventory directly: setItemInHand would
        // play an equip sound on every hit.
        ItemStack weapon = INVENTORY.getStackInSlot(WEAPON_SLOT_INDEX);
        int wear = SimpleMachineStats.getHunterWeaponWearPerHit();
        boolean armed = HunterWeapons.isUsable(weapon, wear);
        int hand = hunter.getInventory().selected;
        hunter.getInventory().items.set(hand, armed ? weapon : ItemStack.EMPTY);

        HunterKillEvents.begin(this, target);
        try {
            DamageSource source = level.damageSources().playerAttack(hunter);
            target.invulnerableTime = 0;
            target.hurt(source, armed ? HunterWeapons.getHitDamage(level, weapon, target, source, damage) : damage);
            if (armed) {
                HunterWeapons.afterHit(weapon, target, hunter, wear);
                setChanged();
                updateBlock(); // the slot shows the weapon's wear
            }
            // Amnesia Module: a mob that survived the hit forgets who hit it (bosses and the Warden are on the immune tag). Each wipe
            // pays the module's per-event fuel; a Hunter that cannot pay leaves the mob to retaliate.
            if (target.isAlive() && hasModule(ModuleKind.AMNESIA) && !target.getType().is(ModTags.EntityTypes.AMNESIA_IMMUNE)
                    && trySpendModuleFuel(ModuleKind.AMNESIA)) {
                net.scruffy.dermicraft.module.Amnesia.forget(target, hunter);
            }
        } finally {
            HunterKillEvents.end();
            hunter.getInventory().items.set(hand, ItemStack.EMPTY);
        }
    }

    // ---- Bait ---------------------------------------------------------------------------------------------

    /**
     * One baited spawn event, if the field is under the population cap and there is bait and fuel for it: the first bait stack with
     * enough items makes the bait's number of mobs (clamped to the room the cap leaves) at random places in the box, by the natural
     * spawn rules (so a zombie needs the dark the machine does not light). The bait's items and fuel steps are spent once, in full,
     * and only if at least one mob really appeared. All the numbers come from the bait's data map entry.
     */
    private boolean spawnBaited(ServerLevel level) {
        int room = Math.min(populationCap, getMaxPopulationCap()) - countHostiles(level);
        if (room <= 0) return false;
        if (!FUEL_TANK.hasEnoughFuel(fuelPerStep())) return false;

        Set<HunterGate> gates = getInstalledGates();
        for (int slot = 0; slot < INPUT_INVENTORY.getSlots(); slot++) {
            ItemStack stack = INPUT_INVENTORY.getStackInSlot(slot);
            HunterBaitProperties bait = getBait(stack);
            if (bait == null || stack.getCount() < bait.items()) continue;
            // A bait for a mob of another world needs that world's Gate; this world's own mobs need none.
            if (!HunterGate.allowsBait(gates, level.dimension(), bait.mob())) continue;

            int made = 0;
            for (int i = 0; i < Math.min(bait.mobs(), room); i++) {
                if (trySpawn(level, bait.mob())) made++;
            }
            if (made == 0) return false; // no room this cycle: try again next one, nothing spent
            INPUT_INVENTORY.extractItem(slot, bait.items(), false);
            burnFuel(bait.fuelSteps());
            return true;
        }
        return false;
    }

    /** Every hostile mob standing in the field, however it got there (the cap counts what is there, not what the bait made). */
    private int countHostiles(ServerLevel level) {
        return level.getEntitiesOfClass(LivingEntity.class, getVolumeBox(),
                mob -> mob instanceof Enemy && !(mob instanceof Player) && mob.isAlive()).size();
    }

    /** Makes one mob of this type at a random legal spot in the box; false if none of a few tries found one. */
    private boolean trySpawn(ServerLevel level, EntityType<?> type) {
        AABB box = getVolumeBox();
        RandomSource random = level.getRandom();
        int height = Math.max(1, (int) box.getYsize());

        for (int attempt = 0; attempt < SPAWN_ATTEMPTS; attempt++) {
            BlockPos pos = BlockPos.containing(
                    box.minX + random.nextDouble() * box.getXsize(),
                    box.minY + random.nextInt(height),
                    box.minZ + random.nextDouble() * box.getZsize());
            if (!level.isLoaded(pos)) continue;
            if (!SpawnPlacements.isSpawnPositionOk(type, level, pos)) continue;
            if (!SpawnPlacements.checkSpawnRules(castType(type), level, MobSpawnType.SPAWNER, pos, random)) continue;

            Entity created = type.create(level);
            if (!(created instanceof Mob mob)) {
                if (created != null) created.discard();
                return false; // a bait for something that is not a mob is a data pack mistake: spend nothing
            }
            // Piglins and hoglins would turn into zombified ones outside the Nether; a baited one is spawned immune.
            if (mob instanceof AbstractPiglin piglin) piglin.setImmuneToZombification(true);
            if (mob instanceof Hoglin hoglin) hoglin.setImmuneToZombification(true);
            // A Wither made by code skips the build ritual's charge; start it the way the ritual does (invulnerable, then its blast).
            if (mob instanceof net.minecraft.world.entity.boss.wither.WitherBoss wither) wither.makeInvulnerable();
            mob.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, random.nextFloat() * 360f, 0f);
            if (!level.noCollision(mob) || !mob.checkSpawnObstruction(level)) {
                mob.discard();
                continue;
            }
            EventHooks.finalizeMobSpawn(mob, level, level.getCurrentDifficultyAt(pos), MobSpawnType.SPAWNER, null);
            level.addFreshEntityWithPassengers(mob);
            return true;
        }
        return false;
    }

    @SuppressWarnings("unchecked")
    private static <T extends Entity> EntityType<T> castType(EntityType<?> type) {
        return (EntityType<T>) type;
    }

    // ---- What a kill hands the machine (called from HunterKillEvents) -------------------------------------

    /** The kill's drops go to the output buffer, and spill where the mob died if it is full. */
    public void acceptKillLoot(ServerLevel level, BlockPos at, List<ItemStack> stacks) {
        for (ItemStack stack : stacks) {
            overflowToBufferOrDrop(level, at, stack);
        }
        setChanged();
    }

    /** The kill's XP goes into the tank as Knowledge Colloid; what does not fit becomes orbs where the mob died. */
    public void acceptKillXp(ServerLevel level, Vec3 at, int xp) {
        if (xp <= 0) return;
        int taken = XP_TANK.fill(new FluidStack(ModFluids.SOURCE_KNOWLEDGE_COLLOID.get(), xp * MB_PER_XP_POINT),
                IFluidHandler.FluidAction.EXECUTE) / MB_PER_XP_POINT;
        if (taken < xp) ExperienceOrb.award(level, at, xp - taken);
        setChanged();
    }

    // ---- Range preview -----------------------------------------------------------------------------
    // The particle box is the shared one (AbstractFarmBlockEntity#tickPreview); only the volume is the Hunter's: its kill zone.

    @Override
    protected AABB getFieldBox(Level level) {
        return getVolumeBox();
    }

    // ---- Slots, automation and Gate integration -----------------------------------------------------

    // The XP tank's own container slot is a second fluid-container slot beside the fuel one.
    @Nullable
    @Override
    protected ModFluidTank getTankForSlot(int slot) {
        return slot == XP_TANK.SLOT ? XP_TANK : super.getTankForSlot(slot);
    }

    // The bottom face is an output only: Knowledge Colloid out of the XP tank and the output buffer out, nothing in.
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
                ? Component.translatable("tooltip.dermicraft.idep.face.mr_hunter.bottom")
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

    /** Fuel first (the machine stops dead without it), then the output buffer, then the XP (a passive catch-tray). */
    @Override
    protected void addChannels(List<Channel> channels, boolean exposeFluid, boolean exposeItem) {
        if (exposeFluid) {
            channels.add(fuelChannel());
        }
        if (exposeItem) {
            channels.add(inputChannel("bait", "Bait")); // without it nothing spawns, but the machine still hunts
            channels.add(new Channel.ItemChannel("output", Component.literal("Output Buffer"), Channel.IO.OUT, BUFFER_CHANNEL));
        }
        if (exposeFluid) {
            channels.add(new Channel.FluidChannel("xp", Component.literal("Knowledge Colloid"), Channel.IO.OUT, XP_TANK));
        }
    }

    // ---- Saving ---------------------------------------------------------------------------------------

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("xp_tank", XP_TANK.writeToNBT(registries, new CompoundTag()));
        tag.putInt("populationCap", populationCap);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("xp_tank")) XP_TANK.readFromNBT(registries, tag.getCompound("xp_tank"));
        if (tag.contains("populationCap")) populationCap = tag.getInt("populationCap");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new MrHunterMenu(containerId, playerInventory, this);
    }
}
