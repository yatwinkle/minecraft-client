package yatwinkle.client.service.module;

import com.typesafe.config.Config;
import com.typesafe.config.ConfigException;
import yatwinkle.client.feature.event.client.EventKeyboardKey;
import yatwinkle.client.feature.module.Module;
import yatwinkle.client.feature.module.player.*;
import yatwinkle.client.feature.module.render.ModuleMarker;
import yatwinkle.client.service.event.EventBus;
import yatwinkle.client.service.event.Listener;
import yatwinkle.client.service.option.AbstractOption;

import java.util.*;

public class Modules {
    private final Map<String, Module> modulesById = new LinkedHashMap<>();
    private final Map<Class<?>, Module> modulesByClass = new LinkedHashMap<>();
    private final Map<Integer, List<Module>> modulesByKey = new HashMap<>();

    public Modules() {
        register(new ModuleAutoSprint());
        register(new ModuleMarker());
    }

    public void init() {
        EventBus.BUS.subscribe(new Listener<>(EventKeyboardKey.class, event -> {
            if (event.action() != 1 || event.key() == 0) return;

            List<Module> modules = modulesByKey.get(event.key());
            if (modules != null) {
                for (Module module : modules) {
                    module.toggle();
                }
            }
        }));
    }

    private void register(Module module) {
        if (modulesById.containsKey(module.getId())) {
            throw new IllegalArgumentException("Duplicate module id: " + module.getId());
        }

        modulesById.put(module.getId(), module);
        modulesByClass.put(module.getClass(), module);

        int initialKey = module.getKey();
        if (initialKey != 0) {
            addToKeyMap(module, initialKey);
        }

        module.setKeyChangeCallback(this::onModuleKeyChange);

        if (module.isActive()) {
            module.setState(true);
        }
    }

    private void onModuleKeyChange(Module module, int oldKey, int newKey) {
        if (oldKey != 0) removeFromKeyMap(module, oldKey);
        if (newKey != 0) addToKeyMap(module, newKey);
    }

    private void addToKeyMap(Module module, int key) {
        modulesByKey.computeIfAbsent(key, k -> new ArrayList<>()).add(module);
    }

    private void removeFromKeyMap(Module module, int key) {
        List<Module> list = modulesByKey.get(key);
        if (list != null) {
            list.remove(module);
            if (list.isEmpty()) {
                modulesByKey.remove(key);
            }
        }
    }

    @SuppressWarnings("unchecked")
    public <T extends Module> T getByClass(Class<T> clazz) {
        return (T) modulesByClass.get(clazz);
    }

    public Module getById(String id) {
        return modulesById.get(id);
    }

    public Collection<Module> getAll() {
        return Collections.unmodifiableCollection(modulesById.values());
    }

    public Object save() {
        Map<String, Object> map = new LinkedHashMap<>();

        for (Module module : modulesById.values()) {
            Map<String, Object> data = new LinkedHashMap<>();
            data.put("enabled", module.isActive());
            data.put("key", module.getKey());

            Map<String, Object> settings = new LinkedHashMap<>();
            for (AbstractOption<?> opt : module.getSettings()) {
                settings.put(opt.getId(), opt.toConfigValue());
            }

            if (!settings.isEmpty()) {
                data.put("settings", settings);
            }

            map.put(module.getId(), data);
        }

        return map;
    }

    public void load(Config config) {
        for (Module module : modulesById.values()) {
            if (!config.hasPath(module.getId())) continue;

            try {
                Config cfg = config.getConfig(module.getId());

                if (cfg.hasPath("enabled")) {
                    boolean enabled = cfg.getBoolean("enabled");
                    module.setState(enabled);
                }

                if (cfg.hasPath("key")) {
                    int key = cfg.getInt("key");
                    if (key >= 0) {
                        module.setKey(key);
                    }
                }

                if (cfg.hasPath("settings")) {
                    Config settingsConfig = cfg.getConfig("settings");
                    for (AbstractOption<?> opt : module.getSettings()) {
                        try {
                            opt.fromConfig(settingsConfig, opt.getId());
                        } catch (ConfigException ignored) {}
                    }
                }
            } catch (Exception ignored) {}
        }
    }
}
