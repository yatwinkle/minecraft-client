package yatwinkle.client.service.render.builders;

import net.minecraft.client.util.math.MatrixStack;
import org.joml.Matrix4f;
import yatwinkle.client.helper.render.FColor;
import yatwinkle.client.service.render.builders.impl.*;
import yatwinkle.client.service.render.builders.states.QuadColorState;
import yatwinkle.client.service.render.builders.states.QuadRadiusState;
import yatwinkle.client.service.render.builders.states.SizeState;
import yatwinkle.client.service.render.msdf.MsdfFont;

public final class Builder {
    private static final RectangleBuilder RECTANGLE_BUILDER = new RectangleBuilder();
    private static final BorderBuilder BORDER_BUILDER = new BorderBuilder();
    private static final TextureBuilder TEXTURE_BUILDER = new TextureBuilder();
    private static final TextBuilder TEXT_BUILDER = new TextBuilder();
    private static final DualKawaseBuilder DUAL_KAWASE_BUILDER = new DualKawaseBuilder();
    private static final LiquidGlassBuilder LIQUID_GLASS_BUILDER = new LiquidGlassBuilder();
    private static final WaveBuilder WAVE_BUILDER = new WaveBuilder();

    public static void rect(MatrixStack matrices, float x, float y, float width, float height, float round, FColor color) {
        Matrix4f matrix = matrices.peek().getPositionMatrix();
        RECTANGLE_BUILDER
                .size(new SizeState(width, height))
                .color(new QuadColorState(color))
                .radius(new QuadRadiusState(round))
                .smoothness(1.0f)
                .draw(matrix, x, y);
    }

    public static void border(MatrixStack matrices, float x, float y, float width, float height, float round, FColor color) {
        Matrix4f matrix = matrices.peek().getPositionMatrix();
        BORDER_BUILDER
                .size(new SizeState(width, height))
                .color(new QuadColorState(color))
                .radius(new QuadRadiusState(round))
                .draw(matrix, x, y);
    }

    public static void texture(MatrixStack matrices, float x, float y, float width, float height, int textureId) {
        Matrix4f matrix = matrices.peek().getPositionMatrix();
        TEXTURE_BUILDER
                .size(new SizeState(width, height))
                .color(QuadColorState.WHITE)
                .radius(QuadRadiusState.NO_ROUND)
                .smoothness(1.0f)
                .texture(0.0f, 0.0f, 1.0f, 1.0f, textureId)
                .draw(matrix, x, y);
    }

    public static void text(MatrixStack matrices, float x, float y, MsdfFont font, String text, float size, FColor color) {
        Matrix4f matrix = matrices.peek().getPositionMatrix();
        TEXT_BUILDER
                .font(font)
                .text(text)
                .size(size)
                .thickness(0.05f)
                .color(color)
                .smoothness(0.5f)
                .spacing(0.0f)
                .draw(matrix, x, y);
    }

    public static void blur(MatrixStack matrices, float x, float y, float width, float height, float round) {
        Matrix4f matrix = matrices.peek().getPositionMatrix();
        DUAL_KAWASE_BUILDER
                .size(new SizeState(width, height))
                .color(new QuadColorState(FColor.WHITE))
                .radius(new QuadRadiusState(round))
                .smoothness(1.0f)
                .draw(matrix, x, y);
    }

    public static void liquidGlass(MatrixStack matrices, float x, float y, float width, float height, FColor tint) {
        Matrix4f matrix = matrices.peek().getPositionMatrix();
        LIQUID_GLASS_BUILDER
                .size(new SizeState(width, height))
                .color(new QuadColorState(tint))
                .draw(matrix, x, y);
    }

    public static void liquidGlass(MatrixStack matrices, float x, float y, float width, float height, FColor tint, float round) {
        Matrix4f matrix = matrices.peek().getPositionMatrix();
        LIQUID_GLASS_BUILDER
                .size(new SizeState(width, height))
                .color(new QuadColorState(tint))
                .radius(round)
                .draw(matrix, x, y);
    }

    public static void liquidGlass(MatrixStack matrices, float x, float y, float width, float height, FColor tint,
                                   float round, float powerFactor, float a, float b, float c, float d, float fPower,
                                   float noise, float glowWeight, float glowBias, float glowEdge0, float glowEdge1) {
        liquidGlass(matrices, x, y, width, height, tint, round, powerFactor, a, b, c, d, fPower,
                noise, glowWeight, glowBias, glowEdge0, glowEdge1, true);
    }

    public static void liquidGlass(MatrixStack matrices, float x, float y, float width, float height, FColor tint,
                                   float round, float powerFactor, float a, float b, float c, float d, float fPower,
                                   float noise, float glowWeight, float glowBias, float glowEdge0, float glowEdge1,
                                   boolean blur) {
        Matrix4f matrix = matrices.peek().getPositionMatrix();
        LIQUID_GLASS_BUILDER
                .size(new SizeState(width, height))
                .color(new QuadColorState(tint))
                .radius(round)
                .powerFactor(powerFactor)
                .a(a)
                .b(b)
                .c(c)
                .d(d)
                .fPower(fPower)
                .noise(noise)
                .glowWeight(glowWeight)
                .glowBias(glowBias)
                .glowEdge0(glowEdge0)
                .glowEdge1(glowEdge1)
                .blur(blur)
                .draw(matrix, x, y);
    }

    public static void wave(MatrixStack matrices, float x, float y, float width, float height, float round,
                            float speed, float intensity, FColor color) {
        Matrix4f matrix = matrices.peek().getPositionMatrix();
        WAVE_BUILDER
                .size(new SizeState(width, height))
                .color(new QuadColorState(color))
                .radius(new QuadRadiusState(round))
                .smoothness(1.0f)
                .speed(speed)
                .intensity(intensity)
                .draw(matrix, x, y);
    }
}
