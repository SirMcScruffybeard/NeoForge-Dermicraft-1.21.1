package net.scruffy.dermicraft.screen.custom.mr_hunter;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.items.SlotItemHandler;
import net.scruffy.dermicraft.block.entity.custom.MrHunterBlockEntity;
import net.scruffy.dermicraft.block.entity.custom.base.AbstractFarmBlockEntity;
import net.scruffy.dermicraft.screen.AbstractFarmMenu;
import net.scruffy.dermicraft.screen.ModMenuTypes;
import net.scruffy.dermicraft.util.HunterWeapons;

/**
 * Mr. Hunter's menu: the shared farm menu's Home, Field and Module tabs, with the XP container and the weapon on Home, the bait
 * as the input row, and a Population tab for the cap.
 */
public class MrHunterMenu extends AbstractFarmMenu<MrHunterBlockEntity> {

    public static final int POPULATION_TAB = FIRST_EXTRA_TAB;

    /** Backdrop position of the XP container, above the fuel one. */
    public static final int XP_SLOT_X = 7;
    public static final int XP_SLOT_Y = 24;

    /** Backdrop position of the weapon slot, above the XP container. */
    public static final int WEAPON_SLOT_X = 7;
    public static final int WEAPON_SLOT_Y = 5;

    // clickMenuButton ids, as Mr. Shepherd's.
    public static final int BUTTON_CAP_UP = 0;
    public static final int BUTTON_CAP_DOWN = 1;

    public MrHunterMenu(int containerId, Inventory inv, FriendlyByteBuf extraData) {
        this(containerId, inv, inv.player.level().getBlockEntity(extraData.readBlockPos()), extraData.readVarInt());
    }

    /** Opens on the tab the block asked for (the Module tab after a Module is right-clicked). */
    public MrHunterMenu(int containerId, Inventory inv, BlockEntity blockEntity) {
        this(containerId, inv, blockEntity, ((AbstractFarmBlockEntity) blockEntity).consumeRequestedTab());
    }

    public MrHunterMenu(int containerId, Inventory inv, BlockEntity blockEntity, int initialTab) {
        super(ModMenuTypes.MR_HUNTER_MENU.get(), containerId, inv, blockEntity,
                ((MrHunterBlockEntity) blockEntity).getInventorySize(), initialTab);

        addFuelSlot();
        addBufferSlots();
        addHomeSlot(BE.getXpTank().SLOT, XP_SLOT_X, XP_SLOT_Y);
        addWeaponSlot();
        addInputSlots(); // the bait
        addModuleTabSlots();
    }

    /** The weapon slot: Home tab only, one weapon from the weapon tag. */
    private void addWeaponSlot() {
        this.addSlot(new SlotItemHandler(BE.getItemHandler(null), MrHunterBlockEntity.WEAPON_SLOT_INDEX,
                WEAPON_SLOT_X + 1, WEAPON_SLOT_Y + 1) {
            @Override
            public boolean isActive() {
                return getActiveTab() == HOME_TAB;
            }

            @Override
            public boolean mayPlace(ItemStack stack) {
                return HunterWeapons.isWeapon(stack);
            }

            @Override
            public int getMaxStackSize() {
                return 1;
            }
        });
    }

    @Override
    protected boolean clickExtraButton(int id) {
        switch (id) {
            case BUTTON_CAP_UP -> BE.changePopulationCap(1);
            case BUTTON_CAP_DOWN -> BE.changePopulationCap(-1);
            default -> {
                return false;
            }
        }
        return true;
    }

    public int getPopulationCap() {
        return BE.getPopulationCap();
    }

    public int getMaxPopulationCap() {
        return BE.getMaxPopulationCap();
    }
}
