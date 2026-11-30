package com.kingorange.staff;

import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public class ModItems {
    public static final Item KING_ORANGE_STAFF = registerStaff();

    private static Item registerStaff() {
        return Registry.register(Registries.ITEM, Identifier.of(KingOrangeMod.MOD_ID, "king_orange_staff"),
                new KingOrangeStaff(new Item.Settings().maxCount(1)));
    }

    public static void register() {}
}
