package yatwinkle.client.service.render.renderers.impl;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gl.Defines;
import net.minecraft.client.gl.ShaderProgram;
import net.minecraft.client.gl.ShaderProgramKey;
import net.minecraft.client.render.*;
import org.joml.Matrix4f;
import yatwinkle.client.service.render.builders.states.QuadColorState;
import yatwinkle.client.service.render.builders.states.QuadRadiusState;
import yatwinkle.client.service.render.builders.states.SizeState;
import yatwinkle.client.service.render.providers.ResourceProvider;
import yatwinkle.client.service.render.renderers.IRenderer;

public record BuiltWave(
        SizeState size,
        QuadRadiusState radius,
        QuadColorState color,
        float smoothness,
        float speed,
        float intensity
) implements IRenderer {

    private static final ShaderProgramKey WAVE_SHADER_KEY = new ShaderProgramKey(
            ResourceProvider.getShaderIdentifier("wave", "wave"),
            VertexFormats.POSITION_COLOR,
            Defines.EMPTY
    );

    @Override
    public void render(Matrix4f matrix, float x, float y, float z) {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();

        float width = this.size.width(), height = this.size.height();

        ShaderProgram shader = RenderSystem.setShader(WAVE_SHADER_KEY);
        shader.getUniform("Size").set(width, height);
        shader.getUniform("Radius").set(this.radius.radius1(), this.radius.radius2(), this.radius.radius3(), this.radius.radius4());
        shader.getUniform("Smoothness").set(this.smoothness);
        shader.getUniform("Speed").set(this.speed);
        shader.getUniform("Intensity").set(this.intensity);

        // аххахаха если поставить значение "1_000_000_000L", то волны станут прикольно пиксельными
        float time = (System.currentTimeMillis() % 100_000_000L) / 1000f;
        shader.getUniform("Time").set(time);

        BufferBuilder builder = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
        builder.vertex(matrix, x, y, z).color(this.color.color1());
        builder.vertex(matrix, x, y + height, z).color(this.color.color2());
        builder.vertex(matrix, x + width, y + height, z).color(this.color.color3());
        builder.vertex(matrix, x + width, y, z).color(this.color.color4());

        BufferRenderer.drawWithGlobalProgram(builder.end());

        RenderSystem.enableCull();
        RenderSystem.disableBlend();
    }
}
