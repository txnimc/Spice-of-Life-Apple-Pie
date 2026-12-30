package com.tarinoita.solsweetpotato.utils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;

public final class ComplexityParser {
    private ComplexityParser() {
    }

    /** Foods of mods that aren't installed are left out without a word: the default config has some. */
    public static Map<Item, Double> parse(List<String> unparsed, List<String> problems) {
        Map<Item, Double> complexity = new HashMap<>();
        for (String text : unparsed) {
            String[] args = text.split(",");
            Identifier id = Identifier.tryParse(args[0].trim());
            if (args.length != 2 || id == null) {
                problems.add("Invalid complexity specification: " + text);
                continue;
            }
            try {
                double value = Double.parseDouble(args[1].trim());
                BuiltInRegistries.ITEM.getOptional(id).ifPresent(item -> complexity.put(item, value));
            } catch (NumberFormatException e) {
                problems.add("Second argument in complexity specification needs to be a number: " + text);
            }
        }
        return complexity;
    }
}
