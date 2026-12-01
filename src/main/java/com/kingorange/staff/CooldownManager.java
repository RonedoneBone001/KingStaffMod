package com.kingorange.staff;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

public final class CooldownManager {
    public static final CooldownManager INSTANCE = new CooldownManager();
    private final Map<UUID, Map<String, Integer>> cooldowns = new ConcurrentHashMap<>();

    private CooldownManager() {}

    public boolean tryActivate(ServerPlayer player, Ability ability) {
        MinecraftServer server = player.level().getServer();
        if (server == null) return false;
        int now = server.getTickCount();
        Map<String, Integer> playerCooldowns = cooldowns.computeIfAbsent(player.getUUID(), ignored -> new ConcurrentHashMap<>());
        int readyAt = playerCooldowns.getOrDefault(ability.id(), 0);
        if (now < readyAt) return false;
        playerCooldowns.put(ability.id(), now + ability.cooldownTicks());
        return true;
    }

    public int remainingTicks(ServerPlayer player, Ability ability) {
        MinecraftServer server = player.level().getServer();
        if (server == null) return 0;
        return Math.max(0, cooldowns
            .getOrDefault(player.getUUID(), Map.of())
            .getOrDefault(ability.id(), 0) - server.getTickCount());
    }
}
