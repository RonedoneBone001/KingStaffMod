package com.kingorange.staff.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record ExecuteCommandPayload(String command) implements CustomPacketPayload {
    public static final ResourceLocation ID_LOCATION = ResourceLocation.fromNamespaceAndPath("kingorangestaff", "execute_command");
    public static final Type<ExecuteCommandPayload> TYPE = new Type<>(ID_LOCATION);
    public static final StreamCodec<FriendlyByteBuf, ExecuteCommandPayload> CODEC =
        StreamCodec.of(
            (buf, payload) -> buf.writeUtf(payload.command(), 32767),
            buf -> new ExecuteCommandPayload(buf.readUtf(32767))
        );

    @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
}
