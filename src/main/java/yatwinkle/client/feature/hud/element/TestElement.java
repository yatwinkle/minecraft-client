package yatwinkle.client.feature.hud.element;

import net.minecraft.client.gui.DrawContext;
import yatwinkle.client.feature.hud.HudElement;
import yatwinkle.client.helper.render.FColor;
import yatwinkle.client.service.render.builders.Builder;

public class TestElement extends HudElement {

    public TestElement() {
        super("Island", 100, 100, 100, 100);
    }

    @Override
    public boolean shouldRender() {
        return false;
    }

    @Override
    public void render(DrawContext context) {
        Builder.rect(context.getMatrices(), getX(), getY(), getWidth(), getHeight(), 5, new FColor(255, 192, 203, 100));
    }
}
