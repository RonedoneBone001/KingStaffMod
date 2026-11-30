package com.kingorange.staff;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class KingOrangeMod implements ModInitializer {
    public static final String MOD_ID = "kingorangestaff";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        ModItems.register();
    }
}
