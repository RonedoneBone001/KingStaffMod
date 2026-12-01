package com.kingorange.staff;

import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.world.item.CreativeModeTabs;

public final class CreativeTabRegistration {
    private CreativeTabRegistration() {}

    public static void initialize() {
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.COMBAT).register(entries ->
            entries.accept(ModItems.KING_ORANGE_STAFF));
    }
}
