package yatwinkle.client.service.option;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

public final class ListenerSupport<T> {
    private final List<Consumer<T>> listeners = new ArrayList<>();
    private boolean notifying = false;

    public void add(Consumer<T> listener) {
        Objects.requireNonNull(listener, "Listener cannot be null");
        if (!listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    public boolean remove(Consumer<T> listener) {
        return listeners.remove(listener);
    }

    public void notify(T value) {
        if (listeners.isEmpty()) return;

        notifying = true;
        try {
            List<Consumer<T>> snapshot = new ArrayList<>(listeners);
            for (int i = snapshot.size() - 1; i >= 0; i--) {
                try {
                    snapshot.get(i).accept(value);
                } catch (Exception ignored) {}
            }
        } finally {
            notifying = false;
        }
    }

    public boolean hasListeners() {
        return !listeners.isEmpty();
    }

    public void clear() {
        listeners.clear();
    }

    public boolean isNotifying() {
        return notifying;
    }
}
