package com.tarinoita.solsweetpotato.client;

import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
//? if >=26.3 {
import net.minecraft.client.gui.GuiPipeline;
//?} else if >=1.21.6 {
/*import net.minecraft.client.renderer.RenderPipelines;
*///?} else {
/*import com.mojang.blaze3d.systems.RenderSystem;
*///?}

/** The drawing calls that differ between game versions. */
public final class Draw {
    private Draw() {
    }

    /** Part of a square texture that is {@code size} pixels wide. */
    public static void texture(GuiGraphicsExtractor graphics, Identifier texture, int x, int y, int u, int v, int width, int height, int size) {
        //? if >=26.3 {
        graphics.blit(GuiPipeline.TEXTURED, texture, x, y, (float) u, (float) v, width, height, size, size);
        //?} else if >=1.21.6 {
        /*graphics.blit(RenderPipelines.GUI_TEXTURED, texture, x, y, (float) u, (float) v, width, height, size, size);
        *///?} else {
        /*RenderSystem.enableBlend();
        graphics.blit(texture, x, y, (float) u, (float) v, width, height, size, size);
        *///?}
    }

    public static void tooltip(GuiGraphicsExtractor graphics, List<Component> lines, int x, int y) {
        //? if >=1.21.6 {
        graphics.setComponentTooltipForNextFrame(Minecraft.getInstance().font, lines, x, y);
        //?} else {
        /*graphics.renderComponentTooltip(Minecraft.getInstance().font, lines, x, y);
        *///?}
    }
}
