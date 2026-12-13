package cz.endermanangry;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.level.Level;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class EndermanAngry implements ModInitializer {
    public static final String MOD_ID = "endermanangry";
    private static final double RANGE = 100.0;
    private static final Set<UUID> ENABLED_PLAYERS = new HashSet<>();
    private static int tickCounter = 0;

    @Override
    public void onInitialize() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            tickCounter++;
            if (tickCounter % 10 != 0) return;

            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                if (!ENABLED_PLAYERS.contains(player.getUUID())) continue;
                if (player.serverLevel().dimension() != Level.END) continue;

                var nearbyEndermen = player.serverLevel().getEntitiesOfClass(
                    EnderMan.class,
                    player.getBoundingBox().inflate(RANGE),
                    enderman -> enderman.isAlive()
                        && enderman.distanceToSqr(player) <= RANGE * RANGE
                );

                for (EnderMan enderman : nearbyEndermen) {
                    enderman.setTarget(player);
                }
            }
        });
    }

    public static void toggle(MinecraftServer server, UUID playerId) {
        if (ENABLED_PLAYERS.remove(playerId)) {
            clearTargets(server, playerId);
        } else {
            ENABLED_PLAYERS.add(playerId);
        }
    }

    private static void clearTargets(MinecraftServer server, UUID playerId) {
        ServerPlayer player = server.getPlayerList().getPlayer(playerId);
        if (player == null || player.serverLevel().dimension() != Level.END) return;

        var nearbyEndermen = player.serverLevel().getEntitiesOfClass(
            EnderMan.class,
            player.getBoundingBox().inflate(RANGE),
            enderman -> enderman.isAlive()
                && enderman.distanceToSqr(player) <= RANGE * RANGE
        );

        for (EnderMan enderman : nearbyEndermen) {
            if (enderman.getTarget() == player) {
                enderman.setTarget(null);
            }
        }
    }
}
