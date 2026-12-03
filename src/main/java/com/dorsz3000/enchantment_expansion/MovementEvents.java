package com.dorsz3000.enchantment_expansion;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

@EventBusSubscriber(modid = EnchantmentExpansion.MOD_ID)
public final class MovementEvents {

    private MovementEvents() {
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }

        int doubleJump = EnchantmentUtil.getLevel(
                player.registryAccess(),
                player.getItemBySlot(EquipmentSlot.FEET),
                EnchantmentKeys.DOUBLE_JUMP
        );

        if (doubleJump > 0) {
            long lastJump = player.getPersistentData().getLong("ee_last_jump");

            if (player.onGround()) {
                player.getPersistentData().putLong("ee_last_jump", player.level().getGameTime());
                player.getPersistentData().putBoolean("ee_double_used", false);
            } else if (!player.getPersistentData().getBoolean("ee_double_used")
                    && player.level().getGameTime() - lastJump <= 40
                    && player.getDeltaMovement().y < -0.05) {

                if (player.getPersistentData().getBoolean("ee_jump_request")) {
                    Vec3 motion = player.getDeltaMovement();
                    player.setDeltaMovement(motion.x, 0.42, motion.z);
                    player.getPersistentData().putBoolean("ee_double_used", true);
                    player.getPersistentData().putBoolean("ee_jump_request", false);
                    player.hurtMarked = true;
                }
            }
        }
    }
}
