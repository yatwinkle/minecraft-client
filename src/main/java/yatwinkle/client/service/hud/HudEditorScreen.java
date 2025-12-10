package yatwinkle.client.service.hud;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import yatwinkle.ClientMain;
import yatwinkle.client.feature.hud.HudElement;
import yatwinkle.client.helper.render.VirtualResolution;

import java.util.List;

public class HudEditorScreen extends Screen {
    private double currentVirtualWidth;
    private double currentVirtualHeight;
    private double virtualMouseX, virtualMouseY;
    private final HudSnapHandler snapHandler = new HudSnapHandler();

    public HudEditorScreen() {
        super(Text.of("Hud Editor"));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        VirtualResolution.applyVirtualResolution(context, mouseX, mouseY, (vw, vh, vmX, vmY) -> {
            this.currentVirtualWidth = vw;
            this.currentVirtualHeight = vh;
            this.virtualMouseX = vmX;
            this.virtualMouseY = vmY;

            ClientMain.instance().hud().getElements().forEach(element -> element.renderDummy(context));
            snapHandler.renderGuides(context, vw, vh);
        });
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        updateVirtualMouse(mouseX, mouseY);
        List<HudElement> elements = ClientMain.instance().hud().getElements();

        for (int i = elements.size() - 1; i >= 0; i--) {
            if (elements.get(i).mouseClicked(virtualMouseX, virtualMouseY, button)) {
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        updateVirtualMouse(mouseX, mouseY);
        snapHandler.reset();
        ClientMain.instance().hud().getElements().forEach(HudElement::mouseReleased);
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        updateVirtualMouse(mouseX, mouseY);

        for (HudElement element : ClientMain.instance().hud().getElements()) {
            element.mouseDragged(virtualMouseX, virtualMouseY);
            if (element.isDragging()) {
                snapHandler.processSnapping(element, ClientMain.instance().hud().getElements(),
                        currentVirtualWidth, currentVirtualHeight);
            }
        }
        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    private void updateVirtualMouse(double mouseX, double mouseY) {
        this.virtualMouseX = VirtualResolution.getVirtualMouse(mouseX);
        this.virtualMouseY = VirtualResolution.getVirtualMouse(mouseY);
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {}

    @Override
    public boolean shouldPause() {
        return false;
    }
}