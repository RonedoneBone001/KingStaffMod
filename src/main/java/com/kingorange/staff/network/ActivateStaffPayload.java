package com.kingorange.staff.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record ActivateStaffPayload() implements CustomPacketPayload {
    public static final Identifier ID_LOCATION = Identifier.fromNamespaceAndPath("kingorangestaff", "activate_staff");
    public static final Type<ActivateStaffPayload> TYPE = new Type<>(ID_LOCATION);
    public static final StreamCodec<FriendlyByteBuf, ActivateStaffPayload> CODEC = StreamCodec.unit(new ActivateStaffPayload());
    @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
}
