package com.kingorange.staff.network;

import com.kingorange.staff.Ability;
import com.kingorange.staff.AbilityRegistry;
import com.kingorange.staff.CommandAbility;
import com.kingorange.staff.CooldownManager;
import com.kingorange.staff.ModItems;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

public final class NetworkHandler {
    private NetworkHandler() {}

    public static void initializeServer() {
        PayloadTypeRegistry.playC2S().register(ExecuteCommandPayload.TYPE, ExecuteCommandPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(ActivateStaffPayload.TYPE, ActivateStaffPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(OpenCommandScreenPayload.TYPE, OpenCommandScreenPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(HudPayload.TYPE, HudPayload.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(ExecuteCommandPayload.TYPE,
            (payload, context) -> context.server().execute(() -> executeCommand(context.player(), payload.command())));
        ServerPlayNetworking.registerGlobalReceiver(ActivateStaffPayload.TYPE,
            (payload, context) -> context.server().execute(() -> activate(context.player())));
    }

    private static void activate(ServerPlayer player) {
        ItemStack staff = player.getMainHandItem();
        if (!staff.is(ModItems.KING_ORANGE_STAFF)) return;
        Ability ability = AbilityRegistry.get(player.getOffhandItem().getItem());
        if (ability == null) {
            player.sendSystemMessage(Component.translatable("message.kingorangestaff.no_offhand"));
            return;
        }
        if (!ability.canActivate(player, staff)) return;
        if (!CooldownManager.INSTANCE.tryActivate(player, ability)) {
            double seconds = CooldownManager.INSTANCE.remainingTicks(player, ability) / 20.0D;
            player.sendSystemMessage(Component.translatable("message.kingorangestaff.cooldown", String.format(java.util.Locale.ROOT, "%.1f", seconds)));
            return;
        }
        try {
            ability.activate(player, staff);
        } catch (RuntimeException exception) {
            player.sendSystemMessage(Component.translatable("message.kingorangestaff.command_failed",
                exception.getMessage() == null ? exception.getClass().getSimpleName() : exception.getMessage()));
        }
    }

    private static void executeCommand(ServerPlayer player, String command) {
        if (!player.getMainHandItem().is(ModItems.KING_ORANGE_STAFF)
            || !(AbilityRegistry.get(player.getOffhandItem().getItem()) instanceof CommandAbility)) return;
        String normalized = command.startsWith("/") ? command.substring(1) : command;
        if (normalized.isBlank() || normalized.length() > 32767) return;
        try {
            CommandSourceStack source = player.createCommandSourceStack();
            int result = player.level().getServer().getCommands().getDispatcher().execute(normalized, source);
            player.sendSystemMessage(Component.translatable("message.kingorangestaff.command_success").append(Component.literal(" (" + result + ")")));
        } catch (com.mojang.brigadier.exceptions.CommandSyntaxException exception) {
            player.sendSystemMessage(Component.translatable("message.kingorangestaff.command_failed", exception.getMessage()));
        }
    }
}
