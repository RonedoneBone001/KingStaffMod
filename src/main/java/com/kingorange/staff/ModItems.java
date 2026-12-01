package com.kingorange.staff;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;

public final class ModItems {
    public static final KingOrangeStaff KING_ORANGE_STAFF = Registry.register(
        BuiltInRegistries.ITEM, Identifier.fromNamespaceAndPath(KingOrangeMod.MOD_ID, "king_orange_staff"), new KingOrangeStaff());
    private ModItems() {}
    public static void initialize() {}
}
