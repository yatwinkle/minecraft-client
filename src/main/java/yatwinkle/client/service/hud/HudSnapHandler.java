package yatwinkle.client.service.hud;

import net.minecraft.client.gui.DrawContext;
import yatwinkle.client.feature.hud.HudElement;
import yatwinkle.client.helper.render.FColor;
import yatwinkle.client.service.render.builders.Builder;

import java.util.ArrayList;
import java.util.List;

public class HudSnapHandler {
    private static final float SNAP_DIST = 10.0f;
    private static final float EDGE_MARGIN = 10.0f;

    private final List<SnapGuide> activeGuides = new ArrayList<>();

    public void reset() {
        activeGuides.clear();
    }

    public void processSnapping(HudElement element, List<HudElement> allElements,
                                double viewportWidth, double viewportHeight) {
        reset();
        if (!element.isDragging()) return;

        snapAxis(element, allElements, true, (float) viewportWidth);
        snapAxis(element, allElements, false, (float) viewportHeight);
    }

    private void snapAxis(HudElement element, List<HudElement> allElements,
                          boolean isHorizontal, float viewportSize) {
        SnapResult best;
        float elementPos = isHorizontal ? element.getX() : element.getY();
        float elementSize = isHorizontal ? element.getWidth() : element.getHeight();

        float center = viewportSize / 2.0f;
        float elementCenter = elementPos + elementSize / 2.0f;
        best = updateBest(null, elementCenter, center, elementSize / 2.0f);

        best = updateBest(best, elementPos, EDGE_MARGIN, 0);

        float edgeTarget = viewportSize - EDGE_MARGIN;
        best = updateBest(best, elementPos + elementSize, edgeTarget, elementSize);

        for (HudElement other : allElements) {
            if (other == element || !other.shouldRender()) continue;

            float otherPos = isHorizontal ? other.getX() : other.getY();
            float otherSize = isHorizontal ? other.getWidth() : other.getHeight();

            for (SnapPoint current : SnapPoint.values()) {
                float currentPoint = current.calculate(elementPos, elementSize);

                for (SnapPoint target : SnapPoint.values()) {
                    float targetPoint = target.calculate(otherPos, otherSize);
                    best = updateBest(best, currentPoint, targetPoint,
                            current.getOffset(elementSize));
                }
            }
        }

        if (best != null) {
            if (isHorizontal) {
                element.setX(best.newPos);
            } else {
                element.setY(best.newPos);
            }
            activeGuides.add(new SnapGuide(isHorizontal, best.guidePos));
        }
    }


    private SnapResult updateBest(SnapResult current, float point, float target, float offset) {
        float diff = Math.abs(point - target);
        if (diff < SNAP_DIST && (current == null || diff < current.delta)) {
            return new SnapResult(diff, target - offset, target);
        }
        return current;
    }

    public void renderGuides(DrawContext context, double viewportWidth, double viewportHeight) {
        for (SnapGuide guide : activeGuides) {
            if (guide.isVertical) {
                Builder.rect(context.getMatrices(), guide.pos, 0, 1.0f,
                        (float) viewportHeight, 0, FColor.WHITE);
            } else {
                Builder.rect(context.getMatrices(), 0, guide.pos,
                        (float) viewportWidth, 1.0f, 0, FColor.WHITE);
            }
        }
    }

    private enum SnapPoint {
        START(0),
        CENTER(0.5f),
        END(1.0f);

        private final float ratio;

        SnapPoint(float ratio) {
            this.ratio = ratio;
        }

        float calculate(float pos, float size) {
            return pos + size * ratio;
        }

        float getOffset(float size) {
            return size * ratio;
        }
    }

    private record SnapGuide(boolean isVertical, float pos) {}
    private record SnapResult(float delta, float newPos, float guidePos) {}
}