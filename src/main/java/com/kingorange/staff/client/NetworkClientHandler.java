package com.kingorange.staff.client;

import com.kingorange.staff.network.ExecuteCommandPayload;
import com.kingorange.staff.network.HudPayload;
import com.kingorange.staff.network.OpenCommandScreenPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;

public final class NetworkClientHandler {
    private NetworkClientHandler() {}

    public static void initialize() {
        ClientPlayNetworking.registerGlobalReceiver(OpenCommandScreenPayload.TYPE, (payload, context) ->
            context.client().execute(() -> context.client().setScreen(new CommandScreen(payload.prompt()))));
        ClientPlayNetworking.registerGlobalReceiver(HudPayload.TYPE, (payload, context) ->
            context.client().execute(() -> HudRenderer.update(payload)));
        HudRenderCallback.EVENT.register((drawContext, tickCounter) -> HudRenderer.render(drawContext));
    }
}
