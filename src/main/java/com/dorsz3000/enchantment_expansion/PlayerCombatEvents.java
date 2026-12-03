package com.dorsz3000.enchantment_expansion;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.tags.DamageTypeTags;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

@EventBusSubscriber(modid = EnchantmentExpansion.MOD_ID)
public final class PlayerCombatEvents {

    private PlayerCombatEvents() {
    }

    @SubscribeEvent
    public static void onIncomingDamage(LivingIncomingDamageEvent event) {

        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }

        int dodge = EnchantmentUtil.getLevel(
                player.registryAccess(),
                player.getItemBySlot(EquipmentSlot.LEGS),
                EnchantmentKeys.DODGE
        );

        if (dodge > 0
                && !event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)
                && player.getRandom().nextFloat() < 0.05F) {

            event.setCanceled(true);
        }
    }
}
