package com.tarinoita.solsweetpotato.client.gui.elements;

import net.minecraft.client.gui.GuiGraphicsExtractor;

public class UIBox extends UIElement {
    public static UIBox horizontalLine(int minX, int maxX, int y, int color) {
        return new UIBox(new Rectangle(minX, y, maxX + 1 - minX, 1), color);
    }

    public static UIBox verticalLine(int x, int minY, int maxY, int color) {
        return new UIBox(new Rectangle(x, minY, 1, maxY + 1 - minY), color);
    }

    public int color;

    public UIBox(Rectangle frame, int color) {
        super(frame);

        this.color = color;
    }

    @Override
    protected void render(GuiGraphicsExtractor graphics) {
        super.render(graphics);

        graphics.fill(frame.x, frame.y, frame.x + frame.width, frame.y + frame.height, color);
    }
}
