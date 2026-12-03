package com.dorsz3000.enchantment_expansion;

import net.minecraft.server.level.ServerPlayer;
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
                player.getInventory().getArmor(1),
                EnchantmentKeys.DODGE
        );

        if (dodge > 0
                && !event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)
                && player.getRandom().nextFloat() < 0.05F) {

            event.setCanceled(true);
        }

        int rage = EnchantmentUtil.getLevel(
                player.registryAccess(),
                player.getInventory().getArmor(2),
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
