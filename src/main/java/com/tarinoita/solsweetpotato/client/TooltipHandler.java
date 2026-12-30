package com.tarinoita.solsweetpotato.client;

import static com.tarinoita.solsweetpotato.lib.Localization.localized;
import static com.tarinoita.solsweetpotato.lib.Localization.localizedComponent;

import com.tarinoita.solsweetpotato.SOLSweetPotatoConfig;
import com.tarinoita.solsweetpotato.item.foodcontainer.FoodContainerItem;
import com.tarinoita.solsweetpotato.tracking.FoodInstance;
import com.tarinoita.solsweetpotato.tracking.FoodList;
import com.tarinoita.solsweetpotato.util.Edible;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public final class TooltipHandler {
    private TooltipHandler() {
    }

    /** What we have to say about a stack, below everything else. */
    public static List<Component> add(ItemStack stack, List<Component> lines) {
        Player player = Minecraft.getInstance().player;
        if (player == null || stack.isEmpty() || lines.isEmpty()) return lines;
        if (stack.getItem() instanceof FoodContainerItem box) {
            List<Component> tooltip = new ArrayList<>(lines);
            addContents(tooltip, box.getContents(stack));
            return tooltip;
        }
        if (!ClientConfig.isFoodTooltipEnabled() || Edible.of(stack, player) == null) return lines;
        List<Component> tooltip = new ArrayList<>(lines);
        if (!SOLSweetPotatoConfig.isAllowed(stack.getItem())) {
            tooltip.add(localizedComponent("tooltip", "disabled").withStyle(ChatFormatting.DARK_GRAY));
        } else {
            FoodInstance food = FoodInstance.of(stack, player);
            int lastEaten = FoodList.CLIENT.getLastEaten(food);
            addDiversityInfoTooltips(tooltip, FoodList.calculateDiversityContribution(food, Math.max(lastEaten, 0)), lastEaten);
        }
        return tooltip;
    }

    /** Since 1.21.5 the game lists them itself. */
    private static void addContents(List<Component> tooltip, List<ItemStack> contents) {
        //? if <1.21.5 {
        /*int line = 1, more = 0;
        for (ItemStack food : contents) {
            if (food.isEmpty()) continue;
            if (line > 5) more++;
            else tooltip.add(line++, Component.empty().append(food.getHoverName()).append(" x" + food.getCount()).withStyle(ChatFormatting.GRAY));
        }
        if (more > 0) tooltip.add(line, Component.translatable("container.shulkerBox.more", more).withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
        *///?}
    }

    /** @param lastEaten how many meals ago, -1 for a food that isn't in the list */
    public static void addDiversityInfoTooltips(List<Component> tooltip, double contribution, int lastEaten) {
        boolean uneaten = lastEaten == -1;
        String label = uneaten ? "food_book.queue.tooltip.uneaten_contribution_label" : "food_book.queue.tooltip.contribution_label";
        tooltip.add(Component.literal(localized("gui", label) + ": " + String.format("%.2f", contribution)).withStyle(uneaten ? ChatFormatting.GRAY : ChatFormatting.GOLD));
        if (uneaten) return;
        String ago = lastEaten == 1 ? "food_book.queue.tooltip.last_eaten_label_singular" : "food_book.queue.tooltip.last_eaten_label";
        tooltip.add(Component.literal(localized("gui", ago, lastEaten)).withStyle(ChatFormatting.GRAY));
    }
}
