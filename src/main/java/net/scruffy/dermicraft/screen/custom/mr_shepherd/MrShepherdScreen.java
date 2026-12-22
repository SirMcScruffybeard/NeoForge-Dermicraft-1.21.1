package net.scruffy.dermicraft.screen.custom.mr_shepherd;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.scruffy.dermicraft.screen.TableTooltip;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.scruffy.dermicraft.datagen.datamaps.ModDataMaps;
import net.scruffy.dermicraft.property.ShepherdHarvestProperties;
import net.scruffy.dermicraft.renderer.gui.FluidTankRenderer;
import net.scruffy.dermicraft.screen.AbstractFarmScreen;
import net.scruffy.dermicraft.screen.FarmLayout;

import java.util.ArrayList;
import java.util.List;
import java.util.Comparator;
import java.util.Optional;

/**
 * Mr. Shepherd's screen: the shared farm screen's Home and Field tabs, with the XP gauge as a second horizontal row
 * above the fuel row and the feed row beside the fuel row on Home, and a Population tab with the cap steppers.
 */
public class MrShepherdScreen extends AbstractFarmScreen<MrShepherdMenu> {

    // The XP gauge sits just above the fuel gauge, same size and style, with its container slot to its left.
    private static final int XP_GAUGE_X = FarmLayout.FUEL_GAUGE_X;
    private static final int XP_GAUGE_Y = MrShepherdMenu.XP_SLOT_Y;

    // The cap readout and its two steppers on the Population tab, laid out like a Field row.
    private static final int CAP_ROW_Y = FarmLayout.FIELD_WIDTH_ROW_Y;

    private FluidTankRenderer xpRenderer;

    public MrShepherdScreen(MrShepherdMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        addStepper(MrShepherdMenu.POPULATION_TAB, MrShepherdMenu.BUTTON_CAP_DOWN, false, FarmLayout.FIELD_MINUS_X, CAP_ROW_Y);
        addStepper(MrShepherdMenu.POPULATION_TAB, MrShepherdMenu.BUTTON_CAP_UP, true, FarmLayout.FIELD_PLUS_X, CAP_ROW_Y);
    }

    @Override
    protected void init() {
        super.init();
        xpRenderer = createGaugeRenderer(menu.BE.getXpTank().getCapacity());
    }

    @Override
    protected Component getInputSlotTooltip() {
        return Component.translatable("tooltip.dermicraft.slot.animal_feed");
    }

    @Override
    protected List<FarmTab> createExtraTabs() {
        return List.of(farmTab("population"));
    }

    @Override
    protected List<FarmOption> createExtraOptions() {
        return List.of(
                toggleOption("gui.dermicraft.farm.option.harvest", new ItemStack(Items.BUCKET), menu.BE::isHarvestEnabled,
                        MrShepherdMenu.BUTTON_HARVEST, this::getHarvestTooltip).withTable(this::getHarvestTable),
                toggleOption("gui.dermicraft.farm.option.breed_and_cull", new ItemStack(Items.WHEAT), menu.BE::isBreedAndCull,
                        MrShepherdMenu.BUTTON_BREED_AND_CULL, () -> List.of(Component.translatable(menu.BE.isBreedAndCull()
                                ? "tooltip.dermicraft.mr_shepherd.breed_on" : "tooltip.dermicraft.mr_shepherd.breed_off"))));
    }

    private List<Component> getHarvestTooltip() {
        if (!menu.BE.isHarvestEnabled()) {
            return List.of(Component.translatable("tooltip.dermicraft.mr_shepherd.harvest_off"));
        }
        List<Component> lines = new ArrayList<>();
        lines.add(Component.translatable("tooltip.dermicraft.mr_shepherd.harvest_on"));
        if (!Screen.hasShiftDown()) {
            lines.add(Component.translatable("tooltip.dermicraft.hold_shift_for_info",
                    Component.literal("Shift").withStyle(ChatFormatting.YELLOW)).withStyle(ChatFormatting.DARK_GRAY));
        }
        return lines;
    }

    /** While Shift is held on an enabled Harvest option: every harvest the shepherd_harvest data map allows. */
    private Optional<TooltipComponent> getHarvestTable() {
        if (!menu.BE.isHarvestEnabled() || !Screen.hasShiftDown()) return Optional.empty();

        List<List<Component>> rows = new ArrayList<>();
        BuiltInRegistries.ENTITY_TYPE.getDataMap(ModDataMaps.SHEPHERD_HARVEST).forEach((mob, properties) -> {
            Component mobName = BuiltInRegistries.ENTITY_TYPE.get(mob).getDescription();
            for (ShepherdHarvestProperties.Harvest harvest : properties.harvests()) {
                // A tag may match several items; the first stands for it. Shearing has no fixed result in the data.
                Component in = harvest.item()
                        .filter(ingredient -> ingredient.getItems().length > 0)
                        .<Component>map(ingredient -> ingredient.getItems()[0].getHoverName())
                        .orElseGet(() -> Component.literal("-"));
                Component out = harvest.result()
                        .<Component>map(ItemStack::getHoverName)
                        .orElseGet(() -> Component.translatable("tooltip.dermicraft.mr_shepherd.harvest_shearing"));
                rows.add(List.of(mobName, in, out));
            }
        });
        rows.sort(Comparator.comparing((List<Component> row) -> row.get(0).getString())
                .thenComparing(row -> row.get(2).getString()));

        return Optional.of(new TableTooltip(List.of(
                Component.translatable("tooltip.dermicraft.mr_shepherd.table.mob"),
                Component.translatable("tooltip.dermicraft.mr_shepherd.table.in"),
                Component.translatable("tooltip.dermicraft.mr_shepherd.table.out")), rows));
    }

    @Override
    protected void renderHomeExtras(GuiGraphics guiGraphics, int x, int y) {
        renderSlotBackdrop(guiGraphics, x + MrShepherdMenu.XP_SLOT_X, y + MrShepherdMenu.XP_SLOT_Y);
        renderGauge(guiGraphics, xpRenderer, menu.BE.getXpTank().getFluid(), x + XP_GAUGE_X, y + XP_GAUGE_Y);
    }

    @Override
    protected void renderHomeLabels(GuiGraphics guiGraphics, int mouseX, int mouseY, int x, int y) {
        renderFluidTooltipArea(guiGraphics, mouseX, mouseY, x, y, menu.BE.getXpTank().getFluid(),
                XP_GAUGE_X + 1, XP_GAUGE_Y + 1, xpRenderer, Component.translatable("tooltip.dermicraft.gauge.xp"));

        renderItemSlotTooltipArea(guiGraphics, mouseX, mouseY, x, y, MrShepherdMenu.XP_SLOT_X + 1, MrShepherdMenu.XP_SLOT_Y + 1,
                menu.BE.getItemHandler(null).getStackInSlot(menu.BE.getXpTank().SLOT),
                Component.translatable("tooltip.dermicraft.slot.xp_container"));
    }

    @Override
    protected void renderExtraTabLabels(GuiGraphics guiGraphics, int tab) {
        if (tab == MrShepherdMenu.POPULATION_TAB) {
            drawRowLabel(guiGraphics, Component.translatable("gui.dermicraft.mr_shepherd.cap", menu.getPopulationCap()), CAP_ROW_Y);
        }
    }
}
