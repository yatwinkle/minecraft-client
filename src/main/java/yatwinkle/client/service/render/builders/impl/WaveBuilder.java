package yatwinkle.client.service.render.builders.impl;

import org.joml.Matrix4f;
import yatwinkle.client.service.render.builders.AbstractBuilder;
import yatwinkle.client.service.render.builders.states.QuadColorState;
import yatwinkle.client.service.render.builders.states.QuadRadiusState;
import yatwinkle.client.service.render.builders.states.SizeState;
import yatwinkle.client.service.render.renderers.impl.BuiltWave;

public final class WaveBuilder extends AbstractBuilder<BuiltWave> {

    private SizeState size;
    private QuadRadiusState radius;
    private QuadColorState color;
    private float smoothness;
    private float speed;
    private float intensity;

    public WaveBuilder size(SizeState size) {
        this.size = size;
        return this;
    }

    public WaveBuilder radius(QuadRadiusState radius) {
        this.radius = radius;
        return this;
    }

    public WaveBuilder color(QuadColorState color) {
        this.color = color;
        return this;
    }

    public WaveBuilder smoothness(float smoothness) {
        this.smoothness = smoothness;
        return this;
    }

    public WaveBuilder speed(float speed) {
        this.speed = speed;
        return this;
    }

    public WaveBuilder intensity(float intensity) {
        this.intensity = intensity;
        return this;
    }

    public void draw(Matrix4f matrix, float x, float y) {
        this.build().render(matrix, x, y);
    }

    @Override
    protected BuiltWave _build() {
        return new BuiltWave(
                this.size,
                this.radius,
                this.color,
                this.smoothness,
                this.speed,
                this.intensity
        );
    }

    @Override
    protected void reset() {
        this.size = SizeState.NONE;
        this.radius = QuadRadiusState.NO_ROUND;
        this.color = QuadColorState.TRANSPARENT;
        this.smoothness = 1.0f;
        this.speed = 1.0f;
        this.intensity = 1.0f;
    }
}
