package com.kingorange.staff.event;

import com.kingorange.staff.HudPayload;
import com.kingorange.staff.Ability;
import com.kingorange.staff.AbilityRegistry;
import com.kingorange.staff.CooldownManager;
import com.kingorange.staff.ModItems;
import com.kingorange.staff.TemporaryBlockManager;
import com.kingorange.staff.network.NetworkHandler;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerLevel;

public final class ServerEvents {
    private ServerEvents() {}

    public static void initialize() {
        ServerTickEvents.END_WORLD_TICK.register(level -> {
            if (level instanceof ServerLevel serverLevel) {
                TemporaryBlockManager.INSTANCE.tick(serverLevel, serverLevel.getServer().getTickCount());
            }
        });
        ServerTickEvents.END_SERVER_TICK.register(server -> server.getPlayerList().getPlayers().forEach(player -> {
            if (!player.getMainHandItem().is(ModItems.KING_ORANGE_STAFF)) return;
            Ability ability = AbilityRegistry.get(player.getOffhandItem().getItem());
            if (ability == null) return;
            int remaining = CooldownManager.INSTANCE.remainingTicks(player, ability);
            ServerPlayNetworking.send(player, new com.kingorange.staff.network.HudPayload(ability.id(), remaining, ability.cooldownTicks()));
        }));
    }
}
