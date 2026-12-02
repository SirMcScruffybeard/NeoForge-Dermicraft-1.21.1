package net.scruffy.dermicraft.module;

/**
 * How several modules of one kind combine their bonuses. The set is closed (code); which mode a kind uses, and its
 * parameter, is configuration (see {@link StackingRule}).
 */
public enum StackingMode {
    /** Every module counts in full: the bonuses are summed. */
    ADD,
    /** Strongest first, each next module counts at {@code ratio} times the weight of the one before it (1, r, r^2, ...). */
    DIMINISHING,
    /** Only the strongest module counts. */
    MAX,
    /** The bonuses compound: the result is the product of (1 + bonus) minus 1. */
    MULTIPLY
}
