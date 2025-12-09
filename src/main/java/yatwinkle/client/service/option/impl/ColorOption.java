package yatwinkle.client.service.option.impl;

import com.typesafe.config.Config;
import yatwinkle.client.helper.render.FColor;
import yatwinkle.client.service.option.AbstractOption;

public class ColorOption extends AbstractOption<Integer> {

    public ColorOption(String id, String name, String description, int defaultArgb) {
        super(id, name, description, defaultArgb);
    }

    @Override
    protected void setValueInternal(Integer newValue) {
        if (!this.value.equals(newValue)) {
            this.value = newValue;
            notifyListeners(newValue);
        }
    }

    public int getPack() {
        return value;
    }

    public void setRed(int red) {
        setValueInternal((value & 0xFF00FFFF) | (red << 16));
    }

    public void setGreen(int green) {
        setValueInternal((value & 0xFFFF00FF) | (green << 8));
    }

    public void setBlue(int blue) {
        setValueInternal((value & 0xFFFFFF00) | blue);
    }

    public void setAlpha(int alpha) {
        setValueInternal((value & 0x00FFFFFF) | (alpha << 24));
    }

    public int getRed() { return (value >> 16) & 0xFF; }
    public int getGreen() { return (value >> 8) & 0xFF; }
    public int getBlue() { return value & 0xFF; }
    public int getAlpha() { return (value >> 24) & 0xFF; }

    public float[] getHSB() {
        return FColor.RGBtoHSB(getRed(), getGreen(), getBlue(), null);
    }

    public void setHSB(float h, float s, float b) {
        int rgb = FColor.HSBtoRGB(h, s, b);
        setValueInternal((rgb & 0x00FFFFFF) | (value & 0xFF000000));
    }

    @Override
    public Object toConfigValue() {
        return String.format("#%08X", value);
    }

    @Override
    public void fromConfig(Config config, String path) {
        if (config.hasPath(path)) {
            try {
                String hex = config.getString(path);
                long val = Long.parseLong(hex.replace("#", ""), 16);
                setValueInternal((int) val);
            } catch (Exception e) {
                if (config.getAnyRef(path) instanceof Number) {
                    setValueInternal(config.getInt(path));
                }
            }
        }
    }
}
