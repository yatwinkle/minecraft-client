package yatwinkle.client.service.option.impl;

import com.typesafe.config.Config;
import yatwinkle.client.service.option.AbstractOption;
import java.util.function.DoubleSupplier;

public class DoubleOption extends AbstractOption<Double> implements DoubleSupplier {

    private final double min, max, step;

    public DoubleOption(String id, String name, String description, double defaultValue, double min, double max, double step) {
        super(id, name, description, defaultValue);
        this.min = min;
        this.max = max;
        this.step = step;
        this.value = clamp(defaultValue);
    }

    @Override
    protected void setValueInternal(Double newValue) {
        double clamped = clamp(newValue);
        if (Double.compare(this.value, clamped) != 0) {
            this.value = clamped;
            notifyListeners(clamped);
        }
    }

    private double clamp(double val) {
        if (step > 0) {
            val = min + Math.round((val - min) / step) * step;
        }
        return Math.min(max, Math.max(min, val));
    }

    @Override
    public double getAsDouble() {
        return value;
    }

    @Override
    public Object toConfigValue() {
        return value;
    }

    @Override
    public void fromConfig(Config config, String path) {
        if (config.hasPath(path)) {
            setValueInternal(config.getDouble(path));
        }
    }

    public double getMin() { return min; }
    public double getMax() { return max; }
    public double getStep() { return step; }
}
