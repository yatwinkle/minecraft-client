package yatwinkle.injection.wrapper.client;

import yatwinkle.client.feature.event.client.EventKey;
import yatwinkle.client.helper.player.AFKHelper;
import yatwinkle.client.service.event.EventBus;

public class MouseWrapper {

    public static void onKey(int key, int action, int modifiers) {
        AFKHelper.onActivity();

        EventKey event = new EventKey(key, action, 0, modifiers, EventKey.KeyType.MOUSE);
        EventBus.BUS.post(event);
    }
}
