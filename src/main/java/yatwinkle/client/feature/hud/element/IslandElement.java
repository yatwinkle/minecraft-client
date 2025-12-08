package yatwinkle.client.feature.hud.element;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.math.MatrixStack;
import yatwinkle.client.feature.hud.HudElement;
import yatwinkle.client.helper.render.DrawHelper;

import java.awt.*;

public class IslandElement extends HudElement {

    public IslandElement() {
        super("Island", 8, 8, 164, 34);
    }



    @Override
    public void render(DrawContext context) {
        MatrixStack matrix = context.getMatrices();

        DrawHelper.drawBlur(matrix, getX(), getY(), getWidth(), getHeight(), 16);
        DrawHelper.drawRect(matrix, getX() + 2, getY() + 2, getWidth() - 4, getHeight() - 4, 15, new Color(0, 0, 0, 51));
    }
}