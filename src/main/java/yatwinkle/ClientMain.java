package yatwinkle;

import net.fabricmc.api.ClientModInitializer;
import yatwinkle.client.service.command.CommandManager;
import yatwinkle.client.service.config.ConfigManager;
import yatwinkle.client.service.hud.HudManager;
import yatwinkle.client.service.module.Modules;

public class ClientMain implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        Modules.init();
        HudManager.init();
        CommandManager.init();
        ConfigManager.init(Modules.get(), HudManager.get());
    }
}
