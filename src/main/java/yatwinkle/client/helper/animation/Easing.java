package yatwinkle.client.helper.animation;

public enum Easing {
    LINEAR(x -> x),

    QUAD_IN(x -> x * x),
    QUAD_OUT(x -> 1 - (1 - x) * (1 - x)),
    QUAD_IN_OUT(x -> x < 0.5 ? 2 * x * x : 1 - Math.pow(-2 * x + 2, 2) / 2),

    CUBIC_IN(x -> x * x * x),
    CUBIC_OUT(x -> 1 - Math.pow(1 - x, 3)),
    CUBIC_IN_OUT(x -> x < 0.5 ? 4 * x * x * x : 1 - Math.pow(-2 * x + 2, 3) / 2),

    EXPO_OUT(x -> x == 1 ? 1 : 1 - Math.pow(2, -10 * x)),

    BACK_OUT(x -> {
        double c1 = 1.70158;
        double c3 = c1 + 1;
        return 1 + c3 * Math.pow(x - 1, 3) + c1 * Math.pow(x - 1, 2);
    });

    private final Function function;

    Easing(Function function) {
        this.function = function;
    }

    public double apply(double x) {
        return function.apply(x);
    }

    @FunctionalInterface
    private interface Function {
        double apply(double x);
    }
}
