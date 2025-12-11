package yatwinkle.client.feature.hud.element;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.math.MatrixStack;
import yatwinkle.client.feature.hud.HudElement;
import yatwinkle.client.helper.animation.Animation;
import yatwinkle.client.helper.animation.Easing;
import yatwinkle.client.helper.render.FColor;
import yatwinkle.client.helper.render.VirtualResolution;
import yatwinkle.client.helper.timer.TickTimer;
import yatwinkle.client.service.render.builders.Builder;

public class IslandElement extends HudElement {

    private final TickTimer timer = new TickTimer();

    private final Animation animation = new Animation(1000, 1.0, Easing.LINEAR);

    private boolean isVisible = true;

    public IslandElement() {
        super("Island", VirtualResolution.centerX(164), 10, 164, 34);
        setDraggable(false);
    }

    @Override
    public void render(DrawContext context) {
        if (timer.hasReached(40)) {
            isVisible = !isVisible;
            animation.set(isVisible ? 1.0 : 0.0);
            timer.reset();
        }

        if (animation.get() == 0 && !isVisible) return;

        MatrixStack matrix = context.getMatrices();
        setX(VirtualResolution.centerX(getWidth()));

        float anim = animation.getF();

        float tScale = (float) Math.max(0, Math.min(1, (anim - 0.3) / 0.7));
        float scaleProgress = (float) Easing.QUAD_OUT.apply(tScale);

        float tMove = (float) Math.max(0, Math.min(1, anim / 0.9));
        float moveProgress = (float) Easing.CUBIC_IN_OUT.apply(tMove);

        float scale = 0.7f + (0.3f * scaleProgress);

        float yOffset = (1 - moveProgress) * -150;

        float centerX = getX() + getWidth() / 2;
        float centerY = getY() + getHeight() / 2;

        matrix.push();

        matrix.translate(0, yOffset, 0);
        matrix.translate(centerX, centerY, 0);
        matrix.scale(scale, scale, 1);
        matrix.translate(-centerX, -centerY, 0);

        Builder.blur(matrix, getX(), getY(), getWidth(), getHeight(), 16);
        Builder.rect(matrix, getX() + 2, getY() + 2, getWidth() - 4, getHeight() - 4, 15,
                new FColor(0, 0, 0, 20));
        Builder.wave(matrix, getX() + 2, getY() + 2, getWidth() - 4, getHeight() - 4, 15,
                4, 10,
                new FColor(255, 192, 203, 80));

        matrix.pop();
    }
}
