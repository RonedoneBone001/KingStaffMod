package com.kingorange.staff;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

public final class AbilityActivation {
    private AbilityActivation() {}

    public static void activate(ServerPlayer player, ItemStack staff) {
        Ability ability = AbilityRegistry.get(player.getOffhandItem().getItem());
        if (ability == null) {
            player.sendSystemMessage(Component.translatable("message.kingorangestaff.no_offhand"));
            return;
        }
        if (!ability.canActivate(player, staff)) return;
        try {
            ability.activate(player, staff);
        } catch (RuntimeException exception) {
            player.sendSystemMessage(Component.translatable("message.kingorangestaff.command_failed",
                exception.getMessage() == null ? exception.getClass().getSimpleName() : exception.getMessage()));
        }
    }
}
