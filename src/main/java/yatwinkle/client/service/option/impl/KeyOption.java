package yatwinkle.client.service.option.impl;

import com.typesafe.config.Config;
import yatwinkle.client.service.option.AbstractOption;

public class KeyOption extends AbstractOption<Integer> {

    private int value;
    private boolean listening;

    public KeyOption(String id, String name, String description, int defaultKey) {
        super(id, name, description, defaultKey);
        this.value = defaultKey;
        this.listening = false;
    }

    public int getKey() {
        return value;
    }

    public boolean matches(int key) {
        return value != 0 && value == key;
    }

    public boolean matchesMouse(int button) {
        return value != 0 && value == -(button + 100);
    }

    public void setListening(boolean listening) {
        this.listening = listening;
    }

    public boolean isListening() {
        return listening;
    }

    @Override
    public Integer get() {
        return value;
    }

    @Override
    protected void setValueInternal(Integer newValue) {
        int val = newValue != null ? newValue : 0;
        if (this.value == val) return;

        this.value = val;
        this.listening = false;
        notifyListeners(val);
    }

    @Override
    public Object toConfigValue() {
        return value;
    }

    @Override
    public void fromConfig(Config config, String key) {
        if (config.hasPath(key)) {
            this.value = config.getInt(key);
        }
    }
}
