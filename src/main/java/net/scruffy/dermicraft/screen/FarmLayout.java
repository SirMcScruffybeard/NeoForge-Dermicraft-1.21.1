package net.scruffy.dermicraft.screen;

/**
 * Where things sit on a farm machine's screen, shared by the menu (which places the slots) and the screen (which draws
 * the backdrops). Pure constants, so the server can load the menu without ever touching a client class. Coordinates are
 * the backdrop's top-left inside the 176 x 166 main panel; a slot sits one pixel in from its backdrop.
 */
public final class FarmLayout {

    private FarmLayout() {}

    public static final int SLOT_SIZE = 18;

    // ---- Options tab ----
    /** The option buttons fill a grid, left to right and then down. */
    private static final int OPTIONS_PER_ROW = 7;
    private static final int OPTION_SPACING = 22;

    public static int getOptionX(int index) {
        return 7 + index % OPTIONS_PER_ROW * OPTION_SPACING;
    }

    public static int getOptionY(int index) {
        return 8 + index / OPTIONS_PER_ROW * OPTION_SPACING;
    }

    /** The "Field: W x L x H" readout, at the top of the Field tab. */
    public static final int READOUT_X = 7;
    public static final int READOUT_Y = 8;

    /** The fuel row: the container slot, then the horizontal gauge just right of it. */
    public static final int FUEL_SLOT_X = 7;
    public static final int FUEL_SLOT_Y = 44;
    public static final int FUEL_GAUGE_X = 26;
    public static final int FUEL_GAUGE_Y = 44;

    /** The input row (seeds, saplings, feed): up to three rows of four slots right of the fuel gauge. The first row is level with
     * the fuel gauge and each later row sits above it, so a tier's new slots appear on top. */
    public static final int INPUT_ROW_X = 97;
    public static final int INPUT_ROW_Y = 44;
    public static final int INPUT_COLUMNS = 4;

    /** The backdrop's left edge for input slot {@code index} (0 is the first slot of the bottom row). */
    public static int getInputSlotX(int index) {
        return INPUT_ROW_X + (index % INPUT_COLUMNS) * SLOT_SIZE;
    }

    /** The backdrop's top edge for input slot {@code index}. */
    public static int getInputSlotY(int index) {
        return INPUT_ROW_Y - (index / INPUT_COLUMNS) * SLOT_SIZE;
    }

    /** The output buffer row, nine slots across. */
    public static final int BUFFER_ROW_X = 7;
    public static final int BUFFER_ROW_Y = 64;

    // ---- Field tab ----
    /** The three stepper rows: a label on the left, a minus and a plus button on the right. */
    public static final int FIELD_LABEL_X = 7;
    public static final int FIELD_MINUS_X = 63;
    public static final int FIELD_PLUS_X = 83;
    public static final int FIELD_WIDTH_ROW_Y = 16;
    public static final int FIELD_LENGTH_ROW_Y = 38;
    public static final int FIELD_DISTANCE_ROW_Y = 60;

    /**
     * The Field tab's four steppers in two columns of two, each a short label then a minus and a plus: Width and Length down the
     * left, Height and Distance down the right. The labels are short ('W: 9'); hovering one gives the full name.
     */
    public static final int FIELD_ROW_1_Y = 24;
    public static final int FIELD_ROW_2_Y = 48;
    public static final int FIELD_LEFT_LABEL_X = 7;
    public static final int FIELD_LEFT_MINUS_X = 37;
    public static final int FIELD_LEFT_PLUS_X = 57;
    public static final int FIELD_RIGHT_LABEL_X = 93;
    public static final int FIELD_RIGHT_MINUS_X = 123;
    public static final int FIELD_RIGHT_PLUS_X = 143;
    public static final int FIELD_LABEL_WIDTH = 28;
}
