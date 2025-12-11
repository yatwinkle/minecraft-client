package yatwinkle.client.helper.animation;

public class Animation {
    private final int duration;
    private final Easing easing;

    private long startTime;
    private double startValue;
    private double targetValue;
    private double value;

    public Animation(int duration, double initialValue, Easing easing) {
        this.duration = duration;
        this.startValue = initialValue;
        this.targetValue = initialValue;
        this.value = initialValue;
        this.easing = easing;
        this.startTime = System.currentTimeMillis();
    }

    public Animation(int duration, double initialValue) {
        this(duration, initialValue, Easing.EXPO_OUT);
    }

    public double get() {
        if (value == targetValue) return value;

        long now = System.currentTimeMillis();
        double timeAlive = (now - startTime) / (double) duration;

        if (timeAlive >= 1.0) {
            value = targetValue;
        } else {
            value = startValue + (targetValue - startValue) * easing.apply(timeAlive);
        }

        return value;
    }

    public void set(double target) {
        if (this.targetValue != target) {
            this.startValue = get();
            this.targetValue = target;
            this.startTime = System.currentTimeMillis();
        }
    }

    public float getF() {
        return (float) get();
    }

    public boolean isFinished() {
        return value == targetValue;
    }
}
