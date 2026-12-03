package com.dorsz3000.enchantment_expansion;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

@EventBusSubscriber(modid = EnchantmentExpansion.MOD_ID)
public final class BoosterEvents {

    private BoosterEvents() {
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }

        int booster = EnchantmentUtil.getLevel(
                player.registryAccess(),
                player.getItemBySlot(EquipmentSlot.CHEST),
                EnchantmentKeys.BOOSTER
        );

        if (booster <= 0 || !player.isFallFlying()) {
            return;
        }

        long cooldown = player.getPersistentData().getLong("ee_booster_cooldown");

        if (player.getPersistentData().getBoolean("ee_booster_request")
                && player.level().getGameTime() >= cooldown) {

            Vec3 look = player.getLookAngle();
            Vec3 motion = player.getDeltaMovement();

            double strength = 0.1 + (0.1 * booster);

            player.setDeltaMovement(
                    motion.x + look.x * strength,
                    motion.y + look.y * strength,
                    motion.z + look.z * strength
            );

            player.hurtMarked = true;
            player.getPersistentData().putLong(
                    "ee_booster_cooldown",
                    player.level().getGameTime() + 1200
            );
            player.getPersistentData().putBoolean("ee_booster_request", false);
        }
    }
}
