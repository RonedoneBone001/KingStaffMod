package com.kingorange.staff;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.network.chat.Component;

public final class KingOrangeStaff extends Item {
    public KingOrangeStaff() {
        super(new Properties().stacksTo(1).rarity(net.minecraft.world.item.Rarity.EPIC));
    }

    @Override
    public Component getName(ItemStack stack) {
        return Component.translatable("item.kingorangestaff.king_orange_staff");
    }
}
