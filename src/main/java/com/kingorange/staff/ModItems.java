package com.kingorange.staff;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;

public final class ModItems {
    public static final KingOrangeStaff KING_ORANGE_STAFF = Registry.register(
        BuiltInRegistries.ITEM,
        ResourceLocation.fromNamespaceAndPath("kingorangestaff", "king_orange_staff"),
        new KingOrangeStaff()
    );

    private ModItems() {}

    public static void initialize() {}
}
