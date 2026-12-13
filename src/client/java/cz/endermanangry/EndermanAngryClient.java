package cz.endermanangry;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

import java.util.UUID;

public final class EndermanAngryClient implements ClientModInitializer {
    private static KeyMapping toggleKey;

    @Override
    public void onInitializeClient() {
        toggleKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
            "key.endermanangry.toggle",
            GLFW.GLFW_KEY_G,
            KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath(EndermanAngry.MOD_ID, "main")
            )
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggleKey.consumeClick()) {
                Minecraft minecraft = Minecraft.getInstance();
                var server = minecraft.getSingleplayerServer();
                if (server == null || minecraft.player == null) continue;

                UUID playerId = minecraft.player.getUUID();
                server.execute(() -> EndermanAngry.toggle(server, playerId));
            }
        });
    }
}
