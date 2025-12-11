package yatwinkle.client.feature.module.misc;

import org.lwjgl.glfw.GLFW;
import yatwinkle.client.feature.module.Module;
import yatwinkle.client.service.module.Category;

public class ModuleAuthMask extends Module {

    public ModuleAuthMask() {
        super("auth_mask", "Auth Mask", Category.MISC, GLFW.GLFW_KEY_C);
    }
}
