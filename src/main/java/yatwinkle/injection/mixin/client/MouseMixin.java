package yatwinkle.injection.mixin.client;

import net.minecraft.client.Mouse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import yatwinkle.injection.wrapper.client.MouseWrapper;

@Mixin(Mouse.class)
public class MouseMixin {

    @Inject(method = "onMouseButton", at = @At("HEAD"))
    private void onKey(long window, int button, int action, int mods, CallbackInfo ci) {
        MouseWrapper.onKey(button, action, mods);
    }
}
