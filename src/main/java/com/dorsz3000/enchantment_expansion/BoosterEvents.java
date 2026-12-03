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

        var data = player.getPersistentData();

        int booster = EnchantmentUtil.getLevel(
                player.registryAccess(),
                player.getItemBySlot(EquipmentSlot.CHEST),
                EnchantmentKeys.BOOSTER
        );

        long gameTime = player.level().getGameTime();

        if (data.getBoolean("ee_booster_request")) {

            data.putBoolean("ee_booster_request", false);

            long cooldown = data.getLong("ee_booster_cooldown");

            if (booster > 0
                    && player.isFallFlying()
                    && gameTime >= cooldown) {

                int duration = switch (booster) {
                    case 1 -> 30;
                    case 2 -> 40;
                    default -> 50;
                };

                data.putInt("ee_booster_ticks", duration);

                data.putLong(
                        "ee_booster_cooldown",
                        gameTime + 1200
                );
            }
        }

        int remaining = data.getInt("ee_booster_ticks");

        if (remaining <= 0) {
            return;
        }

        if (booster <= 0 || !player.isFallFlying()) {
            data.putInt("ee_booster_ticks", 0);
            return;
        }

        Vec3 look = player.getLookAngle();
        Vec3 motion = player.getDeltaMovement();

        Vec3 boost = new Vec3(
                look.x * 0.1 + (look.x * 1.5 - motion.x) * 0.5,
                look.y * 0.1 + (look.y * 1.5 - motion.y) * 0.5,
                look.z * 0.1 + (look.z * 1.5 - motion.z) * 0.5
        );

        player.setDeltaMovement(motion.add(boost));
        player.hurtMarked = true;

        data.putInt(
                "ee_booster_ticks",
                remaining - 1
        );
    }
}
