package com.tarinoita.solsweetpotato;

import com.tarinoita.solsweetpotato.tracking.benefits.Benefit;
import com.tarinoita.solsweetpotato.util.Options;
import com.tarinoita.solsweetpotato.util.Toml;
import com.tarinoita.solsweetpotato.utils.BenefitsParser;
import com.tarinoita.solsweetpotato.utils.ComplexityParser;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;

/**
 * The rules: what the server's config file says, solapplepie-server.toml. The server reads it ({@link ConfigHandler})
 * and sends it to its players, so both sides calculate with the same numbers.
 */
public final class SOLSweetPotatoConfig {
    /** The names and the layout are those of the file Forge made up to version 2.3, so old files keep working. */
    public static final Options OPTIONS = new Options()
        .add("Benefits", "thresholds", List.of(2.0, 5.0, 7.0, 10.0, 15.0, 20.0, 25.0, 30.0, 35.0, 40.0, 45.0, 50.0, 60.0, 70.0, 80.0, 90.0, 100.0),
            "A list of diversity value thresholds, in ascending order. When the player's food diversity reaches a threshold,",
            "they will get the benefits associated with that threshold.")
        .add("Benefits", "benefitsUnparsed", List.of(
            "effect,speed,0",
            "attribute,generic.max_health,1",
            "attribute,generic.max_health,1;effect,haste,0",
            "attribute,generic.max_health,1;effect,strength,0",
            "attribute,generic.max_health,1;attribute,generic.armor_toughness,2",
            "attribute,generic.max_health,1;effect,regeneration,0",
            "attribute,generic.max_health,1;effect,speed,1",
            "attribute,generic.max_health,1;effect,strength,0",
            "attribute,generic.max_health,1;effect,luck,0",
            "attribute,generic.max_health,1;attribute,generic.knockback_resistance,1",
            "attribute,generic.max_health,1;attribute,generic.movement_speed,0.01",
            "attribute,generic.max_health,1;attribute,generic.armor_toughness,2",
            "attribute,generic.max_health,1;effect,haste,1",
            "attribute,generic.max_health,1;effect,strength,1",
            "attribute,generic.max_health,1;attribute,generic.armor_toughness,2",
            "attribute,generic.max_health,1;effect,strength,2",
            "attribute,generic.max_health,1;effect,luck,1"),
            "Define custom benefits here. Each entry in the list corresponds to a benefit that will be obtained",
            "at the corresponding diversity threshold defined in the list above. For example, the first entry in",
            "this list will be applied when the player's food diversity reaches the number in the first entry in",
            "the threshold list above.",
            "A benefit can also be marked as a detriment. In that case, its activation is reversed.",
            "A detriment is applied while the player has less diversity than the threshold,",
            "and will be removed when the threshold is reached.",
            "Each benefit is a string with the following form: [+/-][type],[registry name],[value] (without the brackets)",
            "A leading plus (or the lack of a symbol) denotes a benefit, while a minus denotes a detriment.",
            "The type can either be 'attribute' for attribute modifiers or 'effect' for potion effects",
            "Registry names for common vanilla attributes are",
            "generic.max_health, generic.knockback_resistance, generic.movement_speed, generic.luck,",
            "generic.attack_damage, generic.attack_speed, generic.armor, generic.armor_toughness",
            "(since Minecraft 1.21.2 without the generic., but the old names keep working here)",
            "The value of attributes is the numerical number that will be added to that attribute",
            "Use a negative number for subtraction. Multiplicative modifiers are not supported.",
            "For potion effects, the value is an integer and is the potion effect amplifier. Note",
            "that the amplifier is 0 indexed, so minecraft:strength,1 corresponds to Strength II",
            "",
            "To add multiple benefits to the same threshold, separate them by a semicolon ';'",
            "Make sure that you have NO SPACES!",
            "As an example, 'attribute,generic.max_health,2;effect,strength,1' will give both +2 max hp",
            "and Strength II at the corresponding threshold.",
            "'attribute,generic.attack_damage,1;-effect,slowness,0' will give +1 attack damage at the corresponding threshold",
            "and Slowness I below the corresponding threshold.")
        .add("Benefits", "minFoodsToActivate", 0, 0, 1000,
            "The minimum number of foods a player needs to eat before any benefits are applied.")
        .add("Filtering", "blacklist", List.of(),
            "Foods in this list won't contribute to food diversity. A * stands for anything, such as examplemod:*_pie")
        .add("Filtering", "whitelist", List.of(),
            "When this list contains anything, the blacklist is ignored and instead only foods from here count.")
        .add("Filtering", "lunchboxBlacklist", List.of(),
            "Foods in this list can't be put into the lunchbag and the lunchboxes. Like above, a * stands for anything.")
        .add("Miscellaneous", "resetOnDeath", false,
            "Whether or not to reset food diversity on death, effectively losing all benefits.")
        .add("Miscellaneous", "limitProgressionToSurvival", false,
            "If true, eating foods outside of survival mode (e.g. creative/adventure) is not tracked.")
        .add("Miscellaneous", "queueSize", 32, 1, 1000,
            "How many foods should be tracked. I.e., how many food items eaten in the past should count toward food diversity.",
            "Note that the larger this is, the higher your potential diversity value can be, so keep this mind",
            "if you are defining custom thresholds/benefits above.",
            "!!!If you update queueSize, and leave the other advanced options unchanged,",
            "make sure you change endDecay (below) to match queueSize, or else nothing will change!!!")
        .add("Advanced", "minContribution", 0.0, 0.0, 1.0,
            "These config options all affect the technical details of how diversity is calculated.",
            "Please look at the explanation on the wiki on the github to see how these values work.",
            "",
            "Lowest possible diversity contribution a food can give. This is a multiplier, not an",
            "absolute value!")
        .add("Advanced", "defaultContribution", 1.0, 0.0, 100.0,
            "The default diversity value when you eat a food. There is little reason to ever change this.")
        .add("Advanced", "endDecay", 32, 0, 1000,
            "How many meals in the past should the diversity penalty stop from.",
            "**Needs to be less than queueSize and greater than startDecay!!!**",
            "Note that if you update queueSize, to retain the default behavior, you need to also",
            "set endDecay equal to the queueSize")
        .add("Advanced", "startDecay", 0, 0, 1000,
            "How many meals in the past should the diversity time penalty start to apply.",
            "**Needs to be less than queueSize and less than or equal to endDecay!!!**")
        .add("Advanced", "shouldForbiddenCount", true,
            "Whether blacklisted foods should still take a spot in the queue, even if they don't contribute any diversity.")
        .add("Complexity", "complexityUnparsed", List.of(
            "minecraft:cooked_porkchop,2",
            "minecraft:cooked_beef,2",
            "minecraft:golden_carrot,2",
            "minecraft:golden_apple,4",
            "minecraft:enchanted_golden_apple,10",
            "largemeals:sweet_berry_custard,5",
            "largemeals:pufferfish_broth,5",
            "largemeals:mushroom_pot_pie,5",
            "largemeals:hearty_lunch,6",
            "farmersrespite:green_tea,3",
            "farmersrespite:yellow_tea,3",
            "farmersrespite:coffee,3",
            "farmersrespite:black_tea,3",
            "farmersrespite:rose_hip_tea,3",
            "farmersrespite:dandelion_tea,3",
            "farmersrespite:rose_hip_pie_slice,4",
            "farmersrespite:coffee_cake_slice,4",
            "farmersrespite:blazing_chili,5",
            "farmersdelight:cake_slice,4",
            "farmersdelight:chocolate_pie_slice,4",
            "farmersdelight:apple_pie_slice,4",
            "farmersdelight:sweet_berry_cheesecake_slice,4"),
            "Define custom complexity values for individual foods here.",
            "The complexity value of a food is how much diversity points it gives.",
            "The value of foods not defined here depends on how filling they are, multiplied by defaultContribution.",
            "Each entry in the list should be a string defining one food, and the format is [registry name],[value]",
            "Entries for foods of mods that aren't installed are ignored.",
            "Note that tags are NOT currently supported.");

