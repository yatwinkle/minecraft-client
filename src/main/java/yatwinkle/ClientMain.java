package yatwinkle;

import net.fabricmc.api.ClientModInitializer;
import yatwinkle.client.service.command.Commands;
import yatwinkle.client.service.config.Configurable;
import yatwinkle.client.service.hud.Hud;
import yatwinkle.client.service.module.Modules;

public class ClientMain implements ClientModInitializer {

    private static ClientMain instance;

    private Modules modules;
    private Hud hud;
    private Commands commands;
    private Configurable configurable;

    @Override
    public void onInitializeClient() {
        instance = this;

        this.modules = new Modules();
        this.hud = new Hud();
        this.commands = new Commands();
        this.configurable = new Configurable();

        this.modules.init();
        this.hud.init();
        this.commands.init();
        this.configurable.register(this.modules);
        this.configurable.register(this.hud);
        this.configurable.init();
    }

    public static ClientMain get() { return instance; }
    public Modules modules() { return modules; }
    public Hud hud() { return hud; }
    public Commands commands() { return commands; }
    public Configurable config() { return configurable; }
}
