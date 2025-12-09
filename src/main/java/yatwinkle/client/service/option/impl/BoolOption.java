package yatwinkle.client.service.option.impl;

import com.typesafe.config.Config;
import yatwinkle.client.service.option.AbstractOption;
import java.util.function.BooleanSupplier;

public class BoolOption extends AbstractOption<Boolean> implements BooleanSupplier {

    public BoolOption(String id, String name, String description, boolean defaultValue) {
        super(id, name, description, defaultValue);
    }

    public void toggle() {
        setValueInternal(!value);
    }

    @Override
    protected void setValueInternal(Boolean newValue) {
        if (this.value != newValue) {
            this.value = newValue;
            notifyListeners(newValue);
        }
    }

    @Override
    public boolean getAsBoolean() {
        return value;
    }

    @Override
    public Object toConfigValue() {
        return value;
    }

    @Override
    public void fromConfig(Config config, String path) {
        if (config.hasPath(path)) {
            setValueInternal(config.getBoolean(path));
        }
    }
}
