package yatwinkle;

import net.fabricmc.api.ClientModInitializer;
import yatwinkle.client.service.command.Commands;
import yatwinkle.client.service.config.Configurable;
import yatwinkle.client.service.hud.Hud;
import yatwinkle.client.service.island.Island;
import yatwinkle.client.service.module.Modules;
import yatwinkle.client.service.spot.Spots;

public class ClientMain implements ClientModInitializer {

    private static ClientMain instance;

    private Modules modules;
    private Hud hud;
    private Commands commands;
    private Configurable configurable;
    private Spots spots;
    private Island island;

    @Override
    public void onInitializeClient() {
        instance = this;

        this.modules = new Modules();
        this.island = new Island();
        this.hud = new Hud();
        this.commands = new Commands();
        this.spots = new Spots();

        this.configurable = new Configurable(this.modules, this.hud);

        this.modules.init();
        this.hud.init();
        this.commands.init();
        this.spots.init();
        this.configurable.init();
    }

    public static ClientMain instance() { return instance; }

    public Modules modules() { return modules; }
    public Hud hud() { return hud; }
    public Commands commands() { return commands; }
    public Configurable configurable() { return configurable; }
    public Spots spots() { return spots; }
    public Island island() { return island; }
}
