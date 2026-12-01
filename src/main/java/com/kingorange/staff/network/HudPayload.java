package com.kingorange.staff.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record HudPayload(String abilityId, int remainingTicks, int cooldownTicks) implements CustomPacketPayload {
    public static final ResourceLocation ID_LOCATION = ResourceLocation.fromNamespaceAndPath("kingorangestaff", "hud");
    public static final Type<HudPayload> TYPE = new Type<>(ID_LOCATION);
    public static final StreamCodec<FriendlyByteBuf, HudPayload> CODEC =
        StreamCodec.of(
            (buf, payload) -> {
                buf.writeUtf(payload.abilityId(), 128);
                buf.writeVarInt(payload.remainingTicks());
                buf.writeVarInt(payload.cooldownTicks());
            },
            buf -> new HudPayload(buf.readUtf(128), buf.readVarInt(), buf.readVarInt())
        );

    @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
}
