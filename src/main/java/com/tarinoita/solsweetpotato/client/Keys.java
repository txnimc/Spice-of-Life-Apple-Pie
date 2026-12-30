package com.tarinoita.solsweetpotato.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.tarinoita.solsweetpotato.SOLSweetPotato;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;

/** A key that opens the food book without having one. Unbound to start with. */
public final class Keys {
    //? if >=1.21.9 {
    public static final KeyMapping OPEN_FOOD_BOOK = new KeyMapping("key.solapplepie.open_food_book", InputConstants.UNKNOWN.getValue(), KeyMapping.Category.INVENTORY);
    //?} else {
    /*public static final KeyMapping OPEN_FOOD_BOOK = new KeyMapping("key.solapplepie.open_food_book", InputConstants.UNKNOWN.getValue(), "key.categories.inventory");
    *///?}

    private Keys() {
    }

    public static void tick() {
        Minecraft minecraft = Minecraft.getInstance();
        while (OPEN_FOOD_BOOK.consumeClick()) {
            if (minecraft.player != null && minecraft.gui.screen() == null) SOLSweetPotato.openFoodBook.run();
        }
    }
}
