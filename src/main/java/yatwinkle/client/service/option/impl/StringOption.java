package yatwinkle.client.service.option.impl;

import com.typesafe.config.Config;
import yatwinkle.client.service.option.AbstractOption;
import java.util.Objects;
import java.util.function.Predicate;

public class StringOption extends AbstractOption<String> {

    private final Predicate<String> validator;

    public StringOption(String id, String name, String description, String defaultValue) {
        this(id, name, description, defaultValue, s -> true);
    }

    public StringOption(String id, String name, String description, String defaultValue, Predicate<String> validator) {
        super(id, name, description, defaultValue);
        this.validator = validator;
    }

    @Override
    protected void setValueInternal(String newValue) {
        if (newValue != null && !Objects.equals(this.value, newValue) && validator.test(newValue)) {
            this.value = newValue;
            notifyListeners(newValue);
        }
    }

    @Override
    public Object toConfigValue() {
        return value;
    }

    @Override
    public void fromConfig(Config config, String path) {
        if (config.hasPath(path)) {
            setValueInternal(config.getString(path));
        }
    }
}
