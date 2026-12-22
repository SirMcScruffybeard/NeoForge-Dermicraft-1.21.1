package net.scruffy.dermicraft.screen;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.network.chat.Component;
import org.joml.Matrix4f;

import java.util.List;

/** Draws a {@link TableTooltip}: a yellow header row and grey rows, with " | " between the columns. */
public record ClientTableTooltip(TableTooltip table) implements ClientTooltipComponent {

    private static final int ROW_HEIGHT = 10;
    private static final String SEPARATOR = " | ";

    @Override
    public int getHeight() {
        return (table.rows().size() + 1) * ROW_HEIGHT + 2;
    }

    @Override
    public int getWidth(Font font) {
        int columns = table.header().size();
        int width = font.width(SEPARATOR) * (columns - 1);
        for (int column = 0; column < columns; column++) {
            width += getColumnWidth(font, column);
        }
        return width;
    }

    private int getColumnWidth(Font font, int column) {
        int width = font.width(table.header().get(column));
        for (List<Component> row : table.rows()) {
            width = Math.max(width, font.width(row.get(column)));
        }
        return width;
    }

    @Override
    public void renderText(Font font, int x, int y, Matrix4f matrix, MultiBufferSource.BufferSource bufferSource) {
        renderRow(font, table.header(), x, y, ChatFormatting.YELLOW, matrix, bufferSource);
        for (int i = 0; i < table.rows().size(); i++) {
            renderRow(font, table.rows().get(i), x, y + (i + 1) * ROW_HEIGHT, ChatFormatting.GRAY, matrix, bufferSource);
        }
    }

    private void renderRow(Font font, List<Component> cells, int x, int y, ChatFormatting color, Matrix4f matrix,
                           MultiBufferSource.BufferSource bufferSource) {
        int cellX = x;
        for (int column = 0; column < cells.size(); column++) {
            draw(font, cells.get(column).copy().withStyle(color), cellX, y, matrix, bufferSource);
            cellX += getColumnWidth(font, column);
            if (column < cells.size() - 1) {
                draw(font, Component.literal(SEPARATOR).withStyle(ChatFormatting.DARK_GRAY), cellX, y, matrix, bufferSource);
                cellX += font.width(SEPARATOR);
            }
        }
    }

    private static void draw(Font font, Component text, int x, int y, Matrix4f matrix, MultiBufferSource.BufferSource bufferSource) {
        font.drawInBatch(text, x, y, -1, true, matrix, bufferSource, Font.DisplayMode.NORMAL, 0, 15728880);
    }
}
