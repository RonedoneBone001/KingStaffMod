package com.kingorange.staff.network;

import com.kingorange.staff.Ability;
import com.kingorange.staff.AbilityRegistry;
import com.kingorange.staff.CommandAbility;
import com.kingorange.staff.ModItems;
import com.kingorange.staff.RaycastHelper;
import com.kingorange.staff.StaffCombatActions;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Items;

public final class NetworkHandler {
    private static final Map<UUID, String> SELECTED_COMMANDS = new ConcurrentHashMap<>();
    private NetworkHandler() {}

    public static void initializeServer() {
        PayloadTypeRegistry.playC2S().register(ExecuteCommandPayload.TYPE, ExecuteCommandPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(SelectCommandPayload.TYPE, SelectCommandPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(FireStaffActionPayload.TYPE, FireStaffActionPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(OpenCommandScreenPayload.TYPE, OpenCommandScreenPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(CommandCatalogPayload.TYPE, CommandCatalogPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(HudPayload.TYPE, HudPayload.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(ExecuteCommandPayload.TYPE,
            (payload, context) -> context.server().execute(() -> executeCommand(context.player(), payload.command())));
        ServerPlayNetworking.registerGlobalReceiver(SelectCommandPayload.TYPE,
            (payload, context) -> context.server().execute(() -> selectCommand(context.player(), payload.command())));
        ServerPlayNetworking.registerGlobalReceiver(FireStaffActionPayload.TYPE,
            (payload, context) -> context.server().execute(() -> fireAction(context.player())));
    }

    public static void openCommandCatalog(ServerPlayer player) {
        if (!isUsingCommandStaff(player)) return;
        var source = player.createCommandSourceStack();
        String commands = player.level().getServer().getCommands().getDispatcher().getRoot().getChildren().stream()
            .filter(node -> node.canUse(source))
            .map(node -> node.getName())
            .sorted(String.CASE_INSENSITIVE_ORDER)
            .collect(Collectors.joining("\n"));
        ServerPlayNetworking.send(player, new CommandCatalogPayload(commands));
    }

    private static boolean isUsingCommandStaff(ServerPlayer player) {
        return player.getMainHandItem().is(ModItems.KING_ORANGE_STAFF)
            && AbilityRegistry.get(player.getOffhandItem().getItem()) instanceof CommandAbility;
    }

    private static void selectCommand(ServerPlayer player, String command) {
        if (!isUsingCommandStaff(player)) return;
        String normalized = command.trim();
        if (normalized.startsWith("/")) normalized = normalized.substring(1);
        if (normalized.isBlank() || normalized.length() > 32767) return;
        String rootName = normalized.split("\\s+", 2)[0];
        var root = player.level().getServer().getCommands().getDispatcher().getRoot().getChild(rootName);
        if (root == null || !root.canUse(player.createCommandSourceStack())) return;
        SELECTED_COMMANDS.put(player.getUUID(), normalized);
        player.sendSystemMessage(Component.translatable("message.kingorangestaff.command_selected", normalized));
    }

    private static void fireAction(ServerPlayer player) {
        if (!player.getMainHandItem().is(ModItems.KING_ORANGE_STAFF)) return;
        var offhand = player.getOffhandItem();
        if (offhand.is(Items.DIAMOND_BLOCK) || offhand.is(Items.NETHERITE_BLOCK)) {
            StaffCombatActions.placeAimedBlock(player);
            return;
        }
        if (!offhand.is(Items.COMMAND_BLOCK)) return;
        String command = SELECTED_COMMANDS.get(player.getUUID());
        RaycastHelper.Hit hit = RaycastHelper.raycast(player, 10.0D);
        if (command == null || hit == null) return;
        executeCommand(player, command);
    }

    private static void executeCommand(ServerPlayer player, String command) {
        if (!isUsingCommandStaff(player)) return;
        String normalized = command.trim();
        if (normalized.startsWith("/")) normalized = normalized.substring(1);
        if (normalized.isBlank() || normalized.length() > 32767) return;
        String rootName = normalized.split("\\s+", 2)[0];
        var root = player.level().getServer().getCommands().getDispatcher().getRoot().getChild(rootName);
        CommandSourceStack source = player.createCommandSourceStack();
        if (root == null || !root.canUse(source)) {
            player.sendSystemMessage(Component.translatable("message.kingorangestaff.command_failed", "Permission denied or unknown command"));
            return;
        }
        try {
            player.level().getServer().getCommands().getDispatcher().execute(normalized, source);
        } catch (com.mojang.brigadier.exceptions.CommandSyntaxException exception) {
            player.sendSystemMessage(Component.translatable("message.kingorangestaff.command_failed", exception.getMessage()));
        }
    }
}
