package com.dorsz3000.enchantment_expansion;

import java.util.List;

import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.Fireworks;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

@EventBusSubscriber(modid = EnchantmentExpansion.MOD_ID)
public final class BoosterEvents {

    private BoosterEvents() {
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {

        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }

        var data = player.getPersistentData();

        if (!data.getBoolean("ee_booster_request")) {
            return;
        }

        data.putBoolean("ee_booster_request", false);

        int booster = EnchantmentUtil.getLevel(
                player.registryAccess(),
                player.getItemBySlot(EquipmentSlot.CHEST),
                EnchantmentKeys.BOOSTER
        );

        if (booster <= 0 || !player.isFallFlying()) {
            return;
        }

        long gameTime = player.level().getGameTime();
        long cooldown = data.getLong("ee_booster_cooldown");

        if (gameTime < cooldown) {
            return;
        }

        ItemStack rocketStack = new ItemStack(Items.FIREWORK_ROCKET);

        rocketStack.set(
                DataComponents.FIREWORKS,
                new Fireworks(booster, List.of())
        );

        FireworkRocketEntity rocket = new FireworkRocketEntity(
                player.level(),
                rocketStack,
                player
        );

        player.level().addFreshEntity(rocket);

        data.putLong(
                "ee_booster_cooldown",
                gameTime + 1200
        );
    }
}
