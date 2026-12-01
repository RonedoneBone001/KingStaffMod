package com.kingorange.staff.event;

import com.kingorange.staff.Ability;
import com.kingorange.staff.AbilityRegistry;
import com.kingorange.staff.ModItems;
import com.kingorange.staff.network.ActivateStaffPayload;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.InteractionHand;

public final class StaffUseHandler {
    private StaffUseHandler() {}

    public static void initialize() {
        UseItemCallback.EVENT.register((player, world, hand) -> {
            ItemStack stack = player.getItemInHand(hand);
            if (!stack.is(ModItems.KING_ORANGE_STAFF) || hand != InteractionHand.MAIN_HAND) {
                return InteractionResultHolder.pass(stack);
            }
            if (world.isClientSide()) {
                ServerPlayNetworking.send(new ActivateStaffPayload());
                return InteractionResultHolder.success(stack);
            }
            Ability ability = AbilityRegistry.get(player.getOffhandItem().getItem());
            if (ability == null) {
                player.sendSystemMessage(net.minecraft.network.chat.Component.translatable("message.kingorangestaff.no_offhand"));
                return InteractionResultHolder.success(stack);
            }
            return InteractionResultHolder.success(stack);
        });
    }
}
