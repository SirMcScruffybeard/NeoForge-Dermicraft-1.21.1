package net.scruffy.dermicraft.module;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

/**
 * A kind's stacking rule: a {@link StackingMode} and its ratio (only {@link StackingMode#DIMINISHING} reads the ratio).
 * {@link #combine} takes each installed module's own bonus and returns the total bonus, which the caller adds to its base
 * (1 for a speed multiplier, 0 for a capacity in mB).
 */
public record StackingRule(StackingMode mode, double ratio) {

    /** Plain summing, the default for a kind with no numbers to stack. */
    public static final StackingRule ADD = new StackingRule(StackingMode.ADD, 1.0);

    public double combine(Collection<? extends Number> bonuses) {
        if (bonuses.isEmpty()) return 0.0;
        switch (mode) {
            case MAX -> {
                double best = Double.NEGATIVE_INFINITY;
                for (Number bonus : bonuses) best = Math.max(best, bonus.doubleValue());
                return best;
            }
            case MULTIPLY -> {
                double product = 1.0;
                for (Number bonus : bonuses) product *= 1.0 + bonus.doubleValue();
                return product - 1.0;
            }
            case DIMINISHING -> {
                List<Double> sorted = new ArrayList<>();
                for (Number bonus : bonuses) sorted.add(bonus.doubleValue());
                sorted.sort(Collections.reverseOrder());
                double total = 0.0;
                double weight = 1.0;
                for (double bonus : sorted) {
                    total += bonus * weight;
                    weight *= ratio;
                }
                return total;
            }
            default -> {
                double total = 0.0;
                for (Number bonus : bonuses) total += bonus.doubleValue();
                return total;
            }
        }
    }
}
