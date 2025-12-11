package yatwinkle.client.feature.hud.element;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.math.MatrixStack;
import yatwinkle.ClientMain;
import yatwinkle.client.feature.hud.HudElement;
import yatwinkle.client.helper.animation.Animation;
import yatwinkle.client.helper.animation.Easing;
import yatwinkle.client.helper.render.VirtualResolution;
import yatwinkle.client.service.island.Island;

public class IslandElement extends HudElement {

    private final Animation animation = new Animation(1200, 0.0, Easing.LINEAR);

    public IslandElement() {
        super("Island", VirtualResolution.centerX(164), 10, 164, 34);
        setDraggable(false);
    }

    @Override
    public void render(DrawContext context) {
        Island island = ClientMain.instance().island();

        boolean active = island.isActive();
        animation.set(active ? 1.0 : 0.0);

        if (animation.get() == 0 && !active) return;

        MatrixStack matrix = context.getMatrices();
        setX(VirtualResolution.centerX(getWidth()));

        float anim = animation.getF();

        float tScale = (float) Math.max(0, Math.min(1, (anim - 0.2) / 0.8));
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

        island.render(matrix, getX(), getY(), getWidth(), getHeight());

        matrix.pop();
    }
}
