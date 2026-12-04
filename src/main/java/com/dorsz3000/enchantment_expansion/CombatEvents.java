package com.dorsz3000.enchantment_expansion;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

@EventBusSubscriber(modid = EnchantmentExpansion.MOD_ID)
public final class CombatEvents {

    private CombatEvents() {
    }

    @SubscribeEvent
    public static void onIncomingDamage(LivingIncomingDamageEvent event) {

        if (!(event.getSource().getDirectEntity() instanceof ServerPlayer player)) {
            return;
        }

        LivingEntity target = event.getEntity();

        int poisoning = EnchantmentUtil.getLevel(
                player.registryAccess(),
                player.getMainHandItem(),
                EnchantmentKeys.POISONING
        );

        if (poisoning > 0
                && !target.getType().is(net.minecraft.tags.EntityTypeTags.UNDEAD)) {

            target.addEffect(new MobEffectInstance(
                    MobEffects.POISON,
                    (2 + poisoning) * 20,
                    0
            ));
        }

        int withering = EnchantmentUtil.getLevel(
                player.registryAccess(),
                player.getMainHandItem(),
                EnchantmentKeys.WITHERING
        );

        float chance = switch (withering) {
            case 1 -> 0.35F;
            case 2 -> 0.35F;
            case 3 -> 0.50F;
            default -> 0.0F;
        };

        if (withering > 0
                && player.getRandom().nextFloat() < chance) {

            target.addEffect(new MobEffectInstance(
                    ModEffects.OBUMIERANIE,
                    80,
                    withering == 3 ? 1 : 0
            ));
        }
    }

    @SubscribeEvent
    public static void onLivingDeath(LivingDeathEvent event) {

        if (!(event.getSource().getDirectEntity() instanceof ServerPlayer player)) {
            return;
        }

        int protective = EnchantmentUtil.getLevel(
                player.registryAccess(),
                player.getMainHandItem(),
                EnchantmentKeys.PROTECTIVE_STRIKE
        );

        int speed = EnchantmentUtil.getLevel(
                player.registryAccess(),
                player.getMainHandItem(),
                EnchantmentKeys.SPEED_STRIKE
        );

        if (protective > 0) {
            player.addEffect(new MobEffectInstance(
                    MobEffects.DAMAGE_RESISTANCE,
                    (2 + protective) * 20,
                    1
            ));
        }

        if (speed > 0) {
            player.addEffect(new MobEffectInstance(
                    MobEffects.MOVEMENT_SPEED,
                    (2 + speed) * 20,
                    1
            ));
        }
    }
}
