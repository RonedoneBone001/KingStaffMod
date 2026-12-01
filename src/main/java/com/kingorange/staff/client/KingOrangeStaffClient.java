package com.kingorange.staff.client;

import net.fabricmc.api.ClientModInitializer;

public final class KingOrangeStaffClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        StaffClientHandler.initialize();
        com.kingorange.staff.client.NetworkClientHandler.initialize();
    }
}
