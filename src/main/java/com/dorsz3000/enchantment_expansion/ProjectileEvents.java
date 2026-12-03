package com.dorsz3000.enchantment_expansion;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

@EventBusSubscriber(modid = EnchantmentExpansion.MOD_ID)
public final class ProjectileEvents {

    private ProjectileEvents() {
    }

    @SubscribeEvent
    public static void onProjectileSpawn(EntityJoinLevelEvent event) {

        if (!(event.getEntity() instanceof AbstractArrow arrow)) {
            return;
        }

        if (!(arrow.getOwner() instanceof ServerPlayer player)) {
            return;
        }

        int lowGravity = EnchantmentUtil.getLevel(
                player.registryAccess(),
                player.getMainHandItem(),
                EnchantmentKeys.LOW_GRAVITY
        );

        int homing = EnchantmentUtil.getLevel(
                player.registryAccess(),
                player.getMainHandItem(),
                EnchantmentKeys.HOMING
        );

        arrow.getPersistentData().putInt("ee_low_gravity", lowGravity);
        arrow.getPersistentData().putInt("ee_homing", homing);
    }

    @SubscribeEvent
    public static void onArrowTick(EntityTickEvent.Post event) {

        if (!(event.getEntity() instanceof AbstractArrow arrow)
                || arrow.level().isClientSide()) {
            return;
        }

        Vec3 motion = arrow.getDeltaMovement();

        int lowGravity = arrow.getPersistentData().getInt("ee_low_gravity");

        if (lowGravity > 0
                && !arrow.isNoGravity()
                && motion.lengthSqr() > 1.0E-6) {

            double reduction = switch (lowGravity) {
                case 1 -> 0.25;
                case 2 -> 0.50;
                default -> 0.75;
            };

            arrow.setDeltaMovement(
                    motion.x,
                    motion.y + 0.05 * reduction,
                    motion.z
            );
        }

        int homing = arrow.getPersistentData().getInt("ee_homing");

        if (homing <= 0 || arrow.tickCount % 2 != 0) {
            return;
        }

        motion = arrow.getDeltaMovement();

        double speed = motion.length();

        if (speed < 0.01) {
            return;
        }

        Vec3 direction = motion.normalize();

        double maxDistance = homing == 1 ? 12.0 : 18.0;
        double maxSideDistance = homing == 1 ? 1.5 : 2.5;

        LivingEntity target = arrow.level().getEntitiesOfClass(
                LivingEntity.class,
                arrow.getBoundingBox().inflate(maxDistance),
                entity -> entity.isAlive()
                        && entity != arrow.getOwner()
                        && entity.isPickable()
        ).stream()
                .filter(entity -> {

                    Vec3 difference = entity.getBoundingBox()
                            .getCenter()
                            .subtract(arrow.position());

                    double forwardDistance = difference.dot(direction);

                    if (forwardDistance <= 0
                            || forwardDistance > maxDistance) {
                        return false;
                    }

                    Vec3 sideOffset = difference.subtract(
                            direction.scale(forwardDistance)
                    );

                    return sideOffset.lengthSqr()
                            <= maxSideDistance * maxSideDistance;
                })
                .min(java.util.Comparator.comparingDouble(
                        entity -> entity.distanceToSqr(arrow)
                ))
                .orElse(null);

        if (target == null) {
            return;
        }

        Vec3 targetDirection = target.getBoundingBox()
                .getCenter()
                .subtract(arrow.position())
                .normalize();

        double strength = homing == 1 ? 0.04 : 0.08;

        arrow.setDeltaMovement(
                motion.scale(1.0 - strength)
                        .add(targetDirection.scale(speed * strength))
        );

        arrow.hurtMarked = true;
    }
}
