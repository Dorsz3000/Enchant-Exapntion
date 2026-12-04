package com.dorsz3000.enchantment_expansion;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

@EventBusSubscriber(modid = EnchantmentExpansion.MOD_ID)
public final class MovementArmorEvents {

    private MovementArmorEvents() {
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {

        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }

        var data = player.getPersistentData();

        int honey = EnchantmentUtil.getLevel(
                player.registryAccess(),
                player.getItemBySlot(EquipmentSlot.LEGS),
                EnchantmentKeys.HONEY_LEGGINGS
        );

        var leggings = player.getItemBySlot(EquipmentSlot.LEGS);

        double currentY = player.getY();
        double previousY = data.getDouble("ee_honey_last_y");

        boolean hasPreviousY = data.contains("ee_honey_last_y");

        boolean touchingWall = player.horizontalCollision || isNearWall(player);

        boolean sliding = honey > 0
                && touchingWall
                && !player.onGround()
                && !player.isFallFlying();

        if (sliding) {

            var motion = player.getDeltaMovement();

            if (motion.y <= 0.0) {
                player.setDeltaMovement(
                        motion.x,
                        Math.max(motion.y, -0.12),
                        motion.z
                );
            }

            double distance = data.getDouble("ee_honey_distance");

            if (hasPreviousY) {
                distance += Math.max(0.0, previousY - currentY);
            }

            while (distance >= 3.0
                    && !leggings.isEmpty()
                    && leggings.isDamageableItem()) {

                leggings.hurtAndBreak(
                        1,
                        player,
                        EquipmentSlot.LEGS
                );

                distance -= 3.0;
            }

            data.putDouble("ee_honey_distance", distance);

        } else {
            data.putDouble("ee_honey_distance", 0.0);
        }

        data.putDouble("ee_honey_last_y", currentY);
    }

    private static boolean isNearWall(ServerPlayer player) {

        AABB box = player.getBoundingBox();
        double distance = 0.04;

        return !player.level().noCollision(
                player,
                box.move(distance, 0, 0)
        ) || !player.level().noCollision(
                player,
                box.move(-distance, 0, 0)
        ) || !player.level().noCollision(
                player,
                box.move(0, 0, distance)
        ) || !player.level().noCollision(
                player,
                box.move(0, 0, -distance)
        );
    }
}
