package com.kingorange.staff;

import net.minecraft.core.BlockPos;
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

public final class KingOrangeAbilities {
    private KingOrangeAbilities() {}

    public static void registerAll() {
        AbilityRegistry.register(Items.EMERALD_BLOCK, new Ability() {
            public String id() { return "emerald"; }
            public String translationKey() { return "ability.kingorangestaff.emerald"; }
            public int cooldownTicks() { return 600; }
            public void activate(ServerPlayer player, ItemStack staff) {
                player.heal(20.0F);
                player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 300, 1, true, true));
                ServerLevel level = player.level();
                level.playSound(null, player.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 1.0F, 1.0F);
                ServerParticleHelper.send(level, player.blockPosition(), ParticleTypes.HAPPY_VILLAGER, 60, 1.2D);
            }
        });
        AbilityRegistry.register(Items.COMMAND_BLOCK, new CommandAbility());
        AbilityRegistry.register(Items.DIAMOND_BLOCK, new Ability() {
            public String id() { return "diamond"; }
            public String translationKey() { return "ability.kingorangestaff.diamond"; }
            public int cooldownTicks() { return 900; }
            public void activate(ServerPlayer player, ItemStack staff) {
                TemporaryBlockManager.INSTANCE.createSphere(player.level(), player.blockPosition(), 3,
                    Blocks.AIR.defaultBlockState(), Blocks.GLASS.defaultBlockState(), 100);
            }
        });
        AbilityRegistry.register(Items.GOLD_BLOCK, new Ability() {
            public String id() { return "gold"; }
            public String translationKey() { return "ability.kingorangestaff.gold"; }
            public int cooldownTicks() { return 600; }
            public void activate(ServerPlayer player, ItemStack staff) {
                player.addEffect(new MobEffectInstance(MobEffects.SPEED, 200, 2, true, true));
                player.level().playSound(null, player.blockPosition(), SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.PLAYERS, 0.8F, 1.8F);
                ServerParticleHelper.send(player.level(), player.blockPosition(), ParticleTypes.END_ROD, 80, 1.5D);
            }
        });
        AbilityRegistry.register(Items.TNT, new Ability() {
            public String id() { return "tnt"; }
            public String translationKey() { return "ability.kingorangestaff.tnt"; }
            public int cooldownTicks() { return 600; }
            public void activate(ServerPlayer player, ItemStack staff) {
                RaycastHelper.Hit hit = RaycastHelper.raycast(player, 64.0D);
                BlockPos target = (hit == null ? player.blockPosition().relative(player.getDirection(), 20) : hit.pos()).immutable();
                ServerLevel level = player.level();
                ScheduledActions.schedule(level.getServer(), 40, () -> {
                    if (player.isRemoved() || player.level() != level || !level.isLoaded(target)) return;
                    for (int i = 0; i < 10; i++) {
                        double dx = (i % 5 - 2) * 0.35D;
                        double dz = ((i / 5) - 0.5D) * 0.35D;
                        PrimedTnt tnt = new PrimedTnt(level, target.getX() + 0.5D + dx,
                            target.getY() + 3.0D, target.getZ() + 0.5D + dz, player);
                        level.addFreshEntity(tnt);
                    }
                });
            }
        });
        AbilityRegistry.register(Items.NETHERITE_BLOCK, new Ability() {
            public String id() { return "netherite"; }
            public String translationKey() { return "ability.kingorangestaff.netherite"; }
            public int cooldownTicks() { return 700; }
            public void activate(ServerPlayer player, ItemStack staff) {
                ServerLevel level = player.level();
                var direction = player.getDirection();
                BlockPos base = player.blockPosition().relative(direction, 2);
                for (int y = 0; y < 3; y++) for (int side = -2; side <= 2; side++) {
                    BlockPos pos = base.offset(-direction.getStepZ() * side, y, direction.getStepX() * side);
                    if (level.isInWorldBounds(pos) && level.isLoaded(pos) && level.getBlockState(pos).isAir()) {
                        TemporaryBlockManager.INSTANCE.add(level, pos, 100);
                        level.setBlock(pos, Blocks.FIRE.defaultBlockState(), 3);
                    }
                }
                for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(5))) {
                    if (entity != player) {
                        entity.setRemainingFireTicks(100);
                        entity.hurt(level.damageSources().inFire(), 4.0F);
                    }
                }
                level.playSound(null, player.blockPosition(), SoundEvents.FIRECHARGE_USE, SoundSource.PLAYERS, 1, 0.8F);
                ServerParticleHelper.send(level, player.blockPosition(), ParticleTypes.FLAME, 120, 5);
            }
        });
        AbilityRegistry.register(Items.AMETHYST_BLOCK, new Ability() {
            public String id() { return "amethyst"; }
            public String translationKey() { return "ability.kingorangestaff.amethyst"; }
            public int cooldownTicks() { return 500; }
            public void activate(ServerPlayer player, ItemStack staff) {
                ServerLevel level = player.level();
                var look = player.getLookAngle().normalize();
                level.playSound(null, player.blockPosition(), SoundEvents.WARDEN_SONIC_BOOM, SoundSource.PLAYERS, 1.5F, 1);
                for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(10))) {
                    if (entity == player) continue;
                    var delta = entity.position().subtract(player.position());
                    if (delta.lengthSqr() > 100 || delta.normalize().dot(look) < 0) continue;
                    entity.setDeltaMovement(entity.getDeltaMovement().add(look.x * 2, 0.7, look.z * 2));
                    entity.hurtMarked = true;
                }
                for (BlockPos pos : BlockPos.betweenClosed(player.blockPosition().offset(-10, -3, -10), player.blockPosition().offset(10, 3, 10))) {
                    if (pos.distSqr(player.blockPosition()) <= 100 && (level.getBlockState(pos).is(Blocks.GLASS)
                        || level.getBlockState(pos).is(Blocks.GLASS_PANE))) level.destroyBlock(pos.immutable(), false);
                }
                ServerParticleHelper.send(level, player.blockPosition(), ParticleTypes.SONIC_BOOM, 60, 10);
            }
        });
        AbilityRegistry.register(Items.REDSTONE_BLOCK, new Ability() {
            public String id() { return "redstone"; }
            public String translationKey() { return "ability.kingorangestaff.redstone"; }
            public int cooldownTicks() { return 650; }
            public void activate(ServerPlayer player, ItemStack staff) {
                ServerLevel level = player.level();
                for (LivingEntity living : level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(10))) {
                    if (living != player) living.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 200, 4, true, true));
                }
                level.playSound(null, player.blockPosition(), SoundEvents.REDSTONE_TORCH_BURNOUT, SoundSource.PLAYERS, 1, 0.5F);
                ServerParticleHelper.send(level, player.blockPosition(), new DustParticleOptions(0xFF2020, 1.5F), 100, 10);
                for (BlockPos pos : BlockPos.betweenClosed(player.blockPosition().offset(-10, -10, -10), player.blockPosition().offset(10, 10, 10))) {
                    if (!level.isLoaded(pos)) continue;
                    BlockState state = level.getBlockState(pos);
                    if (state.is(Blocks.REDSTONE_WIRE) || state.is(Blocks.LEVER) || state.getBlock() instanceof net.minecraft.world.level.block.ButtonBlock
                        || state.getBlock() instanceof net.minecraft.world.level.block.PressurePlateBlock) {
                        level.updateNeighborsAt(pos, state.getBlock());
                    }
                }
            }
        });
        AbilityRegistry.register(Items.QUARTZ_BLOCK, new Ability() {
            public String id() { return "quartz"; }
            public String translationKey() { return "ability.kingorangestaff.quartz"; }
            public int cooldownTicks() { return 400; }
            public boolean canActivate(ServerPlayer player, ItemStack staff) {
                return RaycastHelper.findSafeDestination(player.level(), BlockPos.containing(player.position().add(player.getLookAngle().normalize().scale(10)))) != null;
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
