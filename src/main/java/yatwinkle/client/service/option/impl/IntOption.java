package yatwinkle.client.service.option.impl;

import com.typesafe.config.Config;
import yatwinkle.client.service.option.AbstractOption;
import java.util.function.IntSupplier;

public class IntOption extends AbstractOption<Integer> implements IntSupplier {

    private final int min, max, step;

    public IntOption(String id, String name, String description, int defaultValue, int min, int max, int step) {
        super(id, name, description, defaultValue);
        this.min = min;
        this.max = max;
        this.step = step;
        this.value = clamp(defaultValue);
    }

    @Override
    protected void setValueInternal(Integer newValue) {
        int clamped = clamp(newValue);
        if (this.value != clamped) {
            this.value = clamped;
            notifyListeners(clamped);
        }
    }

    private int clamp(int val) {
        if (step > 0) {
            val = min + Math.round((float) (val - min) / step) * step;
        }
        return Math.min(max, Math.max(min, val));
    }

    @Override
    public int getAsInt() {
        return value;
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

    public int getMin() { return min; }
    public int getMax() { return max; }
    public int getStep() { return step; }
}
