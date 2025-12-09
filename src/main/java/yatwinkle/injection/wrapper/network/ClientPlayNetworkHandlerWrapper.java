package yatwinkle.injection.wrapper.network;

import yatwinkle.client.feature.event.network.ChatEvent;
import yatwinkle.client.service.event.EventBus;

public class ClientPlayNetworkHandlerWrapper {

    public static boolean onSendChatMessage(String message) {
        ChatEvent event = new ChatEvent(message);
        EventBus.BUS.post(event);
        return event.isCancelled();
    }
}
