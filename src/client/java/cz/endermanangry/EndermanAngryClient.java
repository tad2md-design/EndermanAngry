package cz.endermanangry;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

import java.util.UUID;

public final class EndermanAngryClient implements ClientModInitializer {
    private static final KeyMapping.Category CATEGORY =
        KeyMapping.Category.register(Identifier.fromNamespaceAndPath(EndermanAngry.MOD_ID, "main"));

    private static final KeyMapping TOGGLE_KEY = KeyMappingHelper.registerKeyMapping(
        new KeyMapping(
            "key.endermanangry.toggle",
            InputConstants.Type.KEYBOARD,
            InputConstants.KEY_G,
            CATEGORY
        )
    );

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (TOGGLE_KEY.consumeClick()) {
                Minecraft minecraft = Minecraft.getInstance();
                var server = minecraft.getSingleplayerServer();
                if (server == null || minecraft.player == null) continue;

                UUID playerId = minecraft.player.getUUID();
                server.execute(() -> EndermanAngry.toggle(server, playerId));
            }
        });
    }
}
