package yatwinkle.client.feature.hud.element;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.math.MatrixStack;
import yatwinkle.client.feature.hud.HudElement;
import yatwinkle.client.helper.render.FColor;
import yatwinkle.client.service.render.builders.Builder;

public class WatermarkElement extends HudElement {

    public WatermarkElement() {
        super("Watermark", 10, 10, 160, 30);
    }

    @Override
    public void render(DrawContext context) {
        MatrixStack matrix = context.getMatrices();

        Builder.blur(matrix, getX(), getY(), getWidth(), getHeight(), 16);
        Builder.rect(matrix, getX() + 2, getY() + 2, getWidth() - 4, getHeight() - 4, 15, new FColor(0, 0, 0, 20));
    }
}