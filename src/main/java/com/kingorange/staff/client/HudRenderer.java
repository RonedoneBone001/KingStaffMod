package com.kingorange.staff.client;

import com.kingorange.staff.network.HudPayload;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

public final class HudRenderer {
    private static volatile HudPayload state;
    private HudRenderer() {}

    public static void update(HudPayload payload) { state = payload; }

    public static void render(GuiGraphics graphics) {
        HudPayload current = state;
        if (current == null) return;
        var minecraft = net.minecraft.client.Minecraft.getInstance();
        if (minecraft.player == null || minecraft.options.hideGui) return;
        graphics.drawString(minecraft.font, Component.literal("King Orange Staff — cooldowns disabled"), 10,
            minecraft.getWindow().getGuiScaledHeight() - 24, 0xFFFFAA33, false);
    }
}