    private static volatile SOLSweetPotatoConfig current = new SOLSweetPotatoConfig(OPTIONS.read(Map.of(), new ArrayList<>()), new ArrayList<>());

    private final Map<String, Object> values;
    private final List<Double> thresholds;
    private final List<List<Benefit>> benefits;
    private final Map<Item, Double> complexity;
    private final Pattern blacklist, whitelist, lunchboxBlacklist;
    private final int size, startDecay, endDecay, minFoods;
    private final double minContribution, defaultContribution;

    /** @param problems gets what is wrong with the values */
    SOLSweetPotatoConfig(Map<String, Object> values, List<String> problems) {
        this.values = values;
        thresholds = list("Benefits.thresholds");
        benefits = BenefitsParser.parse(list("Benefits.benefitsUnparsed"), thresholds, problems);
        complexity = ComplexityParser.parse(list("Complexity.complexityUnparsed"), problems);
        blacklist = pattern(list("Filtering.blacklist"));
        whitelist = pattern(list("Filtering.whitelist"));
        lunchboxBlacklist = pattern(list("Filtering.lunchboxBlacklist"));
        size = (Integer) values.get("Miscellaneous.queueSize");
        startDecay = (Integer) values.get("Advanced.startDecay");
        endDecay = (Integer) values.get("Advanced.endDecay");
        minFoods = (Integer) values.get("Benefits.minFoodsToActivate");
        minContribution = (Double) values.get("Advanced.minContribution");
        defaultContribution = (Double) values.get("Advanced.defaultContribution");
        if (startDecay > endDecay || endDecay > size) problems.add("startDecay, endDecay and queueSize have to be in ascending order: no food counts now");
    }

