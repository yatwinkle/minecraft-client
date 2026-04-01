package yatwinkle.injection.wrapper.client;

import yatwinkle.client.feature.event.client.EventKey;
import yatwinkle.client.helper.player.AFKHelper;
import yatwinkle.client.service.event.EventBus;

public class KeyboardWrapper {

    public static void onKey(int key, int action, int scanCode, int modifiers) {
        AFKHelper.onActivity();

        EventKey event = new EventKey(key, action, scanCode, modifiers, EventKey.KeyType.KEYBOARD);
        EventBus.BUS.post(event);
    }
}
