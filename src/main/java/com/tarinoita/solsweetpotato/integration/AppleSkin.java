package com.tarinoita.solsweetpotato.integration;

//? if !(neoforge && >=26.2) {
import com.tarinoita.solsweetpotato.item.foodcontainer.FoodContainerItem;
import net.minecraft.world.item.ItemStack;
import squeek.appleskin.api.event.FoodValuesEvent;
//?}
//? if >=1.21 && !(neoforge && >=26.2) {
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.food.FoodProperties;
//?}
//? if <1.21 {
/*import com.tarinoita.solsweetpotato.util.Edible;
import squeek.appleskin.api.food.FoodValues;
*///?}

/** AppleSkin shows for a lunchbox what the food would give that comes out of it. There is no AppleSkin for NeoForge 26.4 yet. */
public final class AppleSkin {
    private AppleSkin() {
    }

    public static void init() {
        //? if fabric {
        FoodValuesEvent.EVENT.register(AppleSkin::onFoodValues);
        //?} else if neoforge && <26.2 {
        /*net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(AppleSkin::onFoodValues);
        *///?} else if forge {
        /*net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener(AppleSkin::onFoodValues);
        *///?}
    }

    //? if !(neoforge && >=26.2) {
    private static void onFoodValues(FoodValuesEvent event) {
        if (event.player == null || !(event.itemStack.getItem() instanceof FoodContainerItem box)) return;
        ItemStack food = box.getBestFood(event.itemStack, event.player);
        if (food.isEmpty()) return;
        //? if >=1.21 {
        FoodProperties values = food.get(DataComponents.FOOD);
        if (values == null) return;
        //? if fabric {
        event.defaultFoodComponent = values;
        event.modifiedFoodComponent = values;
        //?} else {
        /*event.defaultFoodProperties = values;
        event.modifiedFoodProperties = values;
        *///?}
        //?} else {
        /*Edible edible = Edible.of(food, event.player);
        if (edible == null) return;
        FoodValues values = new FoodValues((int) edible.nutrition(), edible.nutrition() == 0 ? 0 : edible.saturation() / edible.nutrition());
        event.defaultFoodValues = values;
        event.modifiedFoodValues = values;
        *///?}
    }
    //?}
}
