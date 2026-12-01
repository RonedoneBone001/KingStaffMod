package com.kingorange.staff.client;

import com.kingorange.staff.network.HudPayload;
import com.kingorange.staff.network.OpenCommandScreenPayload;
import com.kingorange.staff.network.ExecuteCommandPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.Minecraft;

public final class KingOrangeStaffClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientPlayNetworking.registerGlobalReceiver(OpenCommandScreenPayload.TYPE, (payload, context) ->
            context.client().execute(() -> context.client().setScreen(new CommandScreen(payload.prompt()))));
        ClientPlayNetworking.registerGlobalReceiver(HudPayload.TYPE, (payload, context) ->
            context.client().execute(() -> HudRenderer.update(payload)));
        HudRenderCallback.EVENT.register((drawContext, tickCounter) -> HudRenderer.render(drawContext));
    }
}
