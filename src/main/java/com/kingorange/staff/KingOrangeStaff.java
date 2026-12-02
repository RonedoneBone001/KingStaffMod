package com.kingorange.staff;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.Level;

public final class KingOrangeStaff extends Item {
    public KingOrangeStaff(Properties properties) { super(properties.stacksTo(1).rarity(Rarity.EPIC)); }

    @Override
    public InteractionResult use(Level level, net.minecraft.world.entity.player.Player player, InteractionHand hand) {
        if (hand == InteractionHand.MAIN_HAND && !level.isClientSide() && player instanceof ServerPlayer serverPlayer) {
            AbilityActivation.activate(serverPlayer, player.getItemInHand(hand));
        }
        return InteractionResult.SUCCESS;
    }
}
