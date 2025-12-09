package yatwinkle.injection.mixin.render;

import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.RenderTickCounter;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import yatwinkle.client.service.render.renderers.impl.BuiltDualKawase;
import yatwinkle.injection.wrapper.render.GameRendererWrapper;

@Mixin(GameRenderer.class)
public class GameRendererMixin {

    @Inject(method = "renderWorld", at = @At("TAIL"))
    private void renderAfterWorld(RenderTickCounter renderTickCounter, CallbackInfo ci) {
        BuiltDualKawase.blur.onRenderAfterWorld();
    }

    @Inject(method = "renderWorld", at = @At(value = "FIELD", target = "Lnet/minecraft/client/render/GameRenderer;renderHand:Z", opcode = Opcodes.GETFIELD, ordinal = 0))
    private void render3dHook(RenderTickCounter renderTickCounter, CallbackInfo ci) {
        GameRendererWrapper.onRender3D();
    }
}
