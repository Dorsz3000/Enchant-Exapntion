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

        var data = player.getPersistentData();

        int doubleJump = EnchantmentUtil.getLevel(
                player.registryAccess(),
                player.getItemBySlot(EquipmentSlot.FEET),
                EnchantmentKeys.DOUBLE_JUMP
        );

        if (doubleJump <= 0) {
            data.putBoolean("ee_jump_request", false);
            data.putBoolean("ee_double_used", false);
            return;
        }

        long gameTime = player.level().getGameTime();

        if (player.onGround()) {
            data.putLong("ee_last_jump", gameTime);
            data.putBoolean("ee_double_used", false);
            data.putBoolean("ee_jump_request", false);
            return;
        }

        if (data.getBoolean("ee_jump_request")) {

            data.putBoolean("ee_jump_request", false);

            long lastJump = data.getLong("ee_last_jump");
            long elapsed = gameTime - lastJump;

            boolean withinTime = elapsed >= 0 && elapsed <= 40;
            boolean alreadyUsed = data.getBoolean("ee_double_used");

            if (withinTime && !alreadyUsed) {

                Vec3 motion = player.getDeltaMovement();

                player.setDeltaMovement(
                        motion.x,
                        0.52,
                        motion.z
                );

                data.putBoolean("ee_double_used", true);
                player.hurtMarked = true;
            }
        }
    }
}
