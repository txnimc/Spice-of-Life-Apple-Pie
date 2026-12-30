package com.tarinoita.solsweetpotato.util;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** The options of one config file: their names, comments and defaults, and how the file is read and written. No game classes in here. */
public final class Options {
    /** @param fallback an Integer, Double, Boolean, or a List of Doubles or Strings; the type of the option */
    private record Option(String table, String key, Object fallback, double min, double max, List<String> comment) {
        String name() {
            return table + "." + key;
        }
    }

    private final List<Option> options = new ArrayList<>();

    public Options add(String table, String key, Object fallback, String... comment) {
        return add(table, key, fallback, -Double.MAX_VALUE, Double.MAX_VALUE, comment);
    }

    public Options add(String table, String key, Object fallback, double min, double max, String... comment) {
        options.add(new Option(table, key, fallback, min, max, List.of(comment)));
        return this;
    }

    /** All the values, with the defaults where the file has none or none that fits. Whatever is wrong goes to {@code problems}. */
    public Map<String, Object> read(Map<String, Object> file, List<String> problems) {
        Map<String, Object> values = new HashMap<>();
        for (Option option : options) {
            Object given = file.get(option.name());
            Object value = given == null ? option.fallback : fit(option, given, problems);
            if (value == null) {
                problems.add(option.name() + " can't be " + Toml.write(given) + ", using the default");
                value = option.fallback;
            }
            values.put(option.name(), value);
        }
        return values;
    }

    private static Object fit(Option option, Object given, List<String> problems) {
        if (option.fallback instanceof Boolean) return given instanceof Boolean ? given : null;
        if (option.fallback instanceof List<?>) {
            if (!(given instanceof List<?> list)) return null;
            boolean numbers = option.key.equals("thresholds");
            List<Object> good = new ArrayList<>();
            for (Object entry : list) {
                if (numbers ? entry instanceof Double : entry instanceof String) good.add(entry);
                else problems.add(option.name() + ": leaving out " + Toml.write(entry));
            }
            return good;
        }
        if (!(given instanceof Double number) || number.isNaN()) return null;
        double clamped = Math.max(option.min, Math.min(option.max, number));
        if (clamped != number) problems.add(option.name() + " has to be from " + option.min + " to " + option.max + ", using " + clamped);
        return option.fallback instanceof Integer ? (Object) (int) Math.round(clamped) : (Object) clamped;
    }

    public boolean complete(Map<String, Object> file) {
        return options.stream().allMatch(option -> file.containsKey(option.name()));
    }

    public String write(Map<String, Object> values, boolean comments) {
        StringBuilder out = new StringBuilder();
        String table = "";
        for (Option option : options) {
            if (!option.table.equals(table)) {
                table = option.table;
                out.append(out.isEmpty() ? "" : "\n").append('[').append(table).append("]\n");
            } else if (comments) {
                out.append('\n');
            }
            if (comments) for (String line : option.comment) out.append("\t# ").append(line).append('\n');
            out.append('\t').append(option.key).append(" = ").append(Toml.write(values.getOrDefault(option.name(), option.fallback))).append('\n');
        }
        return out.toString();
    }
}
