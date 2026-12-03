package com.dorsz3000.enchantment_expansion;

import net.minecraft.core.registries.BuiltInRegistries;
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

        if (damage <= 0.0F) {
            return;
        }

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

        var data = player.getPersistentData();

        String key = "ee_blood_repair_" + slot;
        String itemKey = key + "_item";

        if (stack.isEmpty()
                || !stack.isDamageableItem()
                || stack.getItem() instanceof ArmorItem) {

            data.remove(key);
            data.remove(itemKey);
            return;
        }

        int level = EnchantmentUtil.getLevel(
                player.registryAccess(),
                stack,
                EnchantmentKeys.BLOOD_REPAIR
        );

        if (level <= 0) {
            data.remove(key);
            data.remove(itemKey);
            return;
        }

        String currentItem = BuiltInRegistries.ITEM
                .getKey(stack.getItem())
                .toString();

        if (!currentItem.equals(data.getString(itemKey))) {
            data.putDouble(key, 0.0);
            data.putString(itemKey, currentItem);
        }

        double progress = data.getDouble(key);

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

        data.putDouble(key, progress);
    }
}
