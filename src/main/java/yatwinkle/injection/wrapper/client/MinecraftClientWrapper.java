package yatwinkle.injection.wrapper.client;

import yatwinkle.ClientMain;
import yatwinkle.client.service.config.Configurable;
import yatwinkle.client.service.render.renderers.impl.BuiltDualKawase;

public class MinecraftClientWrapper {

    public static void onDisconnect() {
        Configurable manager = ClientMain.instance().configurable();

        if (manager != null) {
            manager.saveDefaultConfig();
        }
    }

    public static void onResolutionChanged() {
        BuiltDualKawase.blur.onResolutionChanged();
    }
}
