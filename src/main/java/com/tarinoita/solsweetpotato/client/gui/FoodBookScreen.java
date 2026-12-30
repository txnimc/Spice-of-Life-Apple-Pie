package com.tarinoita.solsweetpotato.client.gui;

import static com.tarinoita.solsweetpotato.lib.Localization.localized;

import com.tarinoita.solsweetpotato.SOLSweetPotato;
import com.tarinoita.solsweetpotato.client.ClientConfig;
import com.tarinoita.solsweetpotato.client.gui.elements.Rectangle;
import com.tarinoita.solsweetpotato.client.gui.elements.UIElement;
import com.tarinoita.solsweetpotato.client.gui.elements.UIImage;
import com.tarinoita.solsweetpotato.client.gui.elements.UILabel;
import com.tarinoita.solsweetpotato.tracking.FoodInstance;
import com.tarinoita.solsweetpotato.tracking.FoodList;
import com.tarinoita.solsweetpotato.tracking.benefits.BenefitInfo;
import com.tarinoita.solsweetpotato.tracking.benefits.BenefitsHandler;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

/** The food book: the diversity, what was eaten, and the benefits. */
public final class FoodBookScreen extends Screen implements PageFlipButton.Pageable {
    static final Identifier TEXTURE = SOLSweetPotato.resourceLocation("textures/gui/food_book.png");
    private static final UIImage.Image BOOK = new UIImage.Image(TEXTURE, new Rectangle(0, 0, 186, 192));
    static final UIImage.Image CARROT = new UIImage.Image(TEXTURE, new Rectangle(0, 240, 16, 16));

    static final int LESS_BLACK = 0x80000000;
    static final int LEAST_BLACK = 0x40000000;
    static final int GOOD_GREEN = 0xFF1D681D;
    static final int BAD_RED = 0xFF681D1D;

    private final List<UIElement> elements = new ArrayList<>();
    private final List<Page> pages = new ArrayList<>();
    private UIImage background;
    private UILabel pageNumberLabel;
    private PageFlipButton nextPageButton;
    private PageFlipButton prevPageButton;
    private int currentPageNumber = 0;

    public static void open() {
        Minecraft.getInstance().gui.setScreen(new FoodBookScreen());
    }

    public FoodBookScreen() {
        super(Component.translatable("item.solapplepie.food_book"));
    }

    @Override
    protected void init() {
        background = new UIImage(BOOK);
        background.setCenterX(width / 2);
        background.setCenterY(height / 2);

        elements.clear();
        pageNumberLabel = new UILabel("1");
        pageNumberLabel.setCenterX(background.getCenterX());
        pageNumberLabel.setMinY(background.getMinY() + 156);
        elements.add(pageNumberLabel);

        initPages();

        int spacing = 50;
        prevPageButton = addRenderableWidget(new PageFlipButton(background.getCenterX() - spacing / 2 - PageFlipButton.WIDTH,
            background.getMinY() + 152, PageFlipButton.Direction.BACKWARD, this));
        nextPageButton = addRenderableWidget(new PageFlipButton(background.getCenterX() + spacing / 2,
            background.getMinY() + 152, PageFlipButton.Direction.FORWARD, this));
        // after a change of the window's size, too
        switchToPage(Math.min(currentPageNumber, pages.size() - 1));
    }

    private void initPages() {
        pages.clear();
        FoodList foodList = FoodList.CLIENT;
        double foodDiversity = foodList.foodDiversity();
        pages.add(new DiversityPage(foodDiversity, foodList.getFoodsEaten(), background.frame));

        List<Map.Entry<FoodInstance, Integer>> foods = new ArrayList<>();
        foodList.getData().forEach(entry -> foods.add(Map.entry(entry.getKey(), entry.getValue())));
        foods.sort(Map.Entry.comparingByValue());
        pages.addAll(FoodListPage.pages(background.frame, header("food_queue_label"), foods));

        List<BenefitInfo> benefits = BenefitsHandler.getBenefitInfo(foodDiversity, foodList.getFoodsEaten());
        addPages("active_detriments_header", benefits, true, true, BAD_RED);
        addPages("active_benefits_header", benefits, true, false, GOOD_GREEN);
        if (ClientConfig.shouldShowInactiveBenefits()) {
            addPages("inactive_detriments_header", benefits, false, true, GOOD_GREEN);
            addPages("inactive_benefits_header", benefits, false, false, BAD_RED);
        }
    }

    private void addPages(String header, List<BenefitInfo> benefits, boolean active, boolean detriment, int color) {
        List<BenefitInfo> chosen = benefits.stream().filter(info -> info.active() == active && info.benefit().isDetriment() == detriment).toList();
        pages.addAll(BenefitsPage.pages(background.frame, header(header), chosen, color));
    }

    private static String header(String path) {
        return localized("gui", "food_book." + path);
    }

    //? if >=26.4 {
    @Override
    public void extractBackground(GuiGraphicsExtractor graphics) {
        super.extractBackground(graphics);
        drawBook(graphics);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        drawPage(graphics, graphics.mouseX(), graphics.mouseY());
    }
    //?} else if >=26.1 {
    /*@Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        drawBook(graphics);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        drawPage(graphics, mouseX, mouseY);
    }
    *///?} else {
    /*@Override
    public void render(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        //? if <1.21 {
        /^renderBackground(graphics);
        ^///?}
        super.render(graphics, mouseX, mouseY, partialTick);
        drawPage(graphics, mouseX, mouseY);
    }

    //? if >=1.21 {
    @Override
    public void renderBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.renderBackground(graphics, mouseX, mouseY, partialTick);
        drawBook(graphics);
    }
    //?} else {
    /^@Override
    public void renderBackground(GuiGraphicsExtractor graphics) {
        super.renderBackground(graphics);
        drawBook(graphics);
    }
    ^///?}
    *///?}

    private void drawBook(GuiGraphicsExtractor graphics) {
        UIElement.render(graphics, background, -1, -1);
    }

    private void drawPage(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        UIElement.render(graphics, elements, mouseX, mouseY);
        UIElement.render(graphics, pages.get(currentPageNumber), mouseX, mouseY);
    }

    @Override
    public boolean isPauseScreen() {
        return true;
    }

    @Override
    public void switchToPage(int pageNumber) {
        if (!isWithinRange(pageNumber)) return;
        currentPageNumber = pageNumber;
        prevPageButton.updateState();
        nextPageButton.updateState();
        pageNumberLabel.text = String.valueOf(currentPageNumber + 1);
    }

    @Override
    public int getCurrentPageNumber() {
        return currentPageNumber;
    }

    @Override
    public boolean isWithinRange(int pageNumber) {
        return pageNumber >= 0 && pageNumber < pages.size();
    }
}
