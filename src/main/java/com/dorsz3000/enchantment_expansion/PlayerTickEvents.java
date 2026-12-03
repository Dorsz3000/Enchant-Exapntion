package com.dorsz3000.enchantment_expansion;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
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

        int glowing = EnchantmentUtil.getLevel(
                player.registryAccess(),
                player.getItemBySlot(EquipmentSlot.HEAD),
                EnchantmentKeys.GLOWING
        );

        if (glowing > 0) {
            player.getPersistentData().putBoolean("enchantment_expansion_glowing", true);
        } else {
            player.getPersistentData().remove("enchantment_expansion_glowing");
        }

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
