package yatwinkle.client.helper;

import net.minecraft.client.MinecraftClient;

public interface IMinecraft {

    MinecraftClient client = MinecraftClient.getInstance();

    static boolean nullCheck() {
        return client.player == null || client.world == null;
    }
}
