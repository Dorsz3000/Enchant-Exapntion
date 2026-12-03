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

        int honey = EnchantmentUtil.getLevel(
                player.registryAccess(),
                player.getItemBySlot(EquipmentSlot.LEGS),
                EnchantmentKeys.HONEY_LEGGINGS
        );

        if (honey > 0 && player.horizontalCollision && !player.onGround()) {

            var stack = player.getItemBySlot(EquipmentSlot.LEGS);

            if (player.getDeltaMovement().y < 0) {
                player.setDeltaMovement(
                        player.getDeltaMovement().x,
                        Math.max(player.getDeltaMovement().y, -0.12),
                        player.getDeltaMovement().z
                );

                if (player.tickCount % 60 == 0 && stack.isDamageableItem()) {
                    stack.hurtAndBreak(
                            1,
                            player,
                            EquipmentSlot.LEGS
                    );
                }
            }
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
