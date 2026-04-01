package yatwinkle.client.feature.module.player;

import org.lwjgl.glfw.GLFW;
import yatwinkle.client.feature.event.client.EventKey;
import yatwinkle.client.feature.event.network.EventPlayerTick;
import yatwinkle.client.helper.IMinecraft;
import yatwinkle.client.service.event.Listener;
import yatwinkle.client.service.module.Category;
import yatwinkle.client.feature.module.Module;
import yatwinkle.client.service.option.impl.BoolOption;
import yatwinkle.client.service.option.impl.KeyOption;
import yatwinkle.injection.mixin.accessor.ClientPlayerEntityAccessor;

public class ModuleAutoSprint extends Module implements IMinecraft {

    private final KeyOption keyOption = key("TestKey", "Key", "Key desc", GLFW.GLFW_KEY_H);

    public ModuleAutoSprint() {
        super("AutoSprint", "Auto Sprint", Category.MOVEMENT, GLFW.GLFW_KEY_X, true);
    }

//    @SuppressWarnings("unused")
//    private final Listener<EventKey> onKey = listen(new Listener<>(EventKey.class, event -> {
//        if (IMinecraft.nullCheck()) return;
//        info(event.key() + " -- " + keyOption.get());
//
//        if (event.key() == keyOption.get())
//            info("key " + keyOption.get() + " pressed");
//    }));

    @Override
    public void onDisable() {
        if (client.player != null)
            client.player.setSprinting(false);
        super.onDisable();
    }
}
