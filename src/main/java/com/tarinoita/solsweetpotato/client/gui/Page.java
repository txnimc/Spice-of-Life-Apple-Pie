package com.tarinoita.solsweetpotato.client.gui;

import com.tarinoita.solsweetpotato.client.gui.elements.*;

import static com.tarinoita.solsweetpotato.lib.Localization.localized;

abstract class Page extends UIElement {
    final UIStack mainStack;
    final int spacing = 6;
    final UILabel headerLabel;

    Page(Rectangle frame, String header) {
        super(frame);

        mainStack = new UIStack();
        mainStack.axis = UIStack.Axis.VERTICAL;
        mainStack.spacing = spacing;

        headerLabel = new UILabel(header);
        mainStack.addChild(headerLabel);

        mainStack.addChild(makeSeparatorLine());

        children.add(mainStack);
        updateMainStack();
    }

    public void setHeaderTooltip(String tooltip) {
        headerLabel.tooltip = tooltip;
    }

    void updateMainStack() {
        mainStack.setCenterX(getCenterX());
        mainStack.setMinY(getMinY() + 17);
        mainStack.updateFrames();
    }


    UIElement makeSeparatorLine() {
        return UIBox.horizontalLine(0, getWidth() / 2, 0, FoodBookScreen.LEAST_BLACK);
    }

    UIImage icon(UIImage.Image image) {
        UIImage icon = new UIImage(image);
        icon.setWidth(11);
        icon.setHeight(11);
        return icon;
    }

    UIElement statWithIcon(UIImage icon, String value, String name) {
        UIStack valueStack = new UIStack();
        valueStack.axis = UIStack.Axis.HORIZONTAL;
        valueStack.spacing = 3;

        valueStack.addChild(icon);
        valueStack.addChild(new UILabel(value));

        UIStack fullStack = new UIStack();
        fullStack.axis = UIStack.Axis.VERTICAL;
        fullStack.spacing = 2;

        fullStack.addChild(valueStack);
        UILabel nameLabel = new UILabel(name);
        nameLabel.color = FoodBookScreen.LESS_BLACK;
        fullStack.addChild(nameLabel);

        return fullStack;
    }
}
