package yatwinkle;

import net.fabricmc.api.ClientModInitializer;
import yatwinkle.client.service.command.Commands;
import yatwinkle.client.service.config.ConfigManager;
import yatwinkle.client.service.hud.Hud;
import yatwinkle.client.service.module.Modules;

public class ClientMain implements ClientModInitializer {

    private static ClientMain instance;

    private Modules modules;
    private Hud hud;
    private Commands commands;
    private ConfigManager configManager;

    @Override
    public void onInitializeClient() {
        instance = this;

        this.modules = new Modules();
        this.hud = new Hud();
        this.commands = new Commands();
        this.configManager = new ConfigManager(this.modules, this.hud);

        this.modules.init();
        this.hud.init();
        this.commands.init();
        this.configManager.init();
    }

    public static ClientMain get() { return instance; }
    public Modules modules() { return modules; }
    public Hud hud() { return hud; }
    public Commands commands() { return commands; }
    public ConfigManager config() { return configManager; }
}
