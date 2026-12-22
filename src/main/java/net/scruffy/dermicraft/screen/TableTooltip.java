package net.scruffy.dermicraft.screen;

import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.tooltip.TooltipComponent;

import java.util.List;

/**
 * A table inside a tooltip: a header row, then the rows, each column as wide as its widest cell. Drawn by
 * {@link ClientTableTooltip}, which is registered in {@code DermicraftClient}.
 */
public record TableTooltip(List<Component> header, List<List<Component>> rows) implements TooltipComponent {}
