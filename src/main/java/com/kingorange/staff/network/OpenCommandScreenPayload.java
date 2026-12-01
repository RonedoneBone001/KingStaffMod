package com.kingorange.staff.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record OpenCommandScreenPayload(String prompt) implements CustomPacketPayload {
    public static final ResourceLocation ID_LOCATION = ResourceLocation.fromNamespaceAndPath("kingorangestaff", "open_command");
    public static final Type<OpenCommandScreenPayload> TYPE = new Type<>(ID_LOCATION);
    public static final StreamCodec<FriendlyByteBuf, OpenCommandScreenPayload> CODEC =
        StreamCodec.of(
            (buf, payload) -> buf.writeUtf(payload.prompt(), 32767),
            buf -> new OpenCommandScreenPayload(buf.readUtf(32767))
        );

    @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
}
