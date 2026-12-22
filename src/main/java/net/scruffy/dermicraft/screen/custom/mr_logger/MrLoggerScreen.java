package net.scruffy.dermicraft.screen.custom.mr_logger;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.level.block.Block;
import net.scruffy.dermicraft.datagen.datamaps.ModDataMaps;
import net.scruffy.dermicraft.property.LoggerLeafProperties;
import net.scruffy.dermicraft.screen.TableTooltip;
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
                this::getLeafTooltip).withTable(this::getLeafTable);
        FarmOption growth = toggleOption("gui.dermicraft.farm.option.growth", GROWTH_ICON, menu::isAcceleratingGrowth,
                MrLoggerMenu.BUTTON_GROWTH, () -> List.of(Component.translatable(menu.isAcceleratingGrowth()
                        ? "tooltip.dermicraft.mr_logger.growth_on" : "tooltip.dermicraft.mr_logger.growth_off")));
        return List.of(leaves, growth);
    }

    /**
     * While Shift is held on the leaf option: what each kind of leaves needs. Leaves that need the same thing share a row, so
     * the default is the single line "All leaves".
     */
    private Optional<TooltipComponent> getLeafTable() {
        if (!Screen.hasShiftDown()) return Optional.empty();

        // Requirement's name -> the leaves that need it.
        Map<String, List<Component>> groups = new TreeMap<>();
        for (Holder<Block> leaf : BuiltInRegistries.BLOCK.getTagOrEmpty(BlockTags.LEAVES)) {
            LoggerLeafProperties properties = leaf.getData(ModDataMaps.LOGGER_LEAVES);
            String needed = "-";
            if (properties != null && properties.item().isPresent() && properties.item().get().getItems().length > 0) {
                needed = properties.item().get().getItems()[0].getHoverName().getString();
            }
            groups.computeIfAbsent(needed, key -> new ArrayList<>()).add(leaf.value().getName());
        }

        // The largest group is named as a whole; the exceptions are listed one by one.
        String common = groups.entrySet().stream().max(Comparator.comparingInt(group -> group.getValue().size()))
                .map(Map.Entry::getKey).orElse("-");
        Component out = Component.translatable("tooltip.dermicraft.mr_logger.table.leaf_blocks");
        List<List<Component>> rows = new ArrayList<>();
        rows.add(List.of(Component.translatable(groups.size() > 1
                ? "tooltip.dermicraft.mr_logger.table.other_leaves" : "tooltip.dermicraft.mr_logger.table.all_leaves"),
                Component.literal(common), out));
        groups.forEach((needed, leaves) -> {
            if (needed.equals(common)) return;
            for (Component leaf : leaves) {
                rows.add(List.of(leaf, Component.literal(needed), out));
            }
        });

        return Optional.of(new TableTooltip(List.of(
                Component.translatable("tooltip.dermicraft.mr_logger.table.leaves"),
                Component.translatable("tooltip.dermicraft.mr_shepherd.table.in"),
                Component.translatable("tooltip.dermicraft.mr_shepherd.table.out")), rows));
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
