package com.kingorange.staff;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;
import net.minecraft.client.MinecraftClient;

public class KingStaffGui extends Screen {
    public KingStaffGui() {
        super(Text.literal("Буфер команд Посоха"));
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;
        int centerY = this.height / 2;

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Взорвать всё"), button -> {
            executeCommand("execute as @e[type=!player,distance=..10] run summon tnt ~ ~ ~");
            this.close();
        }).dimensions(centerX - 100, centerY - 40, 200, 20).build());

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Убить мобов (10 блоков)"), button -> {
            executeCommand("execute as @e[type=!player,distance=..10] run kill @s");
            this.close();
        }).dimensions(centerX - 100, centerY - 10, 200, 20).build());

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Дать силу и скорость"), button -> {
            executeCommand("effect give @s strength 30 2");
            executeCommand("effect give @s speed 30 2");
            this.close();
        }).dimensions(centerX - 100, centerY + 20, 200, 20).build());

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Закрыть"), button -> {
            this.close();
        }).dimensions(centerX - 50, centerY + 60, 100, 20).build());
    }

    private void executeCommand(String command) {
        if (MinecraftClient.getInstance().player != null) {
            MinecraftClient.getInstance().player.networkHandler.sendChatCommand(command);
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, 20, 0xFFFFFF);
        super.render(context, mouseX, mouseY, delta);
    }
}
