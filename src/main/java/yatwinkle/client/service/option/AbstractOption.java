package yatwinkle.client.service.option;

import com.typesafe.config.Config;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

public abstract class AbstractOption<T> implements Supplier<T> {

    protected final String id;
    protected final String name;
    protected final String description;
    protected T value;
    protected final T defaultValue;

    private List<Consumer<T>> listeners;
    private Supplier<Boolean> visibility;

    protected AbstractOption(String id, String name, String description, T defaultValue) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.defaultValue = defaultValue;
        this.value = defaultValue;
    }

    public void set(T newValue) {
        if (newValue != null) {
            setValueInternal(newValue);
        }
    }

    protected abstract void setValueInternal(T newValue);

    public T get() {
        return value;
    }

    public void onChange(Consumer<T> listener) {
        if (listeners == null) {
            listeners = new ArrayList<>(1); // Обычно 1 слушателя достаточно
        }
        listeners.add(listener);
    }

    protected void notifyListeners(T newValue) {
        if (listeners != null) {
            for (Consumer<T> listener : listeners) {
                listener.accept(newValue);
            }
        }
    }

    public AbstractOption<T> visible(Supplier<Boolean> visibility) {
        this.visibility = visibility;
        return this;
    }

    public boolean isVisible() {
        return visibility == null || visibility.get();
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public T getDefaultValue() { return defaultValue; }

    public abstract Object toConfigValue();
    public abstract void fromConfig(Config config, String path);
}
