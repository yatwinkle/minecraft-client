package yatwinkle.injection.wrapper.render;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.render.Camera;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.RotationAxis;
import yatwinkle.client.helper.IMinecraft;
import yatwinkle.client.helper.render.WorldToScreen;

public class GameRendererWrapper implements IMinecraft {

    public static void onRender3D() {
        Camera camera = client.gameRenderer.getCamera();
        MatrixStack matrixStack = new MatrixStack();

        RenderSystem.getModelViewStack().pushMatrix();

        RenderSystem.getModelViewStack().mul(matrixStack.peek().getPositionMatrix());

        matrixStack.multiply(RotationAxis.POSITIVE_X.rotationDegrees(camera.getPitch()));
        matrixStack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(camera.getYaw() + 180.0f));

        WorldToScreen.updateMatrices(
                RenderSystem.getProjectionMatrix(),
                RenderSystem.getModelViewMatrix(),
                matrixStack.peek().getPositionMatrix()
        );

        RenderSystem.getModelViewStack().popMatrix();
    }
}
