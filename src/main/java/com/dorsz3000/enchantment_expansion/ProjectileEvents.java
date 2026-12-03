package com.dorsz3000.enchantment_expansion;

import net.minecraft.server.level.ServerPlayer;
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
        if (!(event.getEntity() instanceof AbstractArrow arrow)) {
            return;
        }

        int lowGravity = arrow.getPersistentData().getInt("ee_low_gravity");

        if (lowGravity > 0 && !arrow.isNoGravity()) {
            Vec3 motion = arrow.getDeltaMovement();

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

        if (homing > 0 && arrow.tickCount % 2 == 0) {
            var target = arrow.level().getEntitiesOfClass(
                    net.minecraft.world.entity.LivingEntity.class,
                    arrow.getBoundingBox().inflate(homing == 1 ? 3.0 : 5.0),
                    entity -> entity.isAlive()
                            && entity != arrow.getOwner()
                            && entity.isPickable()
            ).stream().min(java.util.Comparator.comparingDouble(
                    entity -> entity.distanceToSqr(arrow)
            )).orElse(null);

            if (target != null) {
                Vec3 direction = target.getBoundingBox().getCenter()
                        .subtract(arrow.position())
                        .normalize();

                Vec3 current = arrow.getDeltaMovement();

                double strength = homing == 1 ? 0.04 : 0.08;

                arrow.setDeltaMovement(
                        current.scale(1.0 - strength)
                                .add(direction.scale(current.length() * strength))
                );
            }
        }
    }
}
