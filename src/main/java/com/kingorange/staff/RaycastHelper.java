package com.kingorange.staff;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public final class RaycastHelper {
    private RaycastHelper() {}
    public record Hit(BlockPos pos, Vec3 location, Direction face) {}

    public static Hit raycast(ServerPlayer player, double distance) {
        Vec3 start = player.getEyePosition();
        Vec3 end = start.add(player.getLookAngle().normalize().scale(distance));
        BlockHitResult result = player.level().clip(new ClipContext(start, end, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, player));
        return result.getType() == HitResult.Type.MISS ? null
            : new Hit(result.getBlockPos().immutable(), result.getLocation(), result.getDirection());
    }

    public static BlockPos findSafeDestination(ServerLevel level, BlockPos target) {
        for (int delta = 0; delta <= 3; delta++) {
            BlockPos feet = target.above(delta);
            if (safe(level, feet)) return feet;
        }
        for (int delta = -1; delta >= -3; delta--) {
            BlockPos feet = target.above(delta);
            if (safe(level, feet)) return feet;
        }
        return null;
    }

    private static boolean safe(ServerLevel level, BlockPos feet) {
        BlockPos head = feet.above();
        BlockPos floor = feet.below();
        return level.isInWorldBounds(feet) && level.isInWorldBounds(head) && level.isInWorldBounds(floor)
            && level.isLoaded(feet) && level.isLoaded(head) && level.isLoaded(floor)
            && level.getBlockState(feet).getCollisionShape(level, feet).isEmpty()
            && level.getBlockState(head).getCollisionShape(level, head).isEmpty()
            && level.getBlockState(floor).isSolidRender();
    }
}
