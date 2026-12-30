package com.tarinoita.solsweetpotato.client.gui.elements;

import com.tarinoita.solsweetpotato.client.TooltipHandler;
import com.tarinoita.solsweetpotato.tracking.FoodInstance;
import com.tarinoita.solsweetpotato.tracking.FoodList;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

/** A food in the food list. Its tooltip says what it contributes to the food diversity. */
public final class UIFoodQueueItem extends UIItemStack {
    private final FoodInstance food;
    private final int lastEaten;

    public UIFoodQueueItem(FoodInstance food, int lastEaten) {
        super(new ItemStack(food.item));
        this.food = food;
        this.lastEaten = lastEaten;
    }

    @Override
    protected void renderTooltip(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        List<Component> tooltip = new ArrayList<>();
        //? if >=1.21 {
        tooltip.add(Component.empty().append(itemStack.getHoverName()).withStyle(itemStack.getRarity().color()));
        //?} else {
        /*tooltip.add(Component.empty().append(itemStack.getHoverName()).withStyle(itemStack.getRarity().color));
        *///?}
        if (!food.ingredients.isEmpty()) {
            MutableComponent ingredients = Component.empty();
            for (String id : food.ingredients.split(",")) {
                Identifier item = Identifier.tryParse(id);
                if (item == null) continue;
                if (!ingredients.getSiblings().isEmpty()) ingredients.append(", ");
                ingredients.append(BuiltInRegistries.ITEM.getOptional(item).map(found -> new ItemStack(found).getHoverName()).orElse(Component.literal(id)));
            }
            tooltip.add(ingredients.withStyle(ChatFormatting.GRAY));
        }
        tooltip.add(Component.empty());
        TooltipHandler.addDiversityInfoTooltips(tooltip, FoodList.calculateDiversityContribution(food, lastEaten), lastEaten);
        renderTooltip(graphics, tooltip, mouseX, mouseY);
    }
}
