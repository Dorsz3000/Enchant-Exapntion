package com.dorsz3000.enchantment_expansion;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;

@EventBusSubscriber(modid = EnchantmentExpansion.MOD_ID)
public final class BloodRepairEvents {

    private BloodRepairEvents() {
    }

    @SubscribeEvent
    public static void onDamage(LivingDamageEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }

        float damage = event.getNewDamage();

        repair(player, player.getMainHandItem(), damage);
        repair(player, player.getOffhandItem(), damage);
        repair(player, player.getItemBySlot(EquipmentSlot.CHEST), damage);
    }

    private static void repair(ServerPlayer player, ItemStack stack, float damage) {
        int level = EnchantmentUtil.getLevel(
                player.registryAccess(),
                stack,
                EnchantmentKeys.BLOOD_REPAIR
        );

        if (level <= 0 || stack.isEmpty() || !stack.isDamageableItem()) {
            return;
        }

        int amount = switch (level) {
            case 1 -> (int) (damage / 2.0F);
            case 2 -> (int) damage;
            default -> (int) (damage * 2.0F);
        };

        if (amount > 0) {
            stack.setDamageValue(Math.max(0, stack.getDamageValue() - amount));
        }
    }
}
