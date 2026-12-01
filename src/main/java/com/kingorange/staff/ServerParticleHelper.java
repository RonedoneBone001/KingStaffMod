package com.kingorange.staff;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.BlockPos;

public final class ServerParticleHelper {
    private ServerParticleHelper() {}

    public static void send(ServerLevel level, BlockPos center, ParticleOptions particle, int count, double radius) {
        level.sendParticles(particle, center.getX() + 0.5D, center.getY() + 1.0D, center.getZ() + 0.5D,
            count, radius, radius, radius, 0.05D);
    }
}
