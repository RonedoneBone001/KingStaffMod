package com.kingorange.staff;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class StaffCombatActions {
    public static final double STAFF_RANGE = 50.0D;
    private static final DustParticleOptions RED_LASER = new DustParticleOptions(0xFF2020, 1.2F);

    private StaffCombatActions() {}

    public static void fireRedstoneLaser(ServerPlayer player) {
        ServerLevel level = player.level();
        Vec3 start = player.getEyePosition();
        Vec3 direction = player.getLookAngle().normalize();
        Vec3 end = start.add(direction.scale(STAFF_RANGE));
        RaycastHelper.Hit blockHit = RaycastHelper.raycast(player, STAFF_RANGE);
        Vec3 hitPoint = blockHit == null ? end : blockHit.location();

        LivingEntity nearest = null;
        double nearestDistance = start.distanceToSqr(hitPoint);
        AABB search = new AABB(start, hitPoint).inflate(1.0D);
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, search, entity -> entity != player && entity.isAlive())) {
            var intersection = entity.getBoundingBox().inflate(0.25D).clip(start, hitPoint);
            if (intersection.isPresent()) {
                double distance = start.distanceToSqr(intersection.get());
                if (distance < nearestDistance) {
                    nearestDistance = distance;
                    nearest = entity;
                    hitPoint = intersection.get();
                }
            }
        }
        if (nearest != null) nearest.hurt(level.damageSources().playerAttack(player), 10.0F);
        spawnBeam(level, start, hitPoint, RED_LASER);
    }

    public static void breakFrontArea(ServerPlayer player) {
        ServerLevel level = player.level();
        Direction facing = player.getDirection();
        Direction side = facing.getClockWise();
        RaycastHelper.Hit hit = RaycastHelper.raycast(player, STAFF_RANGE);
        BlockPos center = hit == null
            ? BlockPos.containing(player.getEyePosition().add(player.getLookAngle().normalize().scale(10.0D)))
            : hit.pos();
        for (int horizontal = -5; horizontal < 5; horizontal++) {
            for (int vertical = -5; vertical < 5; vertical++) {
                BlockPos pos = center.relative(side, horizontal).above(vertical);
                if (!level.isInWorldBounds(pos) || !level.isLoaded(pos)) continue;
                BlockState state = level.getBlockState(pos);
                if (state.isAir() || state.is(Blocks.BEDROCK) || state.getDestroySpeed(level, pos) < 0) continue;
                level.destroyBlock(pos, true, player);
            }
        }
    }

    public static void placeAimedBlock(ServerPlayer player) {
        RaycastHelper.Hit hit = RaycastHelper.raycast(player, STAFF_RANGE);
        if (hit == null) return;
        ServerLevel level = player.level();
        BlockPos target = hit.pos().relative(hit.face());
        if (!level.isInWorldBounds(target) || !level.isLoaded(target) || !level.getBlockState(target).canBeReplaced()) return;
        var block = player.getOffhandItem().is(Items.DIAMOND_BLOCK) ? Blocks.DIAMOND_BLOCK : Blocks.NETHERITE_BLOCK;
        level.setBlock(target, block.defaultBlockState(), 3);
    }

    private static void spawnBeam(ServerLevel level, Vec3 start, Vec3 end, DustParticleOptions particle) {
        Vec3 delta = end.subtract(start);
        double length = delta.length();
        int steps = Math.max(1, (int) Math.ceil(length * 3.0D));
        for (int i = 0; i <= steps; i++) {
            Vec3 point = start.add(delta.scale((double) i / steps));
            level.sendParticles(particle, point.x, point.y, point.z, 1, 0, 0, 0, 0);
        }
    }
}
