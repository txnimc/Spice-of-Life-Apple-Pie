package com.tarinoita.solsweetpotato.client.gui;

import static com.tarinoita.solsweetpotato.lib.Localization.localized;

import com.tarinoita.solsweetpotato.client.gui.elements.Rectangle;
import com.tarinoita.solsweetpotato.client.gui.elements.UILabel;
import com.tarinoita.solsweetpotato.tracking.benefits.Benefit;
import com.tarinoita.solsweetpotato.tracking.benefits.BenefitInfo;
import com.tarinoita.solsweetpotato.tracking.benefits.EffectBenefit;
import com.tarinoita.solsweetpotato.util.Game;
import com.tarinoita.solsweetpotato.utils.RomanNumber;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.chat.Component;

final class BenefitsPage extends Page {
    private static final int BENEFITS_PER_PAGE = 3;

    private BenefitsPage(Rectangle frame, String header, List<BenefitInfo> benefits, int color) {
        super(frame, header);
        benefits.forEach(info -> add(info, color));
    }

    static List<BenefitsPage> pages(Rectangle frame, String header, List<BenefitInfo> benefits, int color) {
        List<BenefitsPage> pages = new ArrayList<>();
        for (int start = 0; start < benefits.size(); start += BENEFITS_PER_PAGE) {
            pages.add(new BenefitsPage(frame, header, benefits.subList(start, Math.min(start + BENEFITS_PER_PAGE, benefits.size())), color));
        }
        return pages;
    }

    private void add(BenefitInfo info, int color) {
        Benefit benefit = info.benefit();
        UILabel threshold = new UILabel(localized("gui", "food_book.benefits.threshold_label") + ": " + benefit.getThreshold());
        threshold.color = color;
        String kind = benefit.isDetriment() ? "detriments" : "benefits";
        threshold.tooltip = localized("gui", "food_book." + kind + (info.active() ? ".active_tooltip" : ".inactive_tooltip"));

        UILabel name = new UILabel(describe(benefit));
        name.color = FoodBookScreen.LESS_BLACK;

        mainStack.addChild(threshold);
        mainStack.addChild(name);
        mainStack.addChild(makeSeparatorLine());
        updateMainStack();
    }

    private static String describe(Benefit benefit) {
        boolean effect = benefit instanceof EffectBenefit;
        Component name = effect ? Game.effectName(benefit.getName()) : Game.attributeName(benefit.getName());
        if (name == null) return "Invalid: " + benefit.getName();
        double value = benefit.getValue();
        return name.getString() + " " + (effect ? RomanNumber.toRoman((int) value + 1) : (value < 0 ? "-" : "+") + Math.abs(value));
    }
}
