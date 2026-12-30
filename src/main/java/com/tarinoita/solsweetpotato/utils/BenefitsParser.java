package com.tarinoita.solsweetpotato.utils;

import com.tarinoita.solsweetpotato.tracking.benefits.AttributeBenefit;
import com.tarinoita.solsweetpotato.tracking.benefits.Benefit;
import com.tarinoita.solsweetpotato.tracking.benefits.EffectBenefit;
import com.tarinoita.solsweetpotato.util.Game;
import java.util.ArrayList;
import java.util.List;

public final class BenefitsParser {
    private BenefitsParser() {
    }

    /** The benefits of each threshold; there may be more or fewer entries than thresholds. */
    public static List<List<Benefit>> parse(List<String> unparsed, List<Double> thresholds, List<String> problems) {
        List<List<Benefit>> all = new ArrayList<>();
        for (int i = 0; i < Math.min(unparsed.size(), thresholds.size()); i++) {
            List<Benefit> benefits = new ArrayList<>();
            for (String text : unparsed.get(i).split(";")) {
                if (text.isBlank()) continue;
                Benefit benefit = parse(text.trim(), thresholds.get(i), problems);
                if (benefit != null) benefits.add(benefit);
            }
            all.add(benefits);
        }
        return all;
    }

    private static Benefit parse(String text, double threshold, List<String> problems) {
        boolean detriment = text.startsWith("-");
        String[] args = (detriment || text.startsWith("+") ? text.substring(1) : text).split(",");
        if (args.length < 2) {
            problems.add("Invalid benefit specification: " + text);
            return null;
        }
        String name = args[1].trim();
        double value = 0;
        try {
            if (args.length > 2) value = Double.parseDouble(args[2].trim());
        } catch (NumberFormatException e) {
            problems.add("The value has to be a number: " + text);
            return null;
        }
        switch (args[0].trim()) {
            case "attribute" -> {
                if (value == 0) problems.add("Need to specify a value when defining an attribute benefit: " + text);
                else if (Game.attributeName(name) == null) problems.add("There is no attribute " + name + ": " + text);
                return new AttributeBenefit(name, value, threshold, detriment);
            }
            case "effect" -> {
                if (Game.effectName(name) == null) problems.add("There is no effect " + name + ": " + text);
                if (value >= 0 && value <= 255) return new EffectBenefit(name, value, threshold, detriment);
                problems.add("The strength of an effect has to be from 0 to 255: " + text);
                return null;
            }
            default -> {
                problems.add("Invalid benefit type: " + text);
                return null;
            }
        }
    }
}
