package yatwinkle.injection.mixin.hud;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import yatwinkle.client.feature.event.hud.EventInGameHud;
import yatwinkle.injection.wrapper.hud.InGameHudWrapper;

@Mixin(InGameHud.class)
public class InGameHudMixin {

    @Shadow @Final
    private MinecraftClient client;

    @Inject(method = "render", at = @At("HEAD"))
    private void onRenderPre(DrawContext context, RenderTickCounter tickCounter, CallbackInfo ci) {
        if (client.getWindow() == null) return;

        InGameHudWrapper.onRender(context, tickCounter, EventInGameHud.Phase.PRE);
    }

    @Inject(method = "render", at = @At("TAIL"))
    private void onRenderPost(DrawContext context, RenderTickCounter tickCounter, CallbackInfo ci) {
        if (client.getWindow() == null) return;

        InGameHudWrapper.onRender(context, tickCounter, EventInGameHud.Phase.POST);
    }
}