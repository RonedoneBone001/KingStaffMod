package com.kingorange.staff;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public final class TemporaryBlockManager {
    public static final TemporaryBlockManager INSTANCE = new TemporaryBlockManager();

    private final Map<ServerLevel, Map<BlockPos, SavedBlock>> restorations = new ConcurrentHashMap<>();

    private record SavedBlock(BlockState state, long restoreTick) {}

    private TemporaryBlockManager() {}

    public void tick(ServerLevel level, long currentTick) {
        Map<BlockPos, SavedBlock> map = restorations.get(level);
        if (map == null) return;
        Iterator<Map.Entry<BlockPos, SavedBlock>> iterator = map.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<BlockPos, SavedBlock> entry = iterator.next();
            if (currentTick >= entry.getValue().restoreTick()) {
                BlockPos pos = entry.getKey();
                if (level.isLoaded(pos)) {
                    level.setBlock(pos, entry.getValue().state, 3);
                }
                iterator.remove();
            }
        }
    }

    public void add(ServerLevel level, BlockPos pos, int durationTicks) {
        if (!level.isLoaded(pos) || !level.isInWorldBounds(pos)) return;
        BlockState original = level.getBlockState(pos);
        restorations.computeIfAbsent(level, ignored -> new ConcurrentHashMap<>())
            .put(pos.immutable(), new SavedBlock(original, level.getServer().getTickCount() + durationTicks));
    }

    public void createSphere(ServerLevel level, BlockPos center, int radius, BlockState filler,
                             BlockState boundary, int durationTicks) {
        long restoreAt = level.getServer().getTickCount() + durationTicks;
        Map<BlockPos, SavedBlock> map = restorations.computeIfAbsent(level, ignored -> new ConcurrentHashMap<>());
        for (BlockPos pos : BlockPos.betweenClosed(
            center.offset(-radius, -radius, -radius), center.offset(radius, radius, radius))) {
            if (!level.isInWorldBounds(pos) || !level.isLoaded(pos)) continue;
            double distanceSquared = pos.distSqr(center);
            if (distanceSquared <= radius * radius && distanceSquared >= (radius - 1) * (radius - 1)) {
                BlockState current = level.getBlockState(pos);
                if (!current.isAir() && !current.is(Blocks.WATER) && !current.is(Blocks.LAVA)) continue;
                map.putIfAbsent(pos.immutable(), new SavedBlock(current, restoreAt));
                level.setBlock(pos, boundary, 3);
            }
        }
    }
}
