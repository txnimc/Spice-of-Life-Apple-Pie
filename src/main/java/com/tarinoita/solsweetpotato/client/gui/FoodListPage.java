package com.tarinoita.solsweetpotato.client.gui;

import static com.tarinoita.solsweetpotato.lib.Localization.localized;

import com.tarinoita.solsweetpotato.client.gui.elements.Rectangle;
import com.tarinoita.solsweetpotato.client.gui.elements.UIFoodQueueItem;
import com.tarinoita.solsweetpotato.client.gui.elements.UIItemStack;
import com.tarinoita.solsweetpotato.tracking.FoodInstance;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

final class FoodListPage extends Page {
    private static final int ITEMS_PER_ROW = 5;
    private static final int ROWS_PER_PAGE = 6;
    private static final int ITEMS_PER_PAGE = ITEMS_PER_ROW * ROWS_PER_PAGE;
    private static final int ITEM_SPACING = UIItemStack.size + 4;

    private FoodListPage(Rectangle frame, String header, List<Map.Entry<FoodInstance, Integer>> foods) {
        super(frame, header);
        setHeaderTooltip(localized("gui", "food_book.queue.food_queue_tooltip"));
        int minX = (1 - ITEMS_PER_ROW) * ITEM_SPACING / 2;
        int minY = (1 - ROWS_PER_PAGE) * ITEM_SPACING / 2 - 4;
        for (int i = 0; i < foods.size(); i++) {
            UIItemStack view = new UIFoodQueueItem(foods.get(i).getKey(), foods.get(i).getValue());
            view.setCenterX(getCenterX() + minX + ITEM_SPACING * (i % ITEMS_PER_ROW));
            view.setCenterY(getCenterY() + minY + ITEM_SPACING * (i / ITEMS_PER_ROW));
            children.add(view);
        }
    }

    static List<Page> pages(Rectangle frame, String header, List<Map.Entry<FoodInstance, Integer>> foods) {
        List<Page> pages = new ArrayList<>();
        for (int start = 0; start < foods.size(); start += ITEMS_PER_PAGE) {
            pages.add(new FoodListPage(frame, header, foods.subList(start, Math.min(start + ITEMS_PER_PAGE, foods.size()))));
        }
        return pages;
    }
}
