package yatwinkle.client.service.config;

import com.typesafe.config.*;
import yatwinkle.client.feature.hud.HudElement;
import yatwinkle.client.feature.module.Module;
import yatwinkle.client.helper.ClientLogger;
import yatwinkle.client.service.hud.HudManager;
import yatwinkle.client.service.module.Modules;
import yatwinkle.client.service.setting.AbstractOption;
import yatwinkle.client.service.setting.impl.*;

import java.awt.*;
import java.util.*;
import java.util.List;

public record ConfigSerializer(Modules modules, HudManager hudManager) implements ClientLogger {

    private static final String SETTINGS_KEY = "settings";
    private static final String ENABLED_KEY = "enabled";
    private static final String KEYBIND_KEY = "key";
    private static final String MODULES_BLOCK = "modules";
    private static final String HUD_BLOCK = "hud";
    private static final String X_KEY = "x";
    private static final String Y_KEY = "y";

    public Config serialize() {
        Map<String, Object> rootMap = new LinkedHashMap<>();

        Map<String, Object> modulesMap = new LinkedHashMap<>();
        for (Module module : modules.getAll()) {
            try {
                modulesMap.put(module.getId(), serializeModule(module));
            } catch (Exception e) {
                error("Failed to serialize module: " + module.getId(), e);
            }
        }
        rootMap.put(MODULES_BLOCK, modulesMap);

        Map<String, Object> hudMap = new LinkedHashMap<>();
        for (HudElement element : hudManager.getElements()) {
            try {
                Map<String, Object> elementData = new LinkedHashMap<>();
                elementData.put(X_KEY, element.getX());
                elementData.put(Y_KEY, element.getY());
                hudMap.put(element.getName(), elementData);
            } catch (Exception e) {
                error("Failed to serialize HUD element: " + element.getName(), e);
            }
        }
        if (!hudMap.isEmpty()) {
            rootMap.put(HUD_BLOCK, hudMap);
        }

        return ConfigFactory.parseMap(rootMap);
    }

    private Map<String, Object> serializeModule(Module module) {
        Map<String, Object> moduleData = new LinkedHashMap<>();
        moduleData.put(ENABLED_KEY, module.isActive());
        moduleData.put(KEYBIND_KEY, module.getKey());

        Map<String, Object> settingsData = new LinkedHashMap<>();
        for (AbstractOption<?> option : module.getSettings()) {
            Object serializedValue = serializeOption(option);
            if (serializedValue != null) {
                settingsData.put(option.getId(), serializedValue);
            }
        }

        if (!settingsData.isEmpty()) {
            moduleData.put(SETTINGS_KEY, settingsData);
        }
        return moduleData;
    }

    private Object serializeOption(AbstractOption<?> option) {
        return switch (option) {
            case BoolOption o -> o.getAsBoolean();
            case IntOption o -> o.getAsInt();
            case DoubleOption o -> o.getAsDouble();
            case StringOption o -> o.get();
            case ColorOption o -> o.getInt();
            case EnumOption<?> o -> o.get().name();
            case MultiEnumOption<?> o -> o.get().stream().map(Enum::name).toList();
            default -> null;
        };
    }

    public void deserialize(Config config) {
        if (config.hasPath(MODULES_BLOCK)) {
            Config modulesConfig = config.getConfig(MODULES_BLOCK);
            for (Module module : modules.getAll()) {
                try {
                    String id = module.getId();
                    if (modulesConfig.hasPath(id)) {
                        applyModuleConfig(module, modulesConfig.getConfig(id));
                    }
                } catch (Exception e) {
                    error("Error loading config for module: " + module.getId(), e);
                }
            }
        }

        if (config.hasPath(HUD_BLOCK)) {
            Config hudConfig = config.getConfig(HUD_BLOCK);
            for (HudElement element : hudManager.getElements()) {
                try {
                    String name = element.getName();
                    if (hudConfig.hasPath(name)) {
                        Config elementConfig = hudConfig.getConfig(name);
                        if (elementConfig.hasPath(X_KEY)) element.setX((float) elementConfig.getDouble(X_KEY));
                        if (elementConfig.hasPath(Y_KEY)) element.setY((float) elementConfig.getDouble(Y_KEY));
                    }
                } catch (Exception e) {
                    error("Error loading HUD config for element: " + element.getName(), e);
                }
            }
        }
    }

    private void applyModuleConfig(Module module, Config mc) {
        if (mc.hasPath(ENABLED_KEY)) module.setState(mc.getBoolean(ENABLED_KEY));
        if (mc.hasPath(KEYBIND_KEY)) module.setKey(mc.getInt(KEYBIND_KEY));
        if (mc.hasPath(SETTINGS_KEY)) {
            Config settings = mc.getConfig(SETTINGS_KEY);
            for (AbstractOption<?> opt : module.getSettings()) {
                if (settings.hasPath(opt.getId())) {
                    deserializeOption(opt, settings, opt.getId());
                }
            }
        }
    }

    private void deserializeOption(AbstractOption<?> option, Config config, String key) {
        try {
            switch (option) {
                case BoolOption o -> o.set(config.getBoolean(key));
                case IntOption o -> o.set(config.getInt(key));
                case DoubleOption o -> o.set(config.getDouble(key));
                case StringOption o -> o.set(config.getString(key));
                case ColorOption o -> o.set(new Color(config.getInt(key), true));
                case EnumOption<?> o -> deserializeEnum(o, config.getString(key));
                case MultiEnumOption<?> o -> deserializeMultiEnum(o, config.getStringList(key));
                default -> {
                }
            }
        } catch (Exception e) {
            error("Failed to deserialize option: " + key, e);
        }
    }

    private <T extends Enum<T>> void deserializeEnum(EnumOption<T> option, String name) {
        try {
            option.set(Enum.valueOf(option.get().getDeclaringClass(), name));
        } catch (IllegalArgumentException e) {
            warn("Invalid enum value for " + option.getId() + ": " + name);
        }
    }

    private <T extends Enum<T>> void deserializeMultiEnum(MultiEnumOption<T> option, List<String> names) {
        Class<T> enumClass = option.getEnumClass();
        Set<T> values = EnumSet.noneOf(enumClass);
        for (String name : names) {
            try {
                values.add(Enum.valueOf(enumClass, name));
            } catch (IllegalArgumentException e) {
                warn("Invalid multi-enum value: " + name);
            }
        }
        option.set(values);
    }
}
