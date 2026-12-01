package com.kingorange.staff;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;

public final class ModItems {
    public static final ResourceKey<Item> KING_ORANGE_STAFF_KEY = ResourceKey.create(
        Registries.ITEM,
        Identifier.fromNamespaceAndPath(KingOrangeMod.MOD_ID, "king_orange_staff")
    );

    public static final KingOrangeStaff KING_ORANGE_STAFF = Registry.register(
        BuiltInRegistries.ITEM,
        KING_ORANGE_STAFF_KEY,
        new KingOrangeStaff(new Item.Properties().setId(KING_ORANGE_STAFF_KEY))
    );

    private ModItems() {}

    public static void initialize() {
        // Static initialization registers the item with its key already assigned.
    }
}
