package net.scruffy.dermicraft.screen.custom.mr_logger;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.scruffy.dermicraft.screen.AbstractFarmScreen;

/**
 * Mr. Logger's screen: the shared farm screen's tabs, with the leaf and sapling-growth
 * settings on the Options tab. The leaf button shows shears or leaves for how felled leaves are collected.
 */
public class MrLoggerScreen extends AbstractFarmScreen<MrLoggerMenu> {

    private static final ItemStack SHEARS_ICON = new ItemStack(Items.SHEARS);
    private static final ItemStack LEAF_ICON = new ItemStack(Items.OAK_LEAVES);
    private static final ItemStack GROWTH_ICON = new ItemStack(Items.BONE_MEAL);

    public MrLoggerScreen(MrLoggerMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
    }

    @Override
    protected Component getInputSlotTooltip() {
        return Component.translatable("tooltip.dermicraft.slot.sapling");
    }

    @Override
    protected List<FarmOption> createExtraOptions() {
        FarmOption leaves = new FarmOption(
                () -> Component.translatable(menu.isHarvestingLeaves()
                        ? "gui.dermicraft.farm.option.leaves_sheared" : "gui.dermicraft.farm.option.leaves_broken"),
                (guiGraphics, x, y) -> renderItemButton(guiGraphics, x, y, menu.isHarvestingLeaves() ? SHEARS_ICON : LEAF_ICON, true),
                () -> minecraft.gameMode.handleInventoryButtonClick(menu.containerId, MrLoggerMenu.BUTTON_LEAVES),
                this::getLeafTooltip);
        FarmOption growth = toggleOption("gui.dermicraft.farm.option.growth", GROWTH_ICON, menu::isAcceleratingGrowth,
                MrLoggerMenu.BUTTON_GROWTH, () -> List.of(Component.translatable(menu.isAcceleratingGrowth()
                        ? "tooltip.dermicraft.mr_logger.growth_on" : "tooltip.dermicraft.mr_logger.growth_off")));
        return List.of(leaves, growth);
    }

    private List<Component> getLeafTooltip() {
        List<Component> lines = new ArrayList<>();
        lines.add(Component.translatable(menu.isHarvestingLeaves()
                ? "tooltip.dermicraft.mr_logger.leaves_on" : "tooltip.dermicraft.mr_logger.leaves_off"));
        if (Screen.hasShiftDown()) {
            lines.add(Component.translatable("tooltip.dermicraft.mr_logger.leaves_on_info").withStyle(ChatFormatting.GRAY));
            lines.add(Component.translatable("tooltip.dermicraft.mr_logger.leaves_off_info").withStyle(ChatFormatting.GRAY));
        } else {
            lines.add(Component.translatable("tooltip.dermicraft.hold_shift_for_info", Component.literal("Shift").withStyle(ChatFormatting.YELLOW)).withStyle(ChatFormatting.DARK_GRAY));
        }
        return lines;
    }
}
