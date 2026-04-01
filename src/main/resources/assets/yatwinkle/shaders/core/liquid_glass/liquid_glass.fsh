#version 150
// LiquidGlass effect adapted from: https://github.com/OverShifted/LiquidGlass.git

in vec2 FragCoord;
in vec2 ScreenUV;
in vec4 FragColor;

uniform sampler2D uTexture;

uniform vec2 uSize;
uniform vec2 uResolution;
uniform float uRadius;

uniform float uPowerFactor;
uniform float uA;
uniform float uB;
uniform float uC;
uniform float uD;
uniform float uFPower;
uniform float uNoise;

uniform float uGlowWeight;
uniform float uGlowBias;
uniform float uGlowEdge0;
uniform float uGlowEdge1;

out vec4 OutColor;

const float M_E = 2.718281828459045;

float sdSuperellipse(vec2 p, float n, float r) {
    vec2 pAbs = abs(p);
    float numerator = pow(pAbs.x, n) + pow(pAbs.y, n) - pow(r, n);

    float denX = pow(pAbs.x, 2.0 * n - 2.0);
    float denY = pow(pAbs.y, 2.0 * n - 2.0);
    float denominator = n * sqrt(denX + denY) + 0.00001;

    return numerator / denominator;
}

float sdRoundRectNormalized(vec2 coord, vec2 sizePx, float radiusPx) {
    vec2 halfSizePx = sizePx * 0.5;
    vec2 localPx = (coord - 0.5) * sizePx;
    float maxRadius = max(min(halfSizePx.x, halfSizePx.y) - 1.0, 0.0);
    float r = clamp(radiusPx, 0.0, maxRadius);
    vec2 q = abs(localPx) - (halfSizePx - vec2(r));
    float dPx = length(max(q, vec2(0.0))) + min(max(q.x, q.y), 0.0) - r;
    float normalizer = max(min(sizePx.x, sizePx.y), 1.0);
    return dPx / normalizer;
}

float refractCurve(float x) {
    float base = max(uC * M_E, 0.0001);
    return 1.0 - uB * pow(base, -uD * x - uA);
}

float rand(vec2 co) {
    return fract(sin(dot(co, vec2(12.9898, 78.233))) * 43758.5453);
}

float glow(vec2 coord) {
    vec2 centered = coord * 2.0 - 1.0;
    return sin(atan(centered.y, centered.x) - 0.5);
}

void main() {
    vec2 localCoord = vec2(FragCoord.x, 1.0 - FragCoord.y);
    vec2 p = (localCoord - vec2(0.5)) * 2.0;
    float shapePower = max(uPowerFactor, 1.001);
    float d = sdSuperellipse(p, shapePower, 1.0);
    if (uRadius > 0.0) {
        d = sdRoundRectNormalized(localCoord, uSize, uRadius);
    }

    float edgeWidth = fwidth(d) * 2.0 + 0.0005;
    float edgeAlpha = 1.0 - smoothstep(0.0, edgeWidth, d);
    if (edgeAlpha <= 0.0) {
        discard;
    }

    float dist = max(-d, 0.0);
    float distortion = pow(max(refractCurve(dist), 0.0001), uFPower);
    vec2 sampleP = p * distortion;
    vec2 deltaUv = (sampleP - p) * (uSize / max(uResolution, vec2(1.0))) * 0.5;
    vec2 sampleUV = ScreenUV + deltaUv;

    if (sampleUV.x < 0.0 || sampleUV.x > 1.0 || sampleUV.y < 0.0 || sampleUV.y > 1.0) {
        discard;
    }

    vec4 sampled = texture(uTexture, sampleUV);
    sampled.a = 1.0;
    vec4 noise = vec4(vec3(rand(gl_FragCoord.xy * 0.001) - 0.5), 0.0) * uNoise;
    vec4 glassColor = sampled + noise;

    float glowMul = glow(localCoord) * uGlowWeight * smoothstep(uGlowEdge0, uGlowEdge1, dist) + 1.0 + uGlowBias;
    glassColor.rgb *= glowMul;

    glassColor *= FragColor;
    glassColor.a *= edgeAlpha;

    if (glassColor.a <= 0.0) {
        discard;
    }

    OutColor = glassColor;
}
