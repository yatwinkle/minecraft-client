package yatwinkle.client.service.render.font;

import yatwinkle.client.service.render.msdf.MsdfFont;

public record Instance(MsdfFont font, float size) {

    public float getWidth(String text) {
        return font.getWidth(text, size);
    }
}