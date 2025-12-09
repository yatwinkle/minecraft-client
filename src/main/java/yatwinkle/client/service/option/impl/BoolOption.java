package yatwinkle.client.service.option.impl;

import java.util.function.BooleanSupplier;

import com.typesafe.config.Config;
import yatwinkle.client.service.option.AbstractOption;

public class BoolOption extends AbstractOption<Boolean> implements BooleanSupplier {
    private boolean value;

    public BoolOption(String id, String name, String description, boolean defaultValue) {
        super(id, name, description, defaultValue);
        this.value = defaultValue;
    }

    public void toggle() {
        setValueInternal(!value);
    }

    @Override
    public boolean getAsBoolean() {
        return value;
    }

    @Override
    public Boolean get() {
        return value;
    }

    @Override
    public void setValueInternal(Boolean newValue) {
        boolean val = newValue;
        if (this.value == val) return;

        this.value = val;
        notifyListeners(val);
    }

    @Override
    public Object toConfigValue() {
        return value;
    }

    @Override
    public void fromConfig(Config config, String key) {
        if (config.hasPath(key)) {
            this.value = config.getBoolean(key);
        }
    }
}
