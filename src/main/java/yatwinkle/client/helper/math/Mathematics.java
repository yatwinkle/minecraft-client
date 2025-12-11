package yatwinkle.client.helper.math;

import yatwinkle.client.helper.render.FColor;

public class Mathematics {

    public static FColor interpolateColor(FColor start, FColor end, float progress) {
        float f = Math.max(0, Math.min(1, progress));

        int r = (int) (start.getRed() + (end.getRed() - start.getRed()) * f);
        int g = (int) (start.getGreen() + (end.getGreen() - start.getGreen()) * f);
        int b = (int) (start.getBlue() + (end.getBlue() - start.getBlue()) * f);
        int a = (int) (start.getAlpha() + (end.getAlpha() - start.getAlpha()) * f);

        return new FColor(r, g, b, a);
    }
}
