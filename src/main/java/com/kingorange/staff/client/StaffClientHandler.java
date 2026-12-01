package com.kingorange.staff.client;

import com.kingorange.staff.ModItems;
import com.kingorange.staff.network.ActivateStaffPayload;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;

public final class StaffClientHandler {
    private StaffClientHandler() {}

    public static void initialize() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            Minecraft minecraft = Minecraft.getInstance();
            if (minecraft.player == null) return;
            if (minecraft.options.keyUse.consumeClick()
                && minecraft.player.getMainHandItem().is(ModItems.KING_ORANGE_STAFF)) {
                ClientPlayNetworking.send(new ActivateStaffPayload());
            }
        });
    }
}
