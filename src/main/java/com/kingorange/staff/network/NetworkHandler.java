package com.kingorange.staff.network;

import com.kingorange.staff.Ability;
import com.kingorange.staff.AbilityRegistry;
import com.kingorange.staff.CommandAbility;
import com.kingorange.staff.ModItems;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public final class NetworkHandler {
    private NetworkHandler() {}

    public static void initializeServer() {
        PayloadTypeRegistry.playC2S().register(ExecuteCommandPayload.TYPE, ExecuteCommandPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(OpenCommandScreenPayload.TYPE, OpenCommandScreenPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(HudPayload.TYPE, HudPayload.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(ExecuteCommandPayload.TYPE,
            (payload, context) -> context.server().execute(() -> executeCommand(context.player(), payload.command())));
    }

    private static void executeCommand(ServerPlayer player, String command) {
        if (!player.getMainHandItem().is(ModItems.KING_ORANGE_STAFF)
            || !(AbilityRegistry.get(player.getOffhandItem().getItem()) instanceof CommandAbility)) return;
        String normalized = command.startsWith("/") ? command.substring(1) : command;
        if (normalized.isBlank() || normalized.length() > 32767) return;
        try {
            CommandSourceStack source = player.createCommandSourceStack();
            int result = player.level().getServer().getCommands().getDispatcher().execute(normalized, source);
            player.sendSystemMessage(Component.translatable("message.kingorangestaff.command_success")
                .append(Component.literal(" (" + result + ")")));
        } catch (com.mojang.brigadier.exceptions.CommandSyntaxException exception) {
            player.sendSystemMessage(Component.translatable("message.kingorangestaff.command_failed", exception.getMessage()));
        }
    }
}
