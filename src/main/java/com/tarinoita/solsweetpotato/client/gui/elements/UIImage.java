package com.tarinoita.solsweetpotato.client.gui.elements;

import com.tarinoita.solsweetpotato.client.Draw;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

public class UIImage extends UIElement {
    public Image image;

    public UIImage(Image image) {
        this(new Rectangle(image.partOfTexture.width, image.partOfTexture.height), image);
    }

    public UIImage(Rectangle frame, Image image) {
        super(frame);

        this.image = image;
    }

    @Override
    protected void render(GuiGraphicsExtractor graphics) {
        super.render(graphics);

        int imageWidth = image.partOfTexture.width;
        int imageHeight = image.partOfTexture.height;

        Draw.texture(graphics, image.textureLocation,
            frame.x + Math.floorDiv(frame.width - imageWidth, 2),
            frame.y + Math.floorDiv(frame.height - imageHeight, 2),
            image.partOfTexture.x, image.partOfTexture.y, imageWidth, imageHeight, 256);
    }

    public static class Image {
        public final Identifier textureLocation;
        public final Rectangle partOfTexture;

        public Image(Identifier textureLocation, Rectangle partOfTexture) {
            this.textureLocation = textureLocation;
            this.partOfTexture = partOfTexture;
        }
    }
}
