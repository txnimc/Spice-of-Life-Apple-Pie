/**
 * Much of the following code was adapted from Cyclic's storage bag code.
 * Copyright for portions of the code are held by Samson Basset (Lothrazar)
 * as part of Cyclic, under the MIT license.
 */
package com.tarinoita.solsweetpotato.client;

import com.tarinoita.solsweetpotato.SOLSweetPotato;
import com.tarinoita.solsweetpotato.item.foodcontainer.FoodContainer;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
//? if >=26.4 {
import net.minecraft.client.gui.screens.MenuScreens;
//?}

public final class FoodContainerScreen extends AbstractContainerScreen<FoodContainer> {
    private static final Identifier BACKGROUND = SOLSweetPotato.resourceLocation("textures/gui/inventory.png");
    private static final Identifier SLOT = SOLSweetPotato.resourceLocation("textures/gui/slot.png");

    public FoodContainerScreen(FoodContainer menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    //? if >=26.4 {
    /** A new object each time: the registry of screens refuses the same one twice, which a method reference would be. */
    public static MenuScreens.ScreenConstructor<FoodContainer, FoodContainerScreen> constructor() {
        return new MenuScreens.ScreenConstructor<>() {
            @Override
            public FoodContainerScreen create(FoodContainer menu, Inventory inventory, Component title) {
                return new FoodContainerScreen(menu, inventory, title);
            }
        };
    }
    //?}

    //? if >=26.4 {
    @Override
    public void extractBackground(GuiGraphicsExtractor graphics) {
        super.extractBackground(graphics);
        drawBox(graphics);
    }
    //?} else if >=26.1 {
    /*@Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        drawBox(graphics);
    }
    *///?} else {
    /*@Override
    public void render(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        //? if <1.21 {
        /^renderBackground(graphics);
        ^///?}
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
    }

    @Override
    protected void renderBg(GuiGraphicsExtractor graphics, float partialTick, int mouseX, int mouseY) {
        drawBox(graphics);
    }
    *///?}

    private void drawBox(GuiGraphicsExtractor graphics) {
        Draw.texture(graphics, BACKGROUND, leftPos, topPos, 0, 0, imageWidth, imageHeight, 256);
        for (int i = 0; i < menu.nslots; i++) Draw.texture(graphics, SLOT, leftPos + menu.slotX(i) - 1, topPos + menu.slotY(i) - 1, 0, 0, 18, 18, 18);
    }
}
