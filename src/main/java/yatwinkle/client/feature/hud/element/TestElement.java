package yatwinkle.client.feature.hud.element;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.math.MatrixStack;
import yatwinkle.client.feature.hud.HudElement;
import yatwinkle.client.helper.render.FColor;
import yatwinkle.client.service.render.builders.Builder;
import yatwinkle.client.service.render.font.Fonts;

public class TestElement extends HudElement {

    public TestElement() {
        super("Watermark", 100, 100, 120, 40);
    }

    @Override
    public void render(DrawContext context) {
        MatrixStack matrix = context.getMatrices();

        float x = getX();
        float y = getY();
        float width = getWidth();
        float height = getHeight();
        float round = 12.0f;

        Builder.liquidGlass(matrix, x, y, width, height, new FColor(255, 255, 255, 95), round);

        Builder.rect(matrix, x, y, width, height, round, new FColor(20, 20, 20, 30));

        String text = "Eternal";
        float fontSize = 18.0f;
        float textWidth = Fonts.REGULAR.getWidth(text, fontSize);
        float textX = x + (width - textWidth) / 2.0f;
        float textY = y + (height - fontSize) / 2.0f + 1.0f;

        Builder.text(matrix, textX, textY, Fonts.REGULAR.font(), text, fontSize, FColor.WHITE);
    }


}
