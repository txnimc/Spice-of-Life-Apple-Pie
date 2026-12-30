package com.tarinoita.solsweetpotato.client.gui.elements;

import net.minecraft.client.gui.GuiGraphicsExtractor;

public class UILabel extends UIElement {
    public String text = "";
    public TextAlignment alignment = TextAlignment.CENTER;
    public int color = 0xFF000000;

    /** sets frame to text size */
    public UILabel(String text) {
        this(new Rectangle(fontRenderer.width(text) - 1, 7), text);
    }

    public UILabel(Rectangle frame, String text) {
        super(frame);
        this.text = text;
    }

    public UILabel(Rectangle frame) {
        super(frame);
    }

    @Override
    protected void render(GuiGraphicsExtractor graphics) {
        super.render(graphics);

        int textWidth = fontRenderer.width(text) - 1;
        int x = frame.x + (frame.width - textWidth) * alignment.ordinal / 2;
        int y = frame.y + (frame.height - 7) / 2;
        graphics.text(fontRenderer, text, x, y, color, false);
    }

    enum TextAlignment {
        LEFT(0), CENTER(1), RIGHT(2);

        final int ordinal;

        TextAlignment(int ordinal) {
            this.ordinal = ordinal;
        }
    }
}
