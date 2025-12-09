package yatwinkle.client.service.hud;

import com.typesafe.config.Config;
import org.lwjgl.glfw.GLFW;
import yatwinkle.client.feature.event.client.EventKeyboardKey;
import yatwinkle.client.feature.event.hud.EventInGameHud;
import yatwinkle.client.feature.hud.HudElement;
import yatwinkle.client.feature.hud.element.IslandElement;
import yatwinkle.client.feature.hud.element.WatermarkElement;
import yatwinkle.client.helper.IMinecraft;
import yatwinkle.client.helper.render.VirtualResolution;
import yatwinkle.client.service.config.IConfigurable;
import yatwinkle.client.service.event.AtomicBus;
import yatwinkle.client.service.event.Listener;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;

public class Hud implements IMinecraft, IConfigurable {

    private final List<HudElement> elements = new CopyOnWriteArrayList<>();

    public Hud() {
        registerElements();
    }

    public void init() {
        AtomicBus.BUS.subscribe(new Listener<>(EventInGameHud.class, this::onRender));
        AtomicBus.BUS.subscribe(new Listener<>(EventKeyboardKey.class, this::onKey));
    }

    private void registerElements() {
        register(new WatermarkElement());
        register(new IslandElement());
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

    @Override
    public String getName() { return "hud"; }

    @Override
    public Object save() {
        Map<String, Object> hudMap = new LinkedHashMap<>();

        for (HudElement element : elements) {
            Map<String, Object> elementData = new LinkedHashMap<>();

            elementData.put("x", element.getX());
            elementData.put("y", element.getY());

            hudMap.put(element.getName(), elementData);
        }
        return hudMap;
    }

    @Override
    public void load(Config config) {
        for (HudElement element : elements) {
            String name = element.getName();

            if (config.hasPath(name)) {
                Config elementConfig = config.getConfig(name);

                if (elementConfig.hasPath("x")) {
                    element.setX((float) elementConfig.getDouble("x"));
                }
                if (elementConfig.hasPath("y")) {
                    element.setY((float) elementConfig.getDouble("y"));
                }
            }
        }
    }
}
