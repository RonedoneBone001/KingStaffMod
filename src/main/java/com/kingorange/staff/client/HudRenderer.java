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
        String title = Component.translatable("hud.kingorangestaff.active", Component.translatable("ability.kingorangestaff." + current.abilityId())).getString();
        String timer = current.remainingTicks() > 0
            ? Component.translatable("hud.kingorangestaff.cooldown", current.remainingTicks() / 20.0F).getString()
            : Component.translatable("hud.kingorangestaff.ready").getString();
        int x = 10;
        int y = minecraft.getWindow().getGuiScaledHeight() - 48;
        int width = 126;
        int filled = current.cooldownTicks() == 0 ? width : width * (current.cooldownTicks() - current.remainingTicks()) / current.cooldownTicks();
        graphics.fill(x - 4, y - 4, x + width + 4, y + 34, 0x90000000);
        graphics.drawString(minecraft.font, title, x, y, 0xFFFFAA33, false);
        graphics.drawString(minecraft.font, timer, x, y + 12, 0xFFFFFFFF, false);
        graphics.fill(x, y + 27, x + width, y + 32, 0xFF333333);
        graphics.fill(x, y + 27, x + Math.max(0, Math.min(width, filled)), y + 32, current.remainingTicks() == 0 ? 0xFF55DD55 : 0xFFFFAA33);
    }
}
