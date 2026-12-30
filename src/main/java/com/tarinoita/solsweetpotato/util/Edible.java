package com.tarinoita.solsweetpotato.util;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
//? if >=1.21 {
import net.minecraft.core.component.DataComponents;
//?}

/**
 * The game's food values of a stack, whichever version it is.
 *
 * @param saturation nutrition times the food's saturation modifier, half of what it fills up
 */
public record Edible(float nutrition, float saturation) {
    /** Null when it isn't food. */
    public static @Nullable Edible of(ItemStack stack, @Nullable Player player) {
        //? if >=1.21.2 {
        // a bucket of fish has food values too, for the animals that take it
        var food = stack.has(DataComponents.CONSUMABLE) ? stack.get(DataComponents.FOOD) : null;
        //?} else if fabric && >=1.21 {
        /*var food = stack.get(DataComponents.FOOD);
        *///?} else if fabric {
        /*var food = stack.getItem().getFoodProperties();
        *///?} else {
        /*var food = stack.getFoodProperties(player);
        *///?}
        if (food == null) return null;
        //? if >=1.21 {
        return new Edible(food.nutrition(), food.saturation() / 2);
        //?} else {
        /*return new Edible(food.getNutrition(), food.getNutrition() * food.getSaturationModifier());
        *///?}
    }

    /** What the food is worth when it comes to diversity. */
    public double value() {
        return (nutrition + saturation) / 2;
    }
}
