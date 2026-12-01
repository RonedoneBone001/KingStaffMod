package com.kingorange.staff;

import net.fabricmc.fabric.api.object.builder.v1.entity.FabricItem;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;

public final class KingOrangeStaff extends Item {
    public KingOrangeStaff() {
        super(new Properties().stacksTo(1).rarity(Rarity.EPIC));
    }

    @Override
    public Component getName(ItemStack stack) {
        return Component.translatable("item.kingorangestaff.king_orange_staff");
    }
}
