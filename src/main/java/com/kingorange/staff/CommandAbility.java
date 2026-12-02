package com.kingorange.staff;

import com.kingorange.staff.network.NetworkHandler;
import com.kingorange.staff.network.OpenCommandScreenPayload;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

public final class CommandAbility implements Ability {
    @Override public String id() { return "command"; }
    @Override public String translationKey() { return "ability.kingorangestaff.command"; }
    @Override public int cooldownTicks() { return 0; }

    @Override
    public void activate(ServerPlayer player, ItemStack staff) {
        NetworkHandler.openCommandCatalog(player);
    }
}
