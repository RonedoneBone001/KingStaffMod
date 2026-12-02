package com.kingorange.staff;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.TntEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;
import org.joml.Vector3f;

public class KingOrangeStaff extends Item {
    public KingOrangeStaff(Settings settings) {
        super(settings);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack staffStack = user.getStackInHand(hand);
        ItemStack offhandStack = user.getOffHandStack();

        if (world.isClient()) {
            if (offhandStack.isOf(Items.COMMAND_BLOCK)) {
                MinecraftClient.getInstance().execute(() ->
                        MinecraftClient.getInstance().setScreen(new KingStaffGui()));
                return TypedActionResult.success(staffStack);
            }
            return TypedActionResult.pass(staffStack);
        }

        if (user.getItemCooldownManager().isCoolingDown(staffStack.getItem())) {
            return TypedActionResult.pass(staffStack);
        }
        user.getItemCooldownManager().set(staffStack.getItem(), 20);

        Vec3d start = user.getEyePos();
        Vec3d direction = user.getRotationVec(1.0F);
        Vec3d end = start.add(direction.multiply(100));
        RaycastContext context = new RaycastContext(start, end, RaycastContext.ShapeType.OUTLINE,
                RaycastContext.FluidHandling.NONE, user);
        BlockHitResult hitResult = world.raycast(context);
        Vec3d targetPos = hitResult.getType() == HitResult.Type.BLOCK ? hitResult.getPos() : end;

        applyAbility((ServerWorld) world, user, offhandStack, targetPos);
        return TypedActionResult.success(staffStack);
    }

    private void applyAbility(ServerWorld world, PlayerEntity user, ItemStack blockStack, Vec3d targetPos) {
        world.playSound(null, user.getX(), user.getY(), user.getZ(),
                SoundEvents.ENTITY_ILLUSIONER_CAST_SPELL, SoundCategory.PLAYERS, 1.0f, 1.0f);

        if (blockStack.isOf(Items.EMERALD_BLOCK)) {
            user.heal(20.0f);
            user.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 300, 2));
            world.spawnParticles(ParticleTypes.HAPPY_VILLAGER,
                    user.getX(), user.getY() + 1, user.getZ(), 30, 1, 1, 1, 0.1);
        } else if (blockStack.isOf(Items.DIAMOND_BLOCK)) {
            for (int x = -3; x <= 3; x++) {
                for (int z = -3; z <= 3; z++) {
                    BlockPos p = user.getBlockPos().add(x, 0, z);
                    if (world.getBlockState(p).isAir() && x * x + z * z <= 9) {
                        world.setBlockState(p, net.minecraft.block.Blocks.DIAMOND_BLOCK.getDefaultState());
                    }
                }
            }
            world.spawnParticles(ParticleTypes.END_ROD,
                    user.getX(), user.getY() + 1, user.getZ(), 100, 3, 3, 3, 0.1);
        } else if (blockStack.isOf(Items.GOLD_BLOCK)) {
            user.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 200, 4));
            world.spawnParticles(ParticleTypes.ELECTRIC_SPARK,
                    user.getX(), user.getY(), user.getZ(), 50, 1, 1, 1, 0.5);
            world.playSound(null, user.getX(), user.getY(), user.getZ(),
                    SoundEvents.ENTITY_LIGHTNING_BOLT_THUNDER, SoundCategory.PLAYERS, 1.0f, 2.0f);
        } else if (blockStack.isOf(Items.TNT)) {
            for (int i = 0; i < 10; i++) {
                TntEntity tnt = new TntEntity(EntityType.TNT, world);
                tnt.setPosition(targetPos.x + (Math.random() * 4 - 2),
                        targetPos.y + 5, targetPos.z + (Math.random() * 4 - 2));
                tnt.setFuse(40);
                world.spawnEntity(tnt);
            }
            world.playSound(null, targetPos.x, targetPos.y, targetPos.z,
                    SoundEvents.ENTITY_TNT_PRIMED, SoundCategory.PLAYERS, 2.0f, 0.8f);
        } else if (blockStack.isOf(Items.NETHERITE_BLOCK)) {
            world.getEntitiesByClass(LivingEntity.class,
                    user.getBoundingBox().expand(20), entity -> entity != user)
                    .forEach(entity -> entity.setOnFireFor(10));
            world.spawnParticles(ParticleTypes.FLAME,
                    targetPos.x, targetPos.y, targetPos.z, 100, 2, 2, 2, 0.2);
            world.playSound(null, targetPos.x, targetPos.y, targetPos.z,
                    SoundEvents.ITEM_FIRECHARGE_USE, SoundCategory.PLAYERS, 2.0f, 0.5f);
        } else if (blockStack.isOf(Items.AMETHYST_BLOCK)) {
            world.getEntitiesByClass(LivingEntity.class,
                    user.getBoundingBox().expand(20), entity -> entity != user).forEach(entity -> {
                        Vec3d push = new Vec3d(entity.getX() - user.getX(),
                                entity.getY() - user.getY(), entity.getZ() - user.getZ())
                                .normalize().multiply(2.0);
                        entity.setVelocity(push.x, 0.5, push.z);
                    });
            world.playSound(null, user.getX(), user.getY(), user.getZ(),
                    SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME, SoundCategory.PLAYERS, 2.0f, 0.5f);
        } else if (blockStack.isOf(Items.REDSTONE_BLOCK)) {
            world.getEntitiesByClass(LivingEntity.class,
                    user.getBoundingBox().expand(20), entity -> entity != user)
                    .forEach(entity -> entity.addStatusEffect(
                            new StatusEffectInstance(StatusEffects.SLOWNESS, 100, 4)));
            world.spawnParticles(new DustParticleEffect(new Vector3f(1.0F, 0.0F, 0.0F), 1.0F),
                    user.getX(), user.getY() + 1, user.getZ(), 50, 3, 3, 3, 0.1);
        } else if (blockStack.isOf(Items.QUARTZ_BLOCK)) {
            Vec3d teleportPos = new Vec3d(user.getX(), user.getY(), user.getZ())
                    .add(user.getRotationVec(1.0F).multiply(10));
            user.requestTeleport(teleportPos.x, teleportPos.y, teleportPos.z);
            world.spawnParticles(ParticleTypes.PORTAL,
                    teleportPos.x, teleportPos.y + 1, teleportPos.z, 50, 1, 1, 1, 0.5);
            world.playSound(null, teleportPos.x, teleportPos.y, teleportPos.z,
                    SoundEvents.ENTITY_ENDERMAN_TELEPORT, SoundCategory.PLAYERS, 1.0f, 1.0f);
        }
    }
}
