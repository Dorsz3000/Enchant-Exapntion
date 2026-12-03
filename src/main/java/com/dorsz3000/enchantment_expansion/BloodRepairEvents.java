package com.dorsz3000.enchantment_expansion;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Items;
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

        repair(player, player.getMainHandItem(), damage, "main");
        repair(player, player.getOffhandItem(), damage, "off");

        ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);

        if (!chest.isEmpty() && chest.is(Items.ELYTRA)) {
            repair(player, chest, damage, "elytra");
        }
    }

    private static void repair(
            ServerPlayer player,
            ItemStack stack,
            float damage,
            String slot
    ) {
        if (stack.isEmpty()
                || !stack.isDamageableItem()
                || stack.getItem() instanceof ArmorItem) {
            return;
        }

        int level = EnchantmentUtil.getLevel(
                player.registryAccess(),
                stack,
                EnchantmentKeys.BLOOD_REPAIR
        );

        if (level <= 0) {
            return;
        }

        String key = "ee_blood_repair_" + slot;

        double progress = player.getPersistentData().getDouble(key);

        progress += switch (level) {
            case 1 -> damage / 2.0;
            case 2 -> damage;
            default -> damage * 2.0;
        };

        int repairAmount = (int) progress;
        progress -= repairAmount;

        if (repairAmount > 0) {
            stack.setDamageValue(
                    Math.max(0, stack.getDamageValue() - repairAmount)
            );
        }

        player.getPersistentData().putDouble(key, progress);
    }
}
