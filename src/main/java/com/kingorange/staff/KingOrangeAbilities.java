package com.kingorange.staff;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public final class KingOrangeAbilities {
    private KingOrangeAbilities() {}

    public static void registerAll() {
        AbilityRegistry.register(Items.EMERALD_BLOCK, new Ability() {
            public String id() { return "emerald"; }
            public String translationKey() { return "ability.kingorangestaff.emerald"; }
            public int cooldownTicks() { return 0; }
            public void activate(ServerPlayer player, ItemStack staff) {
                player.heal(20.0F);
                player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 300, 1, true, true));
                player.level().playSound(null, player.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 1, 1);
                ServerParticleHelper.send(player.level(), player.blockPosition(), ParticleTypes.HAPPY_VILLAGER, 60, 1.2D);
            }
        });
        AbilityRegistry.register(Items.COMMAND_BLOCK, new CommandAbility());
        AbilityRegistry.register(Items.DIAMOND_BLOCK, new Ability() {
            public String id() { return "diamond"; }
            public String translationKey() { return "ability.kingorangestaff.diamond"; }
            public int cooldownTicks() { return 0; }
            public void activate(ServerPlayer player, ItemStack staff) { StaffCombatActions.breakFrontArea(player); }
        });
        AbilityRegistry.register(Items.GOLD_BLOCK, new Ability() {
            public String id() { return "gold"; }
            public String translationKey() { return "ability.kingorangestaff.gold"; }
            public int cooldownTicks() { return 0; }
            public void activate(ServerPlayer player, ItemStack staff) {
                player.addEffect(new MobEffectInstance(MobEffects.SPEED, 200, 2, true, true));
                player.level().playSound(null, player.blockPosition(), SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.PLAYERS, 0.8F, 1.8F);
                ServerParticleHelper.send(player.level(), player.blockPosition(), ParticleTypes.END_ROD, 80, 1.5D);
            }
        });
        AbilityRegistry.register(Items.TNT, new Ability() {
            public String id() { return "tnt"; }
            public String translationKey() { return "ability.kingorangestaff.tnt"; }
            public int cooldownTicks() { return 0; }
            public void activate(ServerPlayer player, ItemStack staff) {
                RaycastHelper.Hit hit = RaycastHelper.raycast(player, StaffCombatActions.STAFF_RANGE);
                BlockPos target = hit == null
                    ? BlockPos.containing(player.getEyePosition().add(player.getLookAngle().normalize().scale(20)))
                    : hit.pos();
                ServerLevel level = player.level();
                ScheduledActions.schedule(level.getServer(), 40, () -> {
                    if (player.isRemoved() || player.level() != level || !level.isLoaded(target)) return;
                    for (int i = 0; i < 10; i++) {
                        double dx = (i % 5 - 2) * 0.35D;
                        double dz = ((i / 5) - 0.5D) * 0.35D;
                        level.addFreshEntity(new PrimedTnt(level, target.getX() + 0.5D + dx,
                            target.getY() + 3.0D, target.getZ() + 0.5D + dz, player));
                    }
                });
            }
        });
        AbilityRegistry.register(Items.NETHERITE_BLOCK, new Ability() {
            public String id() { return "netherite"; }
            public String translationKey() { return "ability.kingorangestaff.netherite"; }
            public int cooldownTicks() { return 0; }
            public void activate(ServerPlayer player, ItemStack staff) { StaffCombatActions.breakFrontArea(player); }
        });
        AbilityRegistry.register(Items.AMETHYST_BLOCK, new Ability() {
            public String id() { return "amethyst"; }
            public String translationKey() { return "ability.kingorangestaff.amethyst"; }
            public int cooldownTicks() { return 0; }
            public void activate(ServerPlayer player, ItemStack staff) {
                ServerLevel level = player.level();
                Vec3 look = player.getLookAngle().normalize();
                level.playSound(null, player.blockPosition(), SoundEvents.WARDEN_SONIC_BOOM, SoundSource.PLAYERS, 1.5F, 1);
                for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(10))) {
                    if (entity == player) continue;
                    Vec3 delta = entity.position().subtract(player.position());
                    if (delta.lengthSqr() > 100 || delta.normalize().dot(look) < 0) continue;
                    entity.setDeltaMovement(entity.getDeltaMovement().add(look.x * 2, 0.7, look.z * 2));
                    entity.hurtMarked = true;
                }
                ServerParticleHelper.send(level, player.blockPosition(), ParticleTypes.SONIC_BOOM, 60, 10);
            }
        });
        AbilityRegistry.register(Items.REDSTONE_BLOCK, new Ability() {
            public String id() { return "redstone"; }
            public String translationKey() { return "ability.kingorangestaff.redstone"; }
            public int cooldownTicks() { return 0; }
            public void activate(ServerPlayer player, ItemStack staff) { StaffCombatActions.fireRedstoneLaser(player); }
        });
        AbilityRegistry.register(Items.QUARTZ_BLOCK, new Ability() {
            public String id() { return "quartz"; }
            public String translationKey() { return "ability.kingorangestaff.quartz"; }
            public int cooldownTicks() { return 0; }
            public boolean canActivate(ServerPlayer player, ItemStack staff) {
                return RaycastHelper.findSafeDestination(player.level(), BlockPos.containing(
                    player.position().add(player.getLookAngle().normalize().scale(10)))) != null;
            }
            public void activate(ServerPlayer player, ItemStack staff) {
                ServerLevel level = player.level();
                BlockPos target = BlockPos.containing(player.position().add(player.getLookAngle().normalize().scale(10)));
                BlockPos safe = RaycastHelper.findSafeDestination(level, target);
                if (safe == null) {
                    player.sendSystemMessage(Component.translatable("message.kingorangestaff.no_safe_destination"));
                    return;
                }
                level.playSound(null, player.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1, 1);
                player.teleportTo(safe.getX() + 0.5, safe.getY(), safe.getZ() + 0.5);
                level.playSound(null, safe, SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1, 1);
                ServerParticleHelper.send(level, safe, ParticleTypes.PORTAL, 100, 1);
            }
        });
    }
}
