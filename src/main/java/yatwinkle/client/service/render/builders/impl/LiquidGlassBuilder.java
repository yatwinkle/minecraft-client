package yatwinkle.client.service.render.builders.impl;

import org.joml.Matrix4f;
import yatwinkle.client.service.render.builders.AbstractBuilder;
import yatwinkle.client.service.render.builders.states.QuadColorState;
import yatwinkle.client.service.render.builders.states.SizeState;
import yatwinkle.client.service.render.renderers.impl.BuiltLiquidGlass;

public final class LiquidGlassBuilder extends AbstractBuilder<BuiltLiquidGlass> {
    private SizeState size;
    private QuadColorState color;
    private float radius;
    private float powerFactor;
    private float a;
    private float b;
    private float c;
    private float d;
    private float fPower;
    private float noise;
    private float glowWeight;
    private float glowBias;
    private float glowEdge0;
    private float glowEdge1;
    private boolean blur;

    public LiquidGlassBuilder size(SizeState size) {
        this.size = size;
        return this;
    }

    public LiquidGlassBuilder color(QuadColorState color) {
        this.color = color;
        return this;
    }

    public LiquidGlassBuilder radius(float radius) {
        this.radius = radius;
        return this;
    }

    public LiquidGlassBuilder powerFactor(float powerFactor) {
        this.powerFactor = powerFactor;
        return this;
    }

    public LiquidGlassBuilder a(float a) {
        this.a = a;
        return this;
    }

    public LiquidGlassBuilder b(float b) {
        this.b = b;
        return this;
    }

    public LiquidGlassBuilder c(float c) {
        this.c = c;
        return this;
    }

    public LiquidGlassBuilder d(float d) {
        this.d = d;
        return this;
    }

    public LiquidGlassBuilder fPower(float fPower) {
        this.fPower = fPower;
        return this;
    }

    public LiquidGlassBuilder noise(float noise) {
        this.noise = noise;
        return this;
    }

    public LiquidGlassBuilder glowWeight(float glowWeight) {
        this.glowWeight = glowWeight;
        return this;
    }

    public LiquidGlassBuilder glowBias(float glowBias) {
        this.glowBias = glowBias;
        return this;
    }

    public LiquidGlassBuilder glowEdge0(float glowEdge0) {
        this.glowEdge0 = glowEdge0;
        return this;
    }

    public LiquidGlassBuilder glowEdge1(float glowEdge1) {
        this.glowEdge1 = glowEdge1;
        return this;
    }

    public LiquidGlassBuilder blur(boolean blur) {
        this.blur = blur;
        return this;
    }

    public void draw(Matrix4f matrix, float x, float y) {
        this.build().render(matrix, x, y);
    }

    @Override
    protected BuiltLiquidGlass _build() {
        return new BuiltLiquidGlass(
                this.size,
                this.color,
                this.radius,
                this.powerFactor,
                this.a,
                this.b,
                this.c,
                this.d,
                this.fPower,
                this.noise,
                this.glowWeight,
                this.glowBias,
                this.glowEdge0,
                this.glowEdge1,
                this.blur
        );
    }

    @Override
    protected void reset() {
        this.size = SizeState.NONE;
        this.color = QuadColorState.TRANSPARENT;
        this.radius = 0.0f;
        this.powerFactor = 3.0f;
        this.a = 0.7f;
        this.b = 2.3f;
        this.c = 5.2f;
        this.d = 6.9f;
        this.fPower = 1.0f;
        this.noise = 0.06f;
        this.glowWeight = 0.25f;
        this.glowBias = 0.0f;
        this.glowEdge0 = 0.5f;
        this.glowEdge1 = -0.5f;
        this.blur = true;
    }
}
