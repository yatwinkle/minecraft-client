package yatwinkle.client.feature.hud;

import net.minecraft.client.gui.DrawContext;
import yatwinkle.client.helper.IMinecraftLogger;
import yatwinkle.client.helper.render.FColor;
import yatwinkle.client.service.render.builders.Builder;

public abstract class HudElement implements IMinecraftLogger {
    private final String name;
    private float x, y, width, height;
    private boolean dragging;
    private float dragOffsetX, dragOffsetY;
    private boolean draggable = true;

    public HudElement(String name, float x, float y, float width, float height) {
        this.name = name;
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    public boolean shouldRender() {
        return true;
    }

    public abstract void render(DrawContext context);

    public void renderDummy(DrawContext context) {
        if (shouldRender()) {
            
            if (draggable) {
                Builder.border(context.getMatrices(), x, y, width, height, 0, FColor.WHITE);
            }

            render(context);
        }
    }



    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (!shouldRender()) return false;

        if (draggable && button == 0 && isHovered(mouseX, mouseY)) {
            dragging = true;
            dragOffsetX = (float) (mouseX - x);
            dragOffsetY = (float) (mouseY - y);
            return true;
        }

        return false;
    }

    public void mouseReleased() {
        dragging = false;
    }

    public void mouseDragged(double mouseX, double mouseY) {
        if (dragging) {
            this.x = (float) (mouseX - dragOffsetX);
            this.y = (float) (mouseY - dragOffsetY);
        }
    }

    private boolean isHovered(double mouseX, double mouseY) {
        return mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + height;
    }

    public String getName() { return name; }
    public float getX() { return x; }
    public float getY() { return y; }
    public void setX(float x) { this.x = x; }
    public void setY(float y) { this.y = y; }
    public float getWidth() { return width; }
    public float getHeight() { return height; }
    public boolean isDragging() { return dragging; }
    public boolean isDraggable() { return draggable; }
    public void setDraggable(boolean draggable) { this.draggable = draggable; }
    public void setSize(float width, float height) {
        this.width = width;
        this.height = height;
    }
}