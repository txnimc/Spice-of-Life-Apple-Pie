package com.tarinoita.solsweetpotato.client.gui.elements;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.item.ItemStack;

import java.util.List;


public class UIItemStack extends UIElement {
    public static final int size = 16;

    public ItemStack itemStack;

    public UIItemStack(ItemStack itemStack) {
        super(new Rectangle(size, size));

        this.itemStack = itemStack;
    }

    @Override
    protected void render(GuiGraphicsExtractor graphics) {
        super.render(graphics);

        graphics.item(
            itemStack,
            frame.x + (frame.width - size) / 2,
            frame.y + (frame.height - size) / 2
        );
    }

    @Override
    protected boolean hasTooltip() {
        return true;
    }

    @Override
    protected void renderTooltip(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        renderTooltip(graphics, List.of(itemStack.getHoverName()), mouseX, mouseY);
    }
}
