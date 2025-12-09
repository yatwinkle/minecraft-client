package yatwinkle.client.service.option.impl;

import com.typesafe.config.Config;
import yatwinkle.client.service.option.AbstractOption;

public class EnumOption<T extends Enum<T>> extends AbstractOption<T> {

    private final T[] values;

    public EnumOption(String id, String name, String description, T defaultValue) {
        super(id, name, description, defaultValue);
        this.values = defaultValue.getDeclaringClass().getEnumConstants();
    }

    @Override
    protected void setValueInternal(T newValue) {
        if (this.value != newValue) {
            this.value = newValue;
            notifyListeners(newValue);
        }
    }

    public void next() {
        int nextIndex = (value.ordinal() + 1) % values.length;
        setValueInternal(values[nextIndex]);
    }

    public void previous() {
        int prevIndex = (value.ordinal() - 1 + values.length) % values.length;
        setValueInternal(values[prevIndex]);
    }

    public boolean is(T variant) {
        return value == variant;
    }

    public T[] getValues() {
        return values;
    }

    @Override
    public Object toConfigValue() {
        return value.name();
    }

    @Override
    public void fromConfig(Config config, String path) {
        if (config.hasPath(path)) {
            try {
                String name = config.getString(path);
                setValueInternal(Enum.valueOf(value.getDeclaringClass(), name));
            } catch (IllegalArgumentException | NullPointerException ignored) {}
        }
    }
}
