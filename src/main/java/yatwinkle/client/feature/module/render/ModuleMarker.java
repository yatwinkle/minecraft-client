package yatwinkle.client.feature.module.render;

import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;
import yatwinkle.client.feature.event.hud.EventInGameHud;
import yatwinkle.client.feature.module.Module;
import yatwinkle.client.helper.render.FColor;
import yatwinkle.client.helper.render.WorldToScreen;
import yatwinkle.client.service.event.Listener;
import yatwinkle.client.service.module.Category;
import yatwinkle.client.service.render.builders.Builder;

public class ModuleMarker extends Module {

    public ModuleMarker() {
        super("marker", "Marker", Category.RENDER, GLFW.GLFW_KEY_Z);
    }

    @SuppressWarnings("unused")
    private final Listener<EventInGameHud> onRender = listen(new Listener<>(EventInGameHud.class, 3, event -> {
        if (event.phase() != EventInGameHud.Phase.PRE) return;

        Vec3d worldPos = new Vec3d(9000000, 64, 9000);

        Vec3d screenPos = WorldToScreen.projectVisibleCoordinates(worldPos);

        if (screenPos == null) return;

        int screenWidth = client.getWindow().getScaledWidth();
        int screenHeight = client.getWindow().getScaledHeight();

        float x = (float) screenPos.x;
        float y = (float) screenPos.y;
        float size = 10;

        Builder.rect(
                event.context().getMatrices(),
                x - (size / 2), y - (size / 2), size, size, 0, new FColor(255, 0, 0, 200)
        );
    }));
}