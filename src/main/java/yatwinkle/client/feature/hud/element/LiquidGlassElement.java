package yatwinkle.client.feature.hud.element;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.math.MatrixStack;
import yatwinkle.client.feature.hud.HudElement;
import yatwinkle.client.helper.render.FColor;
import yatwinkle.client.service.render.builders.Builder;

public class LiquidGlassElement extends HudElement {

    public LiquidGlassElement() {
        super("LiquidGlass", 240, 100, 256, 40);
    }

    @Override
    public void render(DrawContext context) {
        MatrixStack matrix = context.getMatrices();

        float x = getX();
        float y = getY();
        float width = getWidth();
        float height = getHeight();
        FColor tint = new FColor(255, 255, 255, 100);

        // Baseline preset values from the original LiquidGlass project:
        // https://github.com/OverShifted/LiquidGlass.git
        float round = 20.0f;
        float powerFactor = 3.0f;
        float a = 0.700f;
        float b = 2.300f;
        float c = 5.200f;
        float d = 6.900f;
        float fPower = 1.0f;
        float noise = 0.044f;
        float glowWeight = 0.692f;
        float glowBias = -0.040f;
        float glowEdge0 = 0.441f;
        float glowEdge1 = -0.474f;
        boolean blur = true;

        Builder.liquidGlass(
                matrix,
                x,
                y,
                width,
                height,
                tint,
                round,
                powerFactor,
                a,
                b,
                c,
                d,
                fPower,
                noise,
                glowWeight,
                glowBias,
                glowEdge0,
                glowEdge1,
                blur
        );
    }
}
