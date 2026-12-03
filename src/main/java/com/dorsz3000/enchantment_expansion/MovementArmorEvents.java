package com.dorsz3000.enchantment_expansion;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.level.block.Blocks;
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

        if (honey > 0 && player.horizontalCollision
                && !player.onGround() && player.getDeltaMovement().y < 0) {

            double distance = data.getDouble("ee_honey_distance");
            distance += -player.getDeltaMovement().y;

            while (distance >= 3.0 && !leggings.isEmpty()
                    && leggings.isDamageableItem()) {

                leggings.hurtAndBreak(
                        1,
                        player,
                        EquipmentSlot.LEGS
                );

                distance -= 3.0;
            }

            data.putDouble("ee_honey_distance", distance);

            player.setDeltaMovement(
                    player.getDeltaMovement().x,
                    Math.max(player.getDeltaMovement().y, -0.12),
                    player.getDeltaMovement().z
            );

        } else {
            data.putDouble("ee_honey_distance", 0.0);
        }

        int lightStep = EnchantmentUtil.getLevel(
                player.registryAccess(),
                player.getItemBySlot(EquipmentSlot.FEET),
                EnchantmentKeys.LIGHT_STEP
        );

        if (lightStep > 0 && !player.isShiftKeyDown()) {

            var block = player.level()
                    .getBlockState(player.blockPosition().below())
                    .getBlock();

            if (block == Blocks.COBWEB
                    || block == Blocks.TRIPWIRE
                    || block == Blocks.TURTLE_EGG) {

                player.fallDistance = 0;
            }
        }
    }
}
