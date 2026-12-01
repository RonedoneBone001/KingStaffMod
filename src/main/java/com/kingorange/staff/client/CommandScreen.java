package com.kingorange.staff.client;

import com.kingorange.staff.network.ExecuteCommandPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class CommandScreen extends Screen {
    private final String prompt;
    private EditBox commandField;

    public CommandScreen(String prompt) {
        super(Component.literal("King Orange Staff — Minecraft command"));
        this.prompt = prompt;
    }

    @Override
    protected void init() {
        int centerX = width / 2;
        int centerY = height / 2;
        commandField = new EditBox(font, centerX - 150, centerY - 5, 300, 20, Component.literal("/"));
        commandField.setMaxLength(32767);
        commandField.setHint(Component.literal("/execute, /summon, /tp, ..."));
        addRenderableWidget(commandField);
        addRenderableWidget(Button.builder(Component.translatable("gui.done"), button -> submit())
            .bounds(centerX - 75, centerY + 25, 150, 20).build());
        setInitialFocus(commandField);
    }

    private void submit() {
        String command = commandField.getValue().trim();
        if (!command.isEmpty()) ClientPlayNetworking.send(new ExecuteCommandPayload(command));
        onClose();
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        renderBackground(graphics, mouseX, mouseY, delta);
        graphics.drawCenteredString(font, prompt, width / 2, height / 2 - 35, 0xFFFFFFFF);
        super.render(graphics, mouseX, mouseY, delta);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == 257 || keyCode == 335) {
            submit();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void onClose() {
        minecraft.setScreen(null);
    }
}
