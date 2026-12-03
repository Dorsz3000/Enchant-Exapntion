package com.dorsz3000.enchantment_expansion;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

@EventBusSubscriber(modid = EnchantmentExpansion.MOD_ID)
public final class PlayerTickEvents {

    private PlayerTickEvents() {
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {

        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }

        // GLOWING
        int glowing = EnchantmentUtil.getLevel(
                player.registryAccess(),
                player.getItemBySlot(EquipmentSlot.HEAD),
                EnchantmentKeys.GLOWING
        );

        player.getPersistentData().putBoolean(
                "enchantment_expansion_glowing",
                glowing > 0
        );

        // RAGE
        int rage = EnchantmentUtil.getLevel(
                player.registryAccess(),
                player.getItemBySlot(EquipmentSlot.CHEST),
                EnchantmentKeys.RAGE
        );

        if (rage > 0) {

            float threshold = switch (rage) {
                case 1 -> 0.15F;
                case 2 -> 0.20F;
                default -> 0.25F;
            };

            if (player.getHealth() / player.getMaxHealth() < threshold) {
                player.getPersistentData().putLong(
                        "enchantment_expansion_rage",
                        player.level().getGameTime() + 100
                );
            }
        }
    }
}
