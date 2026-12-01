package com.kingorange.staff;

import com.kingorange.staff.network.CommandScreenPayload;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.List;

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
                TemporaryBlockManager.INSTANCE.createSphere(player.level(), player.blockPosition(), 3, Blocks.AIR.defaultBlockState(), Blocks.GLASS.defaultBlockState(), 100);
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
                BlockPos target = hit != null ? hit.pos() : player.blockPosition().relative(player.getDirection(), 20);
                player.level().getServer().execute(() -> {});
                player.level().getServer().tell(new net.minecraft.server.TickTask(
                    player.level().getServer().getTickCount() + 40,
                    () -> spawnTnt(player, target)
                ));
            }
            private void spawnTnt(ServerPlayer player, BlockPos target) {
                ServerLevel level = player.level();
                for (int i = 0; i < 10; i++) {
                    double dx = (i % 5 - 2) * 0.35D;
                    double dz = ((i / 5) - 0.5D) * 0.35D;
                    PrimedTnt tnt = new PrimedTnt(level, target.getX() + 0.5D + dx, target.getY() + 3.0D, target.getZ() + 0.5D + dz, player);
                    tnt.setFuse(40);
                    level.addFreshEntity(tnt);
                }
            }
        });

        AbilityRegistry.register(Items.NETHERITE_BLOCK, new Ability() {
            public String id() { return "netherite"; }
            public String translationKey() { return "ability.kingorangestaff.netherite"; }
            public int cooldownTicks() { return 700; }
            public void activate(ServerPlayer player, ItemStack staff) {
                ServerLevel level = player.level();
                net.minecraft.core.Direction direction = player.getDirection();
                BlockPos base = player.blockPosition().relative(direction, 2);
                for (int y = 0; y < 3; y++) {
                    for (int side = -2; side <= 2; side++) {
                        BlockPos pos = base.offset(-direction.getStepZ() * side, y, direction.getStepX() * side);
                        if (level.isInWorldBounds(pos) && level.getBlockState(pos).isAir()) {
                            level.setBlock(pos, Blocks.FIRE.defaultBlockState(), 3);
                            TemporaryBlockManager.INSTANCE.add(level, pos, 100);
                        }
                    }
                }
                for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(5.0D))) {
                    if (entity != player) {
                        entity.setRemainingFireTicks(100);
                        entity.hurt(level.damageSources().inFire(), 4.0F);
                    }
                }
                level.playSound(null, player.blockPosition(), SoundEvents.FIRECHARGE_USE, SoundSource.PLAYERS, 1.0F, 0.8F);
                ServerParticleHelper.send(level, player.blockPosition(), ParticleTypes.FLAME, 120, 5.0D);
            }
        });

        AbilityRegistry.register(Items.AMETHYST_BLOCK, new Ability() {
            public String id() { return "amethyst"; }
            public String translationKey() { return "ability.kingorangestaff.amethyst"; }
            public int cooldownTicks() { return 500; }
            public void activate(ServerPlayer player, ItemStack staff) {
                ServerLevel level = player.level();
                level.playSound(null, player.blockPosition(), SoundEvents.WARDEN_SONIC_BOOM, SoundSource.PLAYERS, 1.5F, 1.0F);
                for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(10.0D))) {
                    if (entity == player) continue;
                    double dx = entity.getX() - player.getX();
                    double dz = entity.getZ() - player.getZ();
                    double distance = Math.sqrt(dx * dx + dz * dz);
                    if (distance > 10.0D) continue;
                    if (dx * player.getLookAngle().x + dz * player.getLookAngle().z < 0.0D) continue;
                    entity.setDeltaMovement(entity.getDeltaMovement().add(player.getLookAngle().x * 2.0D, 0.7D, player.getLookAngle().z * 2.0D));
                    entity.hurtMarked = true;
                }
                for (BlockPos pos : BlockPos.betweenClosed(player.blockPosition().offset(-10, -3, -10), player.blockPosition().offset(10, 3, 10))) {
                    if (pos.distSqr(player.blockPosition()) <= 100.0D && level.getBlockState(pos).is(Blocks.GLASS) ||
                        pos.distSqr(player.blockPosition()) <= 100.0D && level.getBlockState(pos).is(Blocks.GLASS_PANE)) {
                        level.destroyBlock(pos.immutable(), false);
                    }
                }
                ServerParticleHelper.send(level, player.blockPosition(), ParticleTypes.SONIC_BOOM, 60, 10.0D);
            }
        });

        AbilityRegistry.register(Items.REDSTONE_BLOCK, new Ability() {
            public String id() { return "redstone"; }
            public String translationKey() { return "ability.kingorangestaff.redstone"; }
            public int cooldownTicks() { return 650; }
            public void activate(ServerPlayer player, ItemStack staff) {
                ServerLevel level = player.level();
                for (Entity entity : level.getEntities(player, player.getBoundingBox().inflate(10.0D))) {
                    if (entity instanceof LivingEntity living) {
                        living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 200, 4, true, true));
                    }
                }
                level.playSound(null, player.blockPosition(), SoundEvents.REDSTONE_TORCH_BURNOUT, SoundSource.PLAYERS, 1.0F, 0.5F);
                ServerParticleHelper.send(level, player.blockPosition(), ParticleTypes.DUST, 100, 10.0D);
                for (BlockPos pos : BlockPos.betweenClosed(player.blockPosition().offset(-10, -10, -10), player.blockPosition().offset(10, 10, 10))) {
                    BlockState state = level.getBlockState(pos);
                    if (state.is(Blocks.REDSTONE_WIRE) || state.is(Blocks.LEVER) || state.is(Blocks.STONE_BUTTON) || state.is(Blocks.OAK_PRESSURE_PLATE)) {
                        level.blockEvent(pos, state.getBlock(), 0, 1);
                    }
                }
            }
        });

        AbilityRegistry.register(Items.QUARTZ_BLOCK, new Ability() {
            public String id() { return "quartz"; }
            public String translationKey() { return "ability.kingorangestaff.quartz"; }
            public int cooldownTicks() { return 400; }
            public void activate(ServerPlayer player, ItemStack staff) {
                ServerLevel level = player.level();
                net.minecraft.world.phys.Vec3 look = player.getLookAngle().normalize();
                net.minecraft.world.phys.Vec3 destination = player.position().add(look.scale(10.0D));
                BlockPos pos = BlockPos.containing(destination);
                if (pos.getY() < level.getMinY() || pos.getY() >= level.getMaxY()) return;
                BlockPos safeFeet = RaycastHelper.findSafeDestination(level, pos);
                if (safeFeet == null) {
                    player.sendSystemMessage(Component.translatable("message.kingorangestaff.no_safe_destination"));
                    return;
                }
                level.playSound(null, player.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.0F, 1.0F);
                player.teleportTo(level, safeFeet.getX() + 0.5D, safeFeet.getY(), safeFeet.getZ() + 0.5D, player.getYRot(), player.getXRot());
                level.playSound(null, safeFeet, SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.0F, 1.0F);
                ServerParticleHelper.send(level, safeFeet, ParticleTypes.PORTAL, 100, 1.0D);
            }
        });
    }
}
