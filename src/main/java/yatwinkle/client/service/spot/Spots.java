package yatwinkle.client.service.spot;

import net.minecraft.util.math.Vec3d;
import yatwinkle.client.feature.event.hud.EventInGameHud;
import yatwinkle.client.helper.IMinecraft;
import yatwinkle.client.helper.render.FColor;
import yatwinkle.client.helper.render.WorldToScreen;
import yatwinkle.client.service.event.EventBus;
import yatwinkle.client.service.event.Listener;
import yatwinkle.client.service.render.builders.Builder;

import java.util.ArrayList;
import java.util.List;

public class Spots implements IMinecraft {
    private final List<Spot> spots = new ArrayList<>();

    public void init() {
        EventBus.BUS.subscribe(new Listener<>(EventInGameHud.class, 3, this::onRender));
    }

    private void onRender(EventInGameHud event) {
        if (event.phase() != EventInGameHud.Phase.PRE) return;

        for (Spot spot : spots) {
            render(event, spot);
        }
    }

    private void render(EventInGameHud event, Spot spot) {
        Vec3d screenPos = WorldToScreen.projectVisibleCoordinates(spot.position());

        if (screenPos == null) return;

        float x = (float) screenPos.x;
        float y = (float) screenPos.y;
        float size = 10;

        Builder.rect(
                event.context().getMatrices(),
                x - (size / 2), y - (size / 2), size, size, 0, new FColor(255, 0, 0, 200)
        );
    }

    public void add(double x, double y, double z) {
        spots.add(new Spot(new Vec3d(x, y, z)));
    }

    public void clear() {
        spots.clear();
    }

    public List<Spot> getSpots() {
        return spots;
    }
}
