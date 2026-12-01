package com.kingorange.staff;

import net.fabricmc.api.ModInitializer;

public final class KingOrangeMod implements ModInitializer {
    public static final String MOD_ID = "kingorangestaff";

    @Override
    public void onInitialize() {
        ModItems.initialize();
        CreativeTabRegistration.initialize();
        KingOrangeAbilities.registerAll();
        ScheduledActions.initialize();
        com.kingorange.staff.network.NetworkHandler.initializeServer();
        com.kingorange.staff.event.StaffUseHandler.initialize();
        com.kingorange.staff.event.ServerEvents.initialize();
    }
}
