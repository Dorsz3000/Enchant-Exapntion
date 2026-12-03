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

        long expiration = player.getPersistentData()
                .getLong("enchantment_expansion_rage");

        boolean active = player.level().getGameTime() < expiration;

        if (active) {
            event.setNewDamage(event.getNewDamage() * 1.5F);
        }
    }
}
