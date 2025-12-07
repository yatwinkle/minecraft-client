package yatwinkle.client.helper.render;

import net.minecraft.client.util.math.MatrixStack;
import org.joml.Matrix4f;
import yatwinkle.client.service.render.builders.Builder;
import yatwinkle.client.service.render.builders.states.QuadColorState;
import yatwinkle.client.service.render.builders.states.QuadRadiusState;
import yatwinkle.client.service.render.builders.states.SizeState;
import yatwinkle.client.service.render.renderers.impl.BuiltBorder;
import yatwinkle.client.service.render.renderers.impl.BuiltDualKawase;
import yatwinkle.client.service.render.renderers.impl.BuiltRectangle;

import java.awt.*;

public class DrawHelper {
    public static void drawRect(MatrixStack matrices, float x, float y, float width, float height, float round, Color color) {
        Matrix4f matrix = matrices.peek().getPositionMatrix();

        BuiltRectangle rectangle = Builder.rectangle()
                .size(new SizeState(width, height))
                .color(new QuadColorState(color))
                .radius(new QuadRadiusState(round))
                .smoothness(1.0f)
                .build();

        rectangle.render(matrix, x, y);
    }

    public static void drawBlur(MatrixStack matrices, float x, float y, float width, float height, float round) {
        Matrix4f matrix = matrices.peek().getPositionMatrix();

        BuiltDualKawase blur = Builder.blur()
                .size(new SizeState(width, height))
                .color(new QuadColorState(Color.white))
                .radius(new QuadRadiusState(round))
                .smoothness(1.0f)
                .build();

        blur.render(matrix, x, y);
    }

    public static void drawBorder(MatrixStack matrices, float x, float y, float width, float height, float round, Color color) {
        Matrix4f matrix = matrices.peek().getPositionMatrix();

        BuiltBorder border = Builder.border()
                .size(new SizeState(width, height))
                .color(new QuadColorState(color))
                .radius(new QuadRadiusState(round))
                .build();

        border.render(matrix, x, y);
    }
}
