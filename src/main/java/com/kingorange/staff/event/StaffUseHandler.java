package com.kingorange.staff.event;

import com.kingorange.staff.ModItems;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;

public final class StaffUseHandler {
    private StaffUseHandler() {}

    public static void initialize() {
        UseItemCallback.EVENT.register((player, world, hand) -> {
            if (hand != InteractionHand.MAIN_HAND || !player.getMainHandItem().is(ModItems.KING_ORANGE_STAFF)) {
                return InteractionResult.PASS;
            }
            if (!world.isClientSide()) {
                return InteractionResult.SUCCESS;
            }
            return InteractionResult.PASS;
        });
    }
}
