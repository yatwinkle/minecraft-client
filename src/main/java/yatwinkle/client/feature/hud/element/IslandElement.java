package yatwinkle.client.feature.hud.element;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.math.MatrixStack;
import yatwinkle.client.feature.hud.HudElement;
import yatwinkle.client.helper.render.FColor;
import yatwinkle.client.service.render.builders.Builder;

public class IslandElement extends HudElement {

    public IslandElement() {
        super("Island", 8, 8, 164, 34);
    }

    @Override
    public void render(DrawContext context) {
        MatrixStack matrix = context.getMatrices();

        Builder.blur(matrix, getX(), getY(), getWidth(), getHeight(), 16);
        Builder.rect(matrix, getX() + 2, getY() + 2, getWidth() - 4, getHeight() - 4, 15, new FColor(0, 0, 0, 20));
    }
}