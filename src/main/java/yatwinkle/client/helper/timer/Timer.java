package yatwinkle.client.helper.timer;

// эм, а он вообще нужен?
public class Timer {

    private long lastMS = 0L;

    public Timer() {
        reset();
    }

    public void reset() {
        this.lastMS = System.nanoTime();
    }

    public boolean hasReached(double milliseconds) {
        return (System.nanoTime() - this.lastMS) / 1_000_000.0 >= milliseconds;
    }

    public boolean hasPassed(double milliseconds) {
        return hasReached(milliseconds);
    }

    public long getElapsedTime() {
        return (System.nanoTime() - this.lastMS) / 1_000_000L;
    }

    public void setElapsedTime(long time) {
        this.lastMS = System.nanoTime() - (time * 1_000_000L);
    }
}
