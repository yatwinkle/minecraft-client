package yatwinkle.client.service.island;

import net.minecraft.client.util.math.MatrixStack;
import yatwinkle.client.helper.render.FColor;
import yatwinkle.client.service.render.builders.Builder;

import static yatwinkle.client.helper.player.AFKHelper.isAFK;

public class Island {

    public boolean isActive() {
        return isAFK();
    }

    public void render(MatrixStack matrix, float x, float y, float width, float height) {
        boolean afk = isAFK();

        FColor backColor = afk
                ? new FColor(43, 10, 10, 60)
                : new FColor(0, 0, 0, 20);

        FColor waveColor = afk
                ? new FColor(235, 64, 52, 80)
                : new FColor(66, 135, 245, 80);

        Builder.blur(matrix, x, y, width, height, 16);
        Builder.rect(matrix, x + 2, y + 2, width - 4, height - 4, 15, backColor);
        Builder.wave(matrix, x + 2, y + 2, width - 4, height - 4, 15,
                2, 6, waveColor);
    }
}
