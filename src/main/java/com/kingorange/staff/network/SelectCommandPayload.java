package com.kingorange.staff.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record SelectCommandPayload(String command) implements CustomPacketPayload {
    public static final Type<SelectCommandPayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath("kingorangestaff", "select_command"));
    public static final StreamCodec<FriendlyByteBuf, SelectCommandPayload> CODEC = StreamCodec.of(
        (buf, payload) -> buf.writeUtf(payload.command(), 32767), buf -> new SelectCommandPayload(buf.readUtf(32767)));
    @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
}
