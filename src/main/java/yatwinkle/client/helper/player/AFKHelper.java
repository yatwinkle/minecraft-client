package yatwinkle.client.helper.player;

import yatwinkle.injection.wrapper.network.ClientPlayerEntityWrapper;

public final class AFKHelper {

    private static final int AFK_TICKS = 20 * 20;

    private static int lastActivityTick = ClientPlayerEntityWrapper.TOTAL_TICKS;

    private AFKHelper() {
    }

    public static void onActivity() {
        lastActivityTick = ClientPlayerEntityWrapper.TOTAL_TICKS;
    }

    public static boolean isAFK() {
        return ClientPlayerEntityWrapper.TOTAL_TICKS - lastActivityTick >= AFK_TICKS;
    }
}
