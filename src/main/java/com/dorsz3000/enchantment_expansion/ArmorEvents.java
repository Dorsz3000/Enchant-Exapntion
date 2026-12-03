package com.dorsz3000.enchantment_expansion;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

@EventBusSubscriber(modid = EnchantmentExpansion.MOD_ID)
public final class ArmorEvents {

    private ArmorEvents() {
    }

    @SubscribeEvent
    public static void onDamage(LivingIncomingDamageEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }

        int softCollision = EnchantmentUtil.getLevel(
                player.registryAccess(),
                player.getItemBySlot(EquipmentSlot.HEAD),
                EnchantmentKeys.SOFT_COLLISION
        );

        if (softCollision > 0
                && player.isFallFlying()
                && event.getSource().is(net.minecraft.world.damagesource.DamageTypeTags.IS_FALL)) {
            event.setAmount(event.getAmount() * 0.25F);
        }
    }
}
