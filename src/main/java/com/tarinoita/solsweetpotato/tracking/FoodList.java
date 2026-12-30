package com.tarinoita.solsweetpotato.tracking;

import com.tarinoita.solsweetpotato.SOLSweetPotatoConfig;
import com.tarinoita.solsweetpotato.api.FoodCapability;
import com.tarinoita.solsweetpotato.tracking.benefits.EffectBenefit;
import com.tarinoita.solsweetpotato.util.Edible;
import com.tarinoita.solsweetpotato.util.Nbt;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** What a player has eaten lately. It is part of the player (PlayerMixin) and saved with them. */
public final class FoodList implements FoodCapability {
    /** Where it is in the player's save. */
    public static final String SAVE_KEY = "solapplepie:food";

    private static final String NBT_KEY_FOOD_LIST = "foodList";
    private static final String NBT_KEY_UNIQUE_FOOD = "food";
    private static final String NBT_KEY_LAST_EATEN = "lastEaten";
    private static final String NBT_KEY_INGREDIENTS = "ingredients";
    private static final String NBT_KEY_VALUE = "value";
    private static final String NBT_KEY_FOODS_EATEN = "foodsEaten";
    private static final int MAX_FOODS_EATEN = 1000;

    /** The copy of the player at this computer: their player object is a new one after every respawn. */
    public static final FoodList CLIENT = new FoodList();

    private int foodsEaten = 0;
    // Keys - foods eaten, Values - lastEaten, i.e. # meals ago the food was last eaten
    private final Map<FoodInstance, Integer> uniqueFoods = new HashMap<>();

    /** The effects the player gets for it. */
    public final List<EffectBenefit> activeEffects = new ArrayList<>();
    /** Whether the player's client still has to be told: about the rules, about the foods. */
    public boolean rulesUnsent = true, foodsUnsent = true;
    /** Whether the player got their benefits since they were loaded. */
    public boolean started;

    public static FoodList get(Player player) {
        return player.level().isClientSide() ? CLIENT : ((FoodHolder) player).solapplepie$foodList();
    }

    @Override
    public CompoundTag serializeNBT() {
        CompoundTag tag = new CompoundTag();
        ListTag list = new ListTag();
        uniqueFoods.forEach((food, lastEaten) -> {
            CompoundTag entry = new CompoundTag();
            entry.putString(NBT_KEY_UNIQUE_FOOD, food.encode());
            entry.putFloat(NBT_KEY_LAST_EATEN, lastEaten);
            if (!food.ingredients.isEmpty()) {
                entry.putString(NBT_KEY_INGREDIENTS, food.ingredients);
                entry.putFloat(NBT_KEY_VALUE, (float) food.value);
            }
            list.add(entry);
        });
        tag.put(NBT_KEY_FOOD_LIST, list);
        tag.putInt(NBT_KEY_FOODS_EATEN, foodsEaten);
        return tag;
    }

    @Override
    public void deserializeNBT(CompoundTag tag) {
        uniqueFoods.clear();
        for (CompoundTag entry : Nbt.getCompounds(tag, NBT_KEY_FOOD_LIST)) {
            FoodInstance food = FoodInstance.decode(Nbt.getString(entry, NBT_KEY_UNIQUE_FOOD));
            if (food == null) continue;
            String ingredients = Nbt.getString(entry, NBT_KEY_INGREDIENTS);
            if (!ingredients.isEmpty()) food = new FoodInstance(food.item, ingredients, Nbt.getFloat(entry, NBT_KEY_VALUE));
            uniqueFoods.put(food, Math.round(Nbt.getFloat(entry, NBT_KEY_LAST_EATEN)));
        }
        foodsEaten = Nbt.getInt(tag, NBT_KEY_FOODS_EATEN);
    }

    public void addFood(Item food) {
        addFood(new FoodInstance(food));
    }

