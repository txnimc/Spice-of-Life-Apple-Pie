package com.tarinoita.solsweetpotato.tracking.benefits;

/** What a player gets when their food diversity reaches {@code threshold}, or a detriment they have until then. */
public abstract sealed class Benefit permits AttributeBenefit, EffectBenefit {
    private final String type;
    private final String name;
    private final double value;
    private final double threshold;
    private final boolean detriment;

    Benefit(String type, String name, double value, double threshold, boolean detriment) {
        this.type = type;
        this.name = name;
        this.value = value;
        this.threshold = threshold;
        this.detriment = detriment;
    }

    public boolean isDetriment() {
        return detriment;
    }

    public String getName() {
        return name;
    }

    /** "attribute" or "effect". */
    public String getType() {
        return type;
    }

    public double getValue() {
        return value;
    }

    public double getThreshold() {
        return threshold;
    }

    /** Whether a player with this diversity has it. */
    public boolean isActive(double diversity) {
        return (diversity >= threshold) != detriment;
    }

    @Override
    public String toString() {
        return "[" + type + ", " + name + ", " + value + "]";
    }
}
