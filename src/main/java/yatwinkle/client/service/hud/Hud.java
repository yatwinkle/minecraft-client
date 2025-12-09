package yatwinkle.client.service.hud;

import com.typesafe.config.Config;
import com.typesafe.config.ConfigException;
import org.lwjgl.glfw.GLFW;
import yatwinkle.client.feature.event.client.EventKeyboardKey;
import yatwinkle.client.feature.event.hud.EventInGameHud;
import yatwinkle.client.feature.hud.HudElement;
import yatwinkle.client.feature.hud.element.IslandElement;
import yatwinkle.client.feature.hud.element.WatermarkElement;
import yatwinkle.client.helper.IMinecraft;
import yatwinkle.client.helper.render.VirtualResolution;
import yatwinkle.client.service.event.AtomicBus;
import yatwinkle.client.service.event.Listener;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Hud implements IMinecraft {
    private final List<HudElement> elements = new ArrayList<>();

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

    public void load(Config config) {
        for (HudElement element : elements) {
            String name = element.getName();
            if (!config.hasPath(name)) continue;

            try {
                Config elementConfig = config.getConfig(name);

                if (elementConfig.hasPath("x")) {
                    double x = elementConfig.getDouble("x");
                    if (isValidCoordinate(x)) {
                        element.setX((float) x);
                    }
                }

                if (elementConfig.hasPath("y")) {
                    double y = elementConfig.getDouble("y");
                    if (isValidCoordinate(y)) {
                        element.setY((float) y);
                    }
                }
            } catch (ConfigException ignored) {}
        }
    }

    private boolean isValidCoordinate(double coordinate) {
        if (Double.isNaN(coordinate) || Double.isInfinite(coordinate)) {
            return false;
        }

        return coordinate >= -10000 && coordinate <= 10000;
    }
}
