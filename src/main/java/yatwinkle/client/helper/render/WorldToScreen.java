package yatwinkle.client.helper.render;

import net.minecraft.client.render.Camera;
import net.minecraft.util.math.Vec3d;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Vector4f;
import yatwinkle.client.helper.IMinecraft;

public class WorldToScreen implements IMinecraft {

    private static final Matrix4f viewProjMatrix = new Matrix4f();
    private static final Vector4f vec4 = new Vector4f();

    public static void updateMatrices(Matrix4f projection, Matrix4f modelView, Matrix4f worldSpace) {
        viewProjMatrix.set(projection)
                .mul(modelView)
                .mul(worldSpace);
    }

    private static boolean isOnScreen(Vec3d screenPos) {
        if (screenPos == null) return false;

        float width = VirtualResolution.getVirtualWidth();
        float height = VirtualResolution.getVirtualHeight();

        return screenPos.x >= 0 && screenPos.x <= width &&
                screenPos.y >= 0 && screenPos.y <= height;
    }


    @Nullable
    public static Vec3d projectCoordinates(Vec3d pos) {
        Camera camera = client.gameRenderer.getCamera();
        Vec3d camPos = camera.getPos();
        vec4.set((float) (pos.x - camPos.x), (float) (pos.y - camPos.y), (float) (pos.z - camPos.z), 1.0F);
        vec4.mul(viewProjMatrix);

        if (vec4.w <= 0.0F) return null;

        float invW = 1.0F / vec4.w;
        float ndcX = vec4.x * invW;
        float ndcY = vec4.y * invW;

        var window = client.getWindow();
        float screenX = (ndcX + 1.0F) * 0.5F * window.getWidth();
        float screenY = (1.0F - ndcY) * 0.5F * window.getHeight();

        float hudScale = VirtualResolution.hudScale();

        return new Vec3d(screenX / hudScale, screenY / hudScale, vec4.z);
    }


    @Nullable
    public static Vec3d projectVisibleCoordinates(Vec3d pos) {
        Vec3d screenPos = projectCoordinates(pos);

        if (!isOnScreen(screenPos)) return null;

        return screenPos;
    }
}
