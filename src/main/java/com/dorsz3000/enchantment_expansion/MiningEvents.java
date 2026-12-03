package com.dorsz3000.enchantment_expansion;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.BlockEvent;

@EventBusSubscriber(modid = EnchantmentExpansion.MOD_ID)
public final class MiningEvents {

    private MiningEvents() {
    }

    @SubscribeEvent
    public static void onBlockBreak(BlockEvent.BreakEvent event) {

        if (event.isCanceled()) {
            return;
        }

        if (!(event.getPlayer() instanceof ServerPlayer player)) {
            return;
        }

        ItemStack tool = player.getMainHandItem();

        int level = EnchantmentUtil.getLevel(
                player.registryAccess(),
                tool,
                EnchantmentKeys.SATIATING_MINING
        );

        String key = "ee_mining_counter";

        if (level <= 0) {
            player.getPersistentData().putInt(key, 0);
            return;
        }

        int counter = player.getPersistentData().getInt(key) + 1;

        int interval = switch (level) {
            case 1 -> 10;
            case 2 -> 8;
            default -> 6;
        };

        if (counter >= interval) {
            player.getFoodData().eat(1, 0.0F);
            counter = 0;
        }

        player.getPersistentData().putInt(key, counter);
    }
}