    @SuppressWarnings("unchecked")
    private <T> List<T> list(String name) {
        return (List<T>) values.get(name);
    }

    public static SOLSweetPotatoConfig get() {
        return current;
    }

    static void set(SOLSweetPotatoConfig config) {
        current = config;
    }

    /** What the clients need to know. */
    public static String forClients() {
        return OPTIONS.write(current.values, false);
    }

    public static void acceptFromServer(String text) {
        try {
            current = new SOLSweetPotatoConfig(OPTIONS.read(Toml.parse(text), new ArrayList<>()), new ArrayList<>());
        } catch (Toml.ParseException e) {
            SOLSweetPotato.LOGGER.error("Can't read the server's config", e);
        }
    }

    public static List<Double> getThresholds() {
        return current.thresholds;
    }

    /** The benefits of each threshold. */
    public static List<List<Benefit>> getBenefits() {
        return current.benefits;
    }

    /** Null when the config has no value for it. */
    public static Double getComplexity(Item food) {
        return current.complexity.get(food);
    }

    public static boolean shouldResetOnDeath() {
        return (Boolean) current.values.get("Miscellaneous.resetOnDeath");
    }

    public static boolean limitProgressionToSurvival() {
        return (Boolean) current.values.get("Miscellaneous.limitProgressionToSurvival");
    }

    public static boolean shouldForbiddenCount() {
        return (Boolean) current.values.get("Advanced.shouldForbiddenCount");
    }

    public static int size() {
        return current.size;
    }

    public static int endDecay() {
        return current.endDecay;
    }

    public static int startDecay() {
        return current.startDecay;
    }

    public static double minContribution() {
        return current.minContribution;
    }

    public static double defaultContribution() {
        return current.defaultContribution;
    }

    public static int minFoodsToActivate() {
        return current.minFoods;
    }

    /** Whether eating it does anything for the diversity. */
    public static boolean isAllowed(Item food) {
        SOLSweetPotatoConfig config = current;
        return config.whitelist != null ? matches(config.whitelist, food) : !matches(config.blacklist, food);
    }

    public static boolean shouldCount(Item food) {
        return isAllowed(food);
    }

    public static boolean isAllowedInLunchbox(Item food) {
        return !matches(current.lunchboxBlacklist, food);
    }

    private static boolean matches(Pattern pattern, Item food) {
        return pattern != null && pattern.matcher(BuiltInRegistries.ITEM.getKey(food).toString()).matches();
    }

    /** Null for an empty list. */
    static Pattern pattern(List<String> globs) {
        if (globs.isEmpty()) return null;
        StringBuilder pattern = new StringBuilder();
        for (String glob : globs) {
            if (!pattern.isEmpty()) pattern.append('|');
            pattern.append(Pattern.quote(glob.trim()).replace("*", "\\E.*\\Q"));
        }
        return Pattern.compile(pattern.toString());
    }
}
