package yatwinkle.client.service.option.impl;

import com.typesafe.config.Config;
import yatwinkle.client.service.option.AbstractOption;

public class KeyOption extends AbstractOption<Integer> {

    public KeyOption(String id, String name, String description, int defaultKey) {
        super(id, name, description, defaultKey);
    }

    @Override
    protected void setValueInternal(Integer newValue) {
        int val = newValue == null ? 0 : newValue;
        if (this.value != val) {
            this.value = val;
            notifyListeners(val);
        }
    }

    public boolean matches(int key) {
        return value != 0 && value == key;
    }

    public boolean matchesMouse(int button) {
        return value != 0 && value == -(button + 100);
    }

    @Override
    public Object toConfigValue() {
        return value;
    }

    @Override
    public void fromConfig(Config config, String path) {
        if (config.hasPath(path)) {
            setValueInternal(config.getInt(path));
        }
    }
}
