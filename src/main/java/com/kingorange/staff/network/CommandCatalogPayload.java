package com.kingorange.staff.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record CommandCatalogPayload(String commands) implements CustomPacketPayload {
    public static final Type<CommandCatalogPayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath("kingorangestaff", "command_catalog"));
    public static final StreamCodec<FriendlyByteBuf, CommandCatalogPayload> CODEC = StreamCodec.of(
        (buf, payload) -> buf.writeUtf(payload.commands(), 32767), buf -> new CommandCatalogPayload(buf.readUtf(32767)));
    @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
}
