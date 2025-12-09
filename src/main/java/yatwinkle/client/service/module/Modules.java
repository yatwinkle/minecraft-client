package yatwinkle.client.service.module;

import com.typesafe.config.Config;
import yatwinkle.client.feature.event.client.EventKeyboardKey;
import yatwinkle.client.feature.module.Module;
import yatwinkle.client.feature.module.player.*;
import yatwinkle.client.service.config.IConfigurable;
import yatwinkle.client.service.event.AtomicBus;
import yatwinkle.client.service.event.Listener;
import yatwinkle.client.service.option.AbstractOption;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

public class Modules implements IConfigurable {

    private final Map<String, Module> modulesById = new ConcurrentHashMap<>();
    private final Map<Class<? extends Module>, yatwinkle.client.feature.module.Module> modulesByClass = new ConcurrentHashMap<>();
    private final Map<Integer, List<Module>> modulesByKey = new ConcurrentHashMap<>();

    private volatile Collection<Module> cachedModulesView;

    public Modules() {
        register(new ModuleAutoSprint());
    }

    public void init() {
        AtomicBus.BUS.subscribe(new Listener<>(EventKeyboardKey.class, event -> {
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
        if (modulesById.putIfAbsent(module.getId(), module) != null) {
            throw new IllegalArgumentException("Duplicate module id: " + module.getId());
        }

        modulesByClass.put(module.getClass(), module);
        int initialKey = module.getKey();
        if (initialKey != 0) {
            addToKeyMap(module, initialKey);
        }

        module.setKeyChangeCallback(this::onModuleKeyChange);
        cachedModulesView = null;

        if (module.isActive()) {
            module.setState(true);
        }
    }

    private void onModuleKeyChange(Module module, int oldKey, int newKey) {
        if (oldKey != 0) removeFromKeyMap(module, oldKey);
        if (newKey != 0) addToKeyMap(module, newKey);
    }

    private void addToKeyMap(Module module, int key) {
        modulesByKey.computeIfAbsent(key, k -> new CopyOnWriteArrayList<>()).add(module);
    }

    private void removeFromKeyMap(Module module, int key) {
        modulesByKey.computeIfPresent(key, (k, list) -> {
            list.remove(module);
            return list.isEmpty() ? null : list;
        });
    }

    @SuppressWarnings("unchecked")
    public <T extends Module> T getByClass(Class<T> clazz) {
        return (T) modulesByClass.get(clazz);
    }

    public Module getById(String id) {
        return modulesById.get(id);
    }

    public Collection<Module> getAll() {
        Collection<Module> view = cachedModulesView;
        if (view == null) {
            view = Collections.unmodifiableCollection(modulesById.values());
            cachedModulesView = view;
        }
        return view;
    }

    @Override
    public String getName() { return "modules"; }

    @Override
    public Object save() {
        Map<String, Object> map = new LinkedHashMap<>();
        for (Module module : getAll()) {
            Map<String, Object> data = new LinkedHashMap<>();
            data.put("enabled", module.isActive());
            data.put("key", module.getKey());

            Map<String, Object> settings = new LinkedHashMap<>();
            for (AbstractOption<?> opt : module.getSettings()) {
                settings.put(opt.getId(), opt.toConfigValue());
            }
            if (!settings.isEmpty()) data.put("settings", settings);

            map.put(module.getId(), data);
        }
        return map;
    }

    @Override
    public void load(Config config) {
        for (Module module : getAll()) {
            if (!config.hasPath(module.getId())) continue;
            Config cfg = config.getConfig(module.getId());

            if (cfg.hasPath("enabled")) module.setState(cfg.getBoolean("enabled"));
            if (cfg.hasPath("key")) module.setKey(cfg.getInt("key"));

            if (cfg.hasPath("settings")) {
                Config s = cfg.getConfig("settings");

                for (AbstractOption<?> opt : module.getSettings()) {
                    opt.fromConfig(s, opt.getId());
                }
            }
        }
    }
}
