package com.kingorange.staff.client;

import com.kingorange.staff.ModItems;
import com.kingorange.staff.network.FireStaffActionPayload;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Items;
import net.minecraft.client.input.KeyEvent;
import com.mojang.blaze3d.platform.InputConstants;
import org.lwjgl.glfw.GLFW;

public final class StaffActionKeybind {
    private static final KeyMapping FIRE = KeyBindingHelper.registerKeyBinding(new KeyMapping(
        "key.kingorangestaff.left_click", InputConstants.Type.MOUSE, GLFW.GLFW_MOUSE_BUTTON_1,
        "category.kingorangestaff"));

    private StaffActionKeybind() {}

    public static void initialize() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (FIRE.consumeClick()) {
                if (client.player != null && client.player.getMainHandItem().is(ModItems.KING_ORANGE_STAFF)
                    && (client.player.getOffhandItem().is(Items.DIAMOND_BLOCK)
                        || client.player.getOffhandItem().is(Items.NETHERITE_BLOCK)
                        || client.player.getOffhandItem().is(Items.COMMAND_BLOCK))) {
                    ClientPlayNetworking.send(new FireStaffActionPayload());
                }
            }
        });
    }
}
