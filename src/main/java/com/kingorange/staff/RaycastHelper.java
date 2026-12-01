package com.kingorange.staff;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public final class RaycastHelper {
    private RaycastHelper() {}

    public record Hit(BlockPos pos, Vec3 location) {}

    public static Hit raycast(ServerPlayer player, double distance) {
        Vec3 start = player.getEyePosition();
        Vec3 end = start.add(player.getLookAngle().normalize().scale(distance));
        BlockHitResult result = player.level().clip(new ClipContext(start, end,
            ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, player));
        if (result.getType() == HitResult.Type.MISS) return null;
        return new Hit(result.getBlockPos(), result.getLocation());
    }

    public static BlockPos findSafeDestination(ServerLevel level, BlockPos target) {
        for (int dy = 0; dy <= 3; dy++) {
            BlockPos feet = target.above(dy);
            BlockPos head = feet.above();
            BlockPos below = feet.below();
            if (level.isInWorldBounds(feet) && level.isInWorldBounds(head) && level.isInWorldBounds(below)
                && level.getBlockState(feet).isAir() && level.getBlockState(head).isAir()
                && level.getBlockState(below).isSolidRender()) {
                return feet;
            }
        }
        for (int dy = -3; dy < 0; dy++) {
            BlockPos feet = target.above(dy);
            BlockPos head = feet.above();
            BlockPos below = feet.below();
            if (level.isInWorldBounds(feet) && level.isInWorldBounds(head) && level.isInWorldBounds(below)
                && level.getBlockState(feet).isAir() && level.getBlockState(head).isAir()
                && level.getBlockState(below).isSolidRender()) {
                return feet;
            }
        }
        return null;
    }
}
