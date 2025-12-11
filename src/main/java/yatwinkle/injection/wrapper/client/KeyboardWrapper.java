package yatwinkle.injection.wrapper.client;

import yatwinkle.client.feature.event.client.EventKeyboardKey;
import yatwinkle.client.helper.player.AFKHelper;
import yatwinkle.client.service.event.EventBus;

public class KeyboardWrapper {

    public static void onKey(int key, int scanCode, int action, int modifiers) {
        AFKHelper.onActivity();

        EventKeyboardKey event = new EventKeyboardKey(key, scanCode, action, modifiers);
        EventBus.BUS.post(event);
    }
}
