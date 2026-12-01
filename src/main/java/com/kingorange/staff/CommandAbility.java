package com.kingorange.staff;

import java.util.concurrent.atomic.AtomicBoolean;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

public final class CommandAbility implements Ability {
    @Override public String id() { return "command"; }
    @Override public String translationKey() { return "ability.kingorangestaff.command"; }
    @Override public int cooldownTicks() { return 0; }

    @Override
    public void activate(ServerPlayer player, ItemStack staff) {
        ServerPlayNetworking.send(player, new OpenCommandScreenPayload(Component.translatable("message.kingorangestaff.command_hint").getString()));
    }
}
