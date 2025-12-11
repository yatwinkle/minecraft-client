#version 150

#moj_import <yatwinkle:common.glsl>

in vec2 FragCoord;
in vec4 FragColor;

uniform vec2 Size;
uniform vec4 Radius;
uniform float Smoothness;
uniform float Time;
uniform float Speed;
uniform float Intensity;

out vec4 OutColor;

void main() {
    float rectAlpha = ralpha(Size, FragCoord, Radius, Smoothness);
    if (rectAlpha == 0.0) {
        discard;
    }

    float waveCenter = 0.55;
    float amplitude = 0.03 * Intensity;
    float frequency = 10.0;
    float currentSpeed = 2.0 * Speed;

    float frontWaveHeight = waveCenter
        + amplitude * sin(FragCoord.x * frequency + Time * currentSpeed)
        + (amplitude * 0.5) * sin(FragCoord.x * frequency * 2.2 + Time * currentSpeed * 1.3);

    float backWaveHeight = waveCenter
        + amplitude * sin(FragCoord.x * (frequency * 0.8) + Time * (currentSpeed * 0.6) + 2.0)
        + (amplitude * 0.5) * cos(FragCoord.x * (frequency * 1.5) + Time * (currentSpeed * 0.5) + 1.5);

    float edgeSmoothness = 1.5 / Size.y;

    float frontAlpha = smoothstep(frontWaveHeight, frontWaveHeight + edgeSmoothness, FragCoord.y);
    float backAlpha = smoothstep(backWaveHeight, backWaveHeight + edgeSmoothness, FragCoord.y);

    vec4 finalColor = vec4(0.0);

    vec4 backColor = vec4(FragColor.rgb, FragColor.a * 0.5);
    finalColor = mix(finalColor, backColor, backAlpha);

    finalColor = mix(finalColor, FragColor, frontAlpha);

    if (finalColor.a <= 0.01) {
        discard;
    }

    finalColor.a *= rectAlpha;
    OutColor = finalColor;
}
