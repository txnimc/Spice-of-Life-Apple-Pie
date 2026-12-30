package com.tarinoita.solsweetpotato.client.gui;

import com.tarinoita.solsweetpotato.client.Draw;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;

final class PageFlipButton extends Button {
    static final int WIDTH = 23;
    static final int HEIGHT = 13;

    private final Direction direction;
    private final Pageable pageable;

    PageFlipButton(int x, int y, Direction direction, Pageable pageable) {
        super(x, y, WIDTH, HEIGHT, Component.translatable(direction.name),
            button -> pageable.switchToPage(pageable.getCurrentPageNumber() + direction.distance), DEFAULT_NARRATION);
        this.direction = direction;
        this.pageable = pageable;
    }

    @Override
    //? if >=26.4 {
    protected void extractContents(GuiGraphicsExtractor graphics) {
    //?} else if >=26.1 {
    /*protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
    *///?} else {
    /*public void renderWidget(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
    *///?}
        Draw.texture(graphics, FoodBookScreen.TEXTURE, getX(), getY(), isHovered() || isFocused() ? WIDTH : 0, direction == Direction.FORWARD ? 192 : 205, WIDTH, HEIGHT, 256);
    }

    void updateState() {
        visible = pageable.isWithinRange(pageable.getCurrentPageNumber() + direction.distance);
    }

    @Override
    public void playDownSound(SoundManager soundManager) {
        soundManager.play(SimpleSoundInstance.forUI(SoundEvents.BOOK_PAGE_TURN, 1.0F, 0.25F));
    }

    enum Direction {
        FORWARD(1, "spectatorMenu.next_page"),
        BACKWARD(-1, "spectatorMenu.previous_page");

        final int distance;
        final String name;

        Direction(int distance, String name) {
            this.distance = distance;
            this.name = name;
        }
    }

    interface Pageable {
        void switchToPage(int pageNumber);

        int getCurrentPageNumber();

        boolean isWithinRange(int pageNumber);
    }
}
