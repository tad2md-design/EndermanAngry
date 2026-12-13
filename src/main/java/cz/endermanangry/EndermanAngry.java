package cz.endermanangry;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public final class EndermanAngry implements ModInitializer {
    public static final String MOD_ID = "endermanangry";
    private static final double RANGE = 100.0D;
    private static final Set<UUID> ENABLED_PLAYERS = new HashSet<>();
    private static int tickCounter = 0;

    @Override
    public void onInitialize() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (++tickCounter % 10 != 0) return;

            ServerLevel end = server.getLevel(Level.END);
            if (end == null) return;

            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                if (!ENABLED_PLAYERS.contains(player.getUUID())) continue;
                if (player.level() != end) continue;

                for (Mob mob : end.getEntitiesOfClass(
                    Mob.class,
                    player.getBoundingBox().inflate(RANGE),
                    mob -> mob.isAlive()
                        && BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType()).getPath().equals("enderman")
                        && mob.distanceToSqr(player) <= RANGE * RANGE
                )) {
                    mob.setTarget(player);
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
        ServerLevel end = server.getLevel(Level.END);
        if (player == null || end == null || player.level() != end) return;

        for (Mob mob : end.getEntitiesOfClass(
            Mob.class,
            player.getBoundingBox().inflate(RANGE),
            mob -> mob.isAlive()
                && BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType()).getPath().equals("enderman")
                && mob.distanceToSqr(player) <= RANGE * RANGE
        )) {
            if (mob.getTarget() == player) {
                mob.setTarget(null);
            }
        }
    }
}
