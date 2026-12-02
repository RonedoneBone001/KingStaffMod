package com.kingorange.staff.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record FireStaffActionPayload() implements CustomPacketPayload {
    public static final Type<FireStaffActionPayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath("kingorangestaff", "fire_staff_action"));
    public static final StreamCodec<FriendlyByteBuf, FireStaffActionPayload> CODEC = StreamCodec.unit(new FireStaffActionPayload());
    @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
}
