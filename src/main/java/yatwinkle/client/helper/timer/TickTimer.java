package yatwinkle.client.helper.timer;

import yatwinkle.injection.wrapper.network.ClientPlayerEntityWrapper;

public class TickTimer {

    private int lastTick;

    public TickTimer() {
        reset();
    }

    public void reset() {
        this.lastTick = ClientPlayerEntityWrapper.TOTAL_TICKS;
    }

    public boolean hasReached(int ticks) {
        return ClientPlayerEntityWrapper.TOTAL_TICKS - this.lastTick >= ticks;
    }
}
