package com.kingorange.staff;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

public final class KingOrangeStaff extends Item {
    public KingOrangeStaff() {
        super(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC));
    }

    @Override
    public Component getName(ItemStack stack) {
        return Component.translatable("item.kingorangestaff.king_orange_staff");
    }
}