    public void addFood(FoodInstance food) {
        boolean counts = SOLSweetPotatoConfig.shouldCount(food.item);
        if (!counts && !SOLSweetPotatoConfig.shouldForbiddenCount()) return;
        if (foodsEaten < MAX_FOODS_EATEN) foodsEaten++;
        uniqueFoods.replaceAll((eaten, lastEaten) -> lastEaten + 1);
        uniqueFoods.values().removeIf(lastEaten -> lastEaten >= SOLSweetPotatoConfig.size());
        if (!counts) return;
        // out first: the new one may be worth something else
        uniqueFoods.remove(food);
        uniqueFoods.put(food, 0);
    }

    /** @return the change in food diversity from eating the food. */
    public double simulateFoodAdd(Item food) {
        return simulateFoodAdd(new FoodInstance(food));
    }

    public double simulateFoodAdd(FoodInstance food) {
        boolean counts = SOLSweetPotatoConfig.shouldCount(food.item);
        if (!counts && !SOLSweetPotatoConfig.shouldForbiddenCount()) return 0;
        double change = counts ? calculateDiversityContribution(food, 0) : 0;
        for (Map.Entry<FoodInstance, Integer> entry : uniqueFoods.entrySet()) {
            int lastEaten = entry.getValue() + 1;
            change -= calculateDiversityContribution(entry.getKey(), entry.getValue());
            boolean replaced = counts && entry.getKey().equals(food);
            if (!replaced && lastEaten < SOLSweetPotatoConfig.size()) change += calculateDiversityContribution(entry.getKey(), lastEaten);
        }
        return change;
    }

    @Override
    public double foodDiversity() {
        return foodDiversity(uniqueFoods.entrySet());
    }

    public static double foodDiversity(Set<Map.Entry<FoodInstance, Integer>> foodData) {
        double diversity = 0;
        for (Map.Entry<FoodInstance, Integer> entry : foodData) diversity += calculateDiversityContribution(entry.getKey(), entry.getValue());
        return diversity;
    }

    public static double calculateDiversityContribution(FoodInstance food, int lastEaten) {
        return calculateTimePenalty(lastEaten) * getComplexity(food);
    }

    private static double calculateTimePenalty(int lastEaten) {
        int size = SOLSweetPotatoConfig.size();
        int startDecay = SOLSweetPotatoConfig.startDecay();
        int endDecay = SOLSweetPotatoConfig.endDecay();
        double minContribution = SOLSweetPotatoConfig.minContribution();
        if (startDecay > endDecay || endDecay > size) return 0;
        if (lastEaten <= startDecay) return 1;
        if (lastEaten > endDecay) return minContribution;
        double slope = (1 - minContribution) / (startDecay - endDecay);
        return slope * (lastEaten - startDecay) + 1;
    }

    public static double getComplexity(FoodInstance food) {
        Double configured = SOLSweetPotatoConfig.getComplexity(food.item);
        if (configured != null) return configured;
        double value = food.value;
        if (food.ingredients.isEmpty()) {
            Edible edible = Edible.of(new ItemStack(food.item), null);
            if (edible == null) return SOLSweetPotatoConfig.defaultContribution();
            value = edible.value();
        }
        if (value < 5) return value * SOLSweetPotatoConfig.defaultContribution() / 5;
        return SOLSweetPotatoConfig.defaultContribution() * 4 * Math.log10(value - 4) + 1;
    }

    public Set<Map.Entry<FoodInstance, Integer>> getData() {
        return uniqueFoods.entrySet();
    }

    /** How many meals ago; -1 when it isn't in the list. */
    public int getLastEaten(Item food) {
        return getLastEaten(new FoodInstance(food));
    }

    public int getLastEaten(FoodInstance food) {
        return uniqueFoods.getOrDefault(food, -1);
    }

    @Override
    public boolean hasEaten(Item food) {
        return uniqueFoods.containsKey(new FoodInstance(food));
    }

    public void clearFood() {
        uniqueFoods.clear();
    }

    public Set<FoodInstance> getEatenFoods() {
        return uniqueFoods.keySet();
    }

    public int getFoodsEaten() {
        return foodsEaten;
    }

    public void resetFoodsEaten() {
        foodsEaten = 0;
    }
}
