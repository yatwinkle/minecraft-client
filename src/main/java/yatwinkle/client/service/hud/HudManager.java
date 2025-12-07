package yatwinkle.client.service.hud;

import org.lwjgl.glfw.GLFW;
import yatwinkle.client.feature.event.client.EventKeyboardKey;
import yatwinkle.client.feature.event.hud.EventInGameHud;
import yatwinkle.client.feature.hud.HudElement;
import yatwinkle.client.feature.hud.element.WatermarkElement;
import yatwinkle.client.helper.MinecraftInstances;
import yatwinkle.client.helper.render.VirtualResolution;
import yatwinkle.client.service.event.AtomicBus;
import yatwinkle.client.service.event.Listener;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class HudManager implements MinecraftInstances {
    private static HudManager instance;
    private final List<HudElement> elements = new CopyOnWriteArrayList<>();

    private HudManager() {
        AtomicBus.BUS.subscribe(new Listener<>(EventInGameHud.class, this::onRender));
        AtomicBus.BUS.subscribe(new Listener<>(EventKeyboardKey.class, this::onKey));
        registerElements();
    }

    public static void init() {
        if (instance == null) {
            instance = new HudManager();
        }
    }

    public static HudManager get() {
        if (instance == null) throw new IllegalStateException("HudManager not initialized!");
        return instance;
    }

    private void registerElements() {
        register(new WatermarkElement());
    }

    public void register(HudElement element) {
        elements.add(element);
    }

    private void onRender(EventInGameHud inGameHud) {
        if (client.options.hudHidden || client.getDebugHud().shouldShowDebugHud()) {
            return;
        }

        if (!(client.currentScreen instanceof HudEditorScreen)) {
            double mouseX = client.mouse.getX() / client.getWindow().getScaleFactor();
            double mouseY = client.mouse.getY() / client.getWindow().getScaleFactor();

            VirtualResolution.applyVirtualResolution(inGameHud.context(), mouseX, mouseY, (vw, vh, vmX, vmY) -> {
                for (HudElement element : elements) {
                    if (element.shouldRender()) {
                        element.render(inGameHud.context());
                    }
                }
            });
        }
    }

    public void onKey(EventKeyboardKey keyboardKey) {
        if (keyboardKey.key() == GLFW.GLFW_KEY_G) {
            if (keyboardKey.action() == GLFW.GLFW_PRESS) {
                if (client.currentScreen == null) {
                    client.setScreen(new HudEditorScreen());
                }
            } else if (keyboardKey.action() == GLFW.GLFW_RELEASE) {
                if (client.currentScreen instanceof HudEditorScreen) {
                    client.setScreen(null);
                }
            }
        }
    }

    public List<HudElement> getElements() {
        return elements;
    }
}
