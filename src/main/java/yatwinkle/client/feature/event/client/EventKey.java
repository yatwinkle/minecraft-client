package yatwinkle.client.feature.event.client;

import yatwinkle.client.service.event.Event;

public record EventKey(int key, int action, int scanCode, int modifiers, KeyType keyType) implements Event {

    public enum KeyType {
        KEYBOARD,
        MOUSE,
    }
}