package yatwinkle.client.service.config;

import com.typesafe.config.Config;
import com.typesafe.config.ConfigFactory;
import com.typesafe.config.ConfigRenderOptions;
import net.fabricmc.loader.api.FabricLoader;
import yatwinkle.client.helper.ClientLogger;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.regex.Pattern;
import java.util.stream.Stream;

public final class Configurable implements ClientLogger, AutoCloseable {

    private static final String DEFAULT_CONFIG = "default";
    private static final String EXTENSION = ".conf";
    private static final Pattern VALID_CONFIG_NAME = Pattern.compile("^[a-zA-Z0-9_-]+$");

    private static final ConfigRenderOptions RENDER_OPTIONS = ConfigRenderOptions.defaults()
            .setOriginComments(false)
            .setComments(true)
            .setFormatted(true)
            .setJson(false);

    private final Path configDir;
    private final ExecutorService ioExecutor;
    private final AtomicBoolean dirty = new AtomicBoolean(false);

    private final List<IConfigurable> configurables = new CopyOnWriteArrayList<>();

    public Configurable() {
        this.configDir = FabricLoader.getInstance().getConfigDir().resolve("yatwinkle");

        try {
            Files.createDirectories(configDir);
        } catch (IOException e) {
            error("Failed to create config directory!", e);
        }

        this.ioExecutor = Executors.newSingleThreadExecutor(r -> {
            Thread thread = new Thread(r, "Yatwinkle-Config-IO");
            thread.setDaemon(true);
            return thread;
        });
    }

    public void register(IConfigurable IConfigurable) {
        this.configurables.add(IConfigurable);
    }

    public void init() {
        loadConfig(DEFAULT_CONFIG);
    }

    public void loadConfig(String name) {
        if (!isValidConfigName(name)) {
            error("Invalid config name: " + name);
            return;
        }

        Path path = getPath(name);
        if (!Files.exists(path)) {
            if (!DEFAULT_CONFIG.equals(name)) {
                error("Config file not found: " + name);
            }
            return;
        }

        try {
            Config loadedConfig = ConfigFactory.parseFile(path.toFile());

            for (IConfigurable IConfigurable : configurables) {
                String section = IConfigurable.getName();
                if (loadedConfig.hasPath(section)) {
                    try {
                        IConfigurable.load(loadedConfig.getConfig(section));
                    } catch (Exception e) {
                        error("Failed to load section: " + section, e);
                    }
                }
            }

            dirty.set(false);

        } catch (Exception e) {
            error("Failed to parse config file: " + name, e);
        }
    }

    public void saveConfig(String name) {
        if (!isValidConfigName(name)) {
            error("Invalid config name: " + name);
            return;
        }

        Map<String, Object> rootMap = new LinkedHashMap<>();

        for (IConfigurable IConfigurable : configurables) {
            try {
                Object data = IConfigurable.save();
                if (data != null) {
                    rootMap.put(IConfigurable.getName(), data);
                }
            } catch (Exception e) {
                error("Failed to save section: " + IConfigurable.getName(), e);
            }
        }

        Config snapshot = ConfigFactory.parseMap(rootMap);

        CompletableFuture.runAsync(() -> writeConfigToFile(name, snapshot), ioExecutor)
                .exceptionally(ex -> {
                    error("Failed to save config: " + name, ex);
                    return null;
                })
                .thenRun(() -> dirty.set(false));
    }

    public void saveDefaultConfig() {
        saveConfig(DEFAULT_CONFIG);
    }

    public List<String> listConfigs() {
        if (!Files.exists(configDir)) return Collections.emptyList();
        try (Stream<Path> stream = Files.list(configDir)) {
            return stream
                    .filter(p -> p.toString().endsWith(EXTENSION))
                    .map(p -> p.getFileName().toString().replace(EXTENSION, ""))
                    .filter(this::isValidConfigName)
                    .sorted()
                    .toList();
        } catch (IOException e) {
            error("Failed to list configs", e);
            return Collections.emptyList();
        }
    }

    public void markDirty() {
        dirty.set(true);
    }

    public boolean isDirty() {
        return dirty.get();
    }

    @Override
    public void close() {
        if (isDirty()) {
            saveDefaultConfig();
        }

        ioExecutor.shutdown();
        try {
            if (!ioExecutor.awaitTermination(2, TimeUnit.SECONDS)) {
                ioExecutor.shutdownNow();
            }
        } catch (InterruptedException e) {
            ioExecutor.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }

    private boolean isValidConfigName(String name) {
        return name != null && VALID_CONFIG_NAME.matcher(name).matches();
    }

    private void writeConfigToFile(String name, Config config) {
        try {
            String rendered = config.root().render(RENDER_OPTIONS);
            Path targetPath = getPath(name);
            Path tempPath = targetPath.resolveSibling(targetPath.getFileName() + ".tmp");

            Files.writeString(tempPath, rendered, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
            Files.move(tempPath, targetPath, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new RuntimeException("Failed to write config file: " + name, e);
        }
    }

    private Path getPath(String name) {
        String safeName = name.endsWith(EXTENSION) ? name : name + EXTENSION;
        return configDir.resolve(safeName);
    }
}
