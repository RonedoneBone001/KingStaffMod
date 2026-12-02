package com.kingorange.staff.client;

import com.kingorange.staff.network.CommandCatalogPayload;
import com.kingorange.staff.network.ExecuteCommandPayload;
import com.kingorange.staff.network.SelectCommandPayload;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class CommandScreen extends Screen {
    private final List<String> commands;
    private int selected;
    private EditBox commandField;

    public CommandScreen(CommandCatalogPayload payload) {
        super(Component.translatable("screen.kingorangestaff.command_title"));
        this.commands = new ArrayList<>();
        for (String line : payload.commands().split("\\R")) if (!line.isBlank()) commands.add(line.trim());
    }

    @Override
    protected void init() {
        int centerX = width / 2;
        commandField = new EditBox(font, centerX - 150, height - 55, 300, 20, Component.literal("command"));
        commandField.setMaxLength(32767);
        addRenderableWidget(commandField);
        addRenderableWidget(Button.builder(Component.literal("‹"), button -> { if (!commands.isEmpty()) selected = (selected - 1 + commands.size()) % commands.size(); updateField(); })
            .bounds(centerX - 150, height - 85, 40, 20).build());
        addRenderableWidget(Button.builder(Component.literal("›"), button -> { if (!commands.isEmpty()) selected = (selected + 1) % commands.size(); updateField(); })
            .bounds(centerX + 110, height - 85, 40, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("gui.done"), button -> submit())
            .bounds(centerX - 50, height - 25, 100, 20).build());
        updateField();
        setInitialFocus(commandField);
    }

    private void updateField() {
        if (commandField != null && !commands.isEmpty()) commandField.setValue(commands.get(selected));
    }

    private void submit() {
        String command = commandField.getValue().trim();
        if (!command.isEmpty()) ClientPlayNetworking.send(new SelectCommandPayload(command));
        onClose();
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        renderBackground(graphics, mouseX, mouseY, delta);
        graphics.drawCenteredString(font, title, width / 2, 24, 0xFFFFFFFF);
        graphics.drawCenteredString(font, Component.translatable("screen.kingorangestaff.command_count", commands.size()), width / 2, 43, 0xFFCCCCCC);
        graphics.drawCenteredString(font, commands.isEmpty() ? Component.translatable("screen.kingorangestaff.no_commands")
            : Component.literal(commands.get(selected)), width / 2, height - 105, 0xFFFFAA33);
        graphics.drawCenteredString(font, Component.translatable("screen.kingorangestaff.instructions"), width / 2, height - 100, 0xFFFFFFFF);
        super.render(graphics, mouseX, mouseY, delta);
    }

    @Override
    public void onClose() { Minecraft.getInstance().setScreen(null); }
}
