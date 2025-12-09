package yatwinkle.client.service.option.impl;

import com.typesafe.config.Config;
import yatwinkle.client.service.option.AbstractOption;
import java.util.*;
import java.util.stream.Collectors;

public class MultiEnumOption<T extends Enum<T>> extends AbstractOption<Set<T>> {

    private final Class<T> enumClass;
    private final T[] constants;
    private long bitMask;

    @SafeVarargs
    public MultiEnumOption(String id, String name, String description, T... defaults) {
        super(id, name, description, Collections.emptySet());
        this.enumClass = defaults[0].getDeclaringClass();
        this.constants = enumClass.getEnumConstants();

        if (constants.length > 64) throw new IllegalArgumentException("Too many enum constants for long mask");

        for (T def : defaults) {
            bitMask |= (1L << def.ordinal());
        }

        this.value = maskToSet(bitMask);
    }

    public boolean is(T variant) {
        return (bitMask & (1L << variant.ordinal())) != 0;
    }

    public void toggle(T variant) {
        setMaskInternal(bitMask ^ (1L << variant.ordinal()));
    }

    @Override
    protected void setValueInternal(Set<T> newValue) {
        long newMask = 0;
        for (T v : newValue) newMask |= (1L << v.ordinal());
        setMaskInternal(newMask);
    }

    private void setMaskInternal(long newMask) {
        if (this.bitMask != newMask) {
            this.bitMask = newMask;
            this.value = maskToSet(newMask);
            notifyListeners(this.value);
        }
    }

    private Set<T> maskToSet(long mask) {
        if (mask == 0) return Collections.emptySet();
        EnumSet<T> set = EnumSet.noneOf(enumClass);
        for (int i = 0; i < constants.length; i++) {
            if ((mask & (1L << i)) != 0) {
                set.add(constants[i]);
            }
        }
        return Collections.unmodifiableSet(set);
    }

    @Override
    public Object toConfigValue() {
        return value.stream().map(Enum::name).collect(Collectors.toList());
    }

    @Override
    public void fromConfig(Config config, String path) {
        if (config.hasPath(path)) {
            try {
                List<String> names = config.getStringList(path);
                long newMask = 0;
                for (String name : names) {
                    try {
                        newMask |= (1L << Enum.valueOf(enumClass, name).ordinal());
                    } catch (IllegalArgumentException ignored) {}
                }
                setMaskInternal(newMask);
            } catch (Exception ignored) {}
        }
    }
}
