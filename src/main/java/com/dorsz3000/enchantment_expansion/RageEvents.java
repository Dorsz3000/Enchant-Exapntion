package com.dorsz3000.enchantment_expansion;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;

@EventBusSubscriber(modid = EnchantmentExpansion.MOD_ID)
public final class RageEvents {

    private RageEvents() {
    }

    @SubscribeEvent
    public static void onDamage(LivingDamageEvent.Pre event) {
        if (!(event.getSource().getEntity() instanceof ServerPlayer player)) {
            return;
        }

        int rage = EnchantmentUtil.getLevel(
                player.registryAccess(),
                player.getItemBySlot(EquipmentSlot.CHEST),
                EnchantmentKeys.RAGE
        );

        if (rage <= 0) {
            return;
        }

        float threshold = switch (rage) {
            case 1 -> 0.15F;
            case 2 -> 0.20F;
            default -> 0.25F;
        };

        long expiration = player.getPersistentData()
                .getLong("enchantment_expansion_rage");

        boolean lowHealth = player.getHealth() / player.getMaxHealth() < threshold;
        boolean active = lowHealth || player.level().getGameTime() < expiration;

        if (lowHealth) {
            player.getPersistentData().putLong(
                    "enchantment_expansion_rage",
                    player.level().getGameTime() + 100
            );
        }

        if (active) {
            event.setNewDamage(event.getNewDamage() * 1.5F);
        }
    }
}
