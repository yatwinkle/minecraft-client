package yatwinkle.client.service.render.font;

import yatwinkle.client.service.render.msdf.MsdfFont;

public record Font(MsdfFont font) {

    public Instance getFont(float size) {
        return new Instance(font, size);
    }

    public float getWidth(String text, float size) {
        return font.getWidth(text, size);
    }
}