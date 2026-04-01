package yatwinkle.client.service.render.renderers.impl;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gl.Defines;
import net.minecraft.client.gl.ShaderProgram;
import net.minecraft.client.gl.ShaderProgramKey;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat.DrawMode;
import net.minecraft.client.render.VertexFormats;
import org.joml.Matrix4f;
import yatwinkle.client.helper.IMinecraft;
import yatwinkle.client.service.render.builders.states.QuadColorState;
import yatwinkle.client.service.render.builders.states.SizeState;
import yatwinkle.client.service.render.providers.ResourceProvider;
import yatwinkle.client.service.render.renderers.IRenderer;

/**
 * LiquidGlass effect adapted from:
 * https://github.com/OverShifted/LiquidGlass.git
 */
public record BuiltLiquidGlass(
        SizeState size,
        QuadColorState color,
        float radius,
        float powerFactor,
        float a,
        float b,
        float c,
        float d,
        float fPower,
        float noise,
        float glowWeight,
        float glowBias,
        float glowEdge0,
        float glowEdge1,
        boolean blur
) implements IRenderer, IMinecraft {

    private static final ShaderProgramKey LIQUID_GLASS_SHADER_KEY = new ShaderProgramKey(
            ResourceProvider.getShaderIdentifier("liquid_glass", "liquid_glass"),
            VertexFormats.POSITION_COLOR,
            Defines.EMPTY
    );

    @Override
    public void render(Matrix4f matrix, float x, float y, float z) {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();

        float width = this.size.width();
        float height = this.size.height();

        ShaderProgram shader = RenderSystem.setShader(LIQUID_GLASS_SHADER_KEY);
        shader.getUniform("uSize").set(width, height);
        shader.getUniform("uResolution").set(
                (float) client.getWindow().getScaledWidth(),
                (float) client.getWindow().getScaledHeight()
        );
        shader.getUniform("uRadius").set(this.radius);
        shader.getUniform("uPowerFactor").set(this.powerFactor);
        shader.getUniform("uA").set(this.a);
        shader.getUniform("uB").set(this.b);
        shader.getUniform("uC").set(this.c);
        shader.getUniform("uD").set(this.d);
        shader.getUniform("uFPower").set(this.fPower);
        shader.getUniform("uNoise").set(this.noise);
        shader.getUniform("uGlowWeight").set(this.glowWeight);
        shader.getUniform("uGlowBias").set(this.glowBias);
        shader.getUniform("uGlowEdge0").set(this.glowEdge0);
        shader.getUniform("uGlowEdge1").set(this.glowEdge1);

        int textureId = this.blur
                ? BuiltDualKawase.blur.getBlurredTexture()
                : BuiltDualKawase.blur.getSceneTexture();
        shader.addSamplerTexture("uTexture", textureId);

        BufferBuilder builder = Tessellator.getInstance().begin(DrawMode.QUADS, VertexFormats.POSITION_COLOR);
        builder.vertex(matrix, x, y, z).color(this.color.color1());
        builder.vertex(matrix, x, y + height, z).color(this.color.color2());
        builder.vertex(matrix, x + width, y + height, z).color(this.color.color3());
        builder.vertex(matrix, x + width, y, z).color(this.color.color4());

        BufferRenderer.drawWithGlobalProgram(builder.end());

        RenderSystem.enableCull();
        RenderSystem.disableBlend();
    }
}
