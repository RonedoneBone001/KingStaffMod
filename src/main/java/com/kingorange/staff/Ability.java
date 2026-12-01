package com.kingorange.staff;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

public interface Ability {
    String id();
    String translationKey();
    int cooldownTicks();

    void activate(ServerPlayer player, ItemStack staff);

    default boolean canActivate(ServerPlayer player, ItemStack staff) {
        return true;
    }
}
