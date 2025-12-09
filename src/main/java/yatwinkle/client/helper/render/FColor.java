package yatwinkle.client.helper.render;

import java.awt.Color;

public class FColor extends Color {

    public static final FColor WHITE = new FColor(255, 255, 255, 100);

    public FColor(int r, int g, int b, int a) {
        super(r, g, b, calcAlpha(a));
    }

    public FColor(String hex, int a) {
        super(parseRed(hex), parseGreen(hex), parseBlue(hex), calcAlpha(a));
    }

    private static int calcAlpha(int percent) {
        int clamped = Math.max(0, Math.min(100, percent));
        return (int) ((clamped / 100.0f) * 255);
    }

    private static int parseRed(String hex) {
        return Integer.valueOf(clean(hex).substring(0, 2), 16);
    }

    private static int parseGreen(String hex) {
        return Integer.valueOf(clean(hex).substring(2, 4), 16);
    }

    private static int parseBlue(String hex) {
        return Integer.valueOf(clean(hex).substring(4, 6), 16);
    }

    private static String clean(String hex) {
        return hex.startsWith("#") ? hex.substring(1) : hex;
    }
}
