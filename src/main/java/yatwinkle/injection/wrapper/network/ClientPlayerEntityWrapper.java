package yatwinkle.injection.wrapper.network;

import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import yatwinkle.client.feature.event.network.EventPlayerTick;
import yatwinkle.client.helper.timer.TickTimer;
import yatwinkle.client.service.event.EventBus;

public class ClientPlayerEntityWrapper {

    public static int TOTAL_TICKS = 0;

    public static void onTick(CallbackInfo callbackInfo) {
        TOTAL_TICKS++;

        EventPlayerTick playerTick = new EventPlayerTick();
        EventBus.BUS.post(playerTick);

        if (playerTick.isCancelled())
            callbackInfo.cancel();
    }
}
