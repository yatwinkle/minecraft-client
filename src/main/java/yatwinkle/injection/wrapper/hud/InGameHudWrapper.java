package yatwinkle.injection.wrapper.hud;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import yatwinkle.client.feature.event.hud.EventInGameHud;
import yatwinkle.client.helper.render.VirtualResolution;
import yatwinkle.client.service.event.EventBus;

public class InGameHudWrapper {

    public static void onRender(DrawContext context, RenderTickCounter tickCounter, EventInGameHud.Phase phase) {
        VirtualResolution.applyVirtualResolution(context, (vw, vh) -> {
            EventInGameHud event = new EventInGameHud(context, tickCounter, phase);
            EventBus.BUS.post(event);
        });
    }
}