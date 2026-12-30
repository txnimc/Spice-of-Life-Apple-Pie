package com.tarinoita.solsweetpotato.tracking.benefits;

/** Adds to an attribute. */
public final class AttributeBenefit extends Benefit {
    public AttributeBenefit(String name, double value, double threshold, boolean detriment) {
        super("attribute", name, value, threshold, detriment);
    }
}
