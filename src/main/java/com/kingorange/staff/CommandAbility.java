package com.kingorange.staff;

import net.minecraft.world.item.ItemStack;

public final class CommandAbility implements Ability {
    @Override public String id() { return "command"; }
    @Override public String translationKey() { return "ability.kingorangestaff.command"; }
    @Override public int cooldownTicks() { return 0; }

    @Override
    public void activate(net.minecraft.server.level.ServerPlayer player, ItemStack staff) {
        net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.send(
            player,
            new com.kingorange.staff.network.OpenCommandScreenPayload(
                net.minecraft.network.chat.Component.translatable("message.kingorangestaff.command_hint").getString()
            )
        );
    }
}
