package yatwinkle.client.helper.render;

import com.mojang.blaze3d.systems.ProjectionType;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.ItemStack;
import org.joml.Matrix4f;
import yatwinkle.client.helper.MinecraftInstances;

public class VirtualResolution implements MinecraftInstances {
    private static float hudScale = 1.0f;

    private static void withVirtualProjection(
            DrawContext context,
            Matrix4f projection,
            ProjectionType originalType,
            Runnable body
    ) {
        Matrix4f originalProj = new Matrix4f(RenderSystem.getProjectionMatrix());
        context.getMatrices().push();
        try {
            RenderSystem.setProjectionMatrix(projection, originalType);
            context.getMatrices().peek().getPositionMatrix().identity();
            body.run();
        } finally {
            RenderSystem.setProjectionMatrix(originalProj, originalType);
            context.getMatrices().pop();
        }
    }

    public static void applyVirtualResolution(DrawContext context, VirtualRunnable runnable) {
        float virtualW = getRealWidth() / hudScale;
        float virtualH = getRealHeight() / hudScale;

        Matrix4f proj = new Matrix4f().setOrtho(
                0f, virtualW, virtualH, 0f, 1000f, 21000f);

        withVirtualProjection(context, proj, RenderSystem.getProjectionType(), () ->
                runnable.run(virtualW, virtualH)
        );
    }

    public static void applyVirtualResolution(
            DrawContext context, double mouseX, double mouseY, VirtualMouseRunnable runnable
    ) {
        float virtualW = getRealWidth() / hudScale;
        float virtualH = getRealHeight() / hudScale;

        Matrix4f proj = new Matrix4f().setOrtho(
                0f, virtualW, virtualH, 0f, 1000f, 21000f
        );

        ProjectionType type = RenderSystem.getProjectionType();
        withVirtualProjection(context, proj, type, () -> {
            double scaleFactor = client.getWindow().getScaleFactor();

            double virtualMouseX = (mouseX * scaleFactor) / hudScale;
            double virtualMouseY = (mouseY * scaleFactor) / hudScale;

            runnable.run(virtualW, virtualH, virtualMouseX, virtualMouseY);
        });
    }

    public static float centerX(float objectWidth) {
        return (getVirtualWidth() - objectWidth) / 2f;
    }

    public static float centerY(float objectHeight) {
        return (getVirtualHeight() - objectHeight) / 2f;
    }

    public static int getRealWidth() {
        return client.getWindow().getWidth();
    }

    public static int getRealHeight() {
        return client.getWindow().getHeight();
    }

    public static float getVirtualWidth() {
        return getRealWidth() / hudScale;
    }

    public static float getVirtualHeight() {
        return getRealHeight() / hudScale;
    }

    public static double getVirtualMouse(double coords) {
        if (client == null || client.getWindow() == null) return coords;

        double realMX = coords * client.getWindow().getScaleFactor();
        return realMX / hudScale;
    }

    @FunctionalInterface
    public interface VirtualRunnable {
        void run(float vw, float vh);
    }

    @FunctionalInterface
    public interface VirtualMouseRunnable {
        void run(float vw, float vh, double mx, double my);
    }

    public static void drawItemInRealScale(DrawContext context, ItemStack stack, float virtualX, float virtualY) {
        if (stack.isEmpty()) return;

        double guiScaleFactor = client.getWindow().getScaleFactor();
        float hudScale = 1;

        context.getMatrices().push();
        float inverseGuiScale = 1.0f / (float) guiScaleFactor;
        context.getMatrices().scale(inverseGuiScale, inverseGuiScale, 1.0f);

        float realPixelX = virtualX * hudScale;
        float realPixelY = virtualY * hudScale;

        context.drawItem(stack, (int) realPixelX, (int) realPixelY);

        context.getMatrices().pop();
    }
}