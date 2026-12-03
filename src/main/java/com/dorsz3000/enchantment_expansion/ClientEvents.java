package com.dorsz3000.enchantment_expansion;

import net.minecraft.client.Minecraft;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

@EventBusSubscriber(modid = EnchantmentExpansion.MOD_ID, value = net.neoforged.api.distmarker.Dist.CLIENT)
public final class ClientEvents {

    private ClientEvents() {
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();

        if (minecraft.player == null || minecraft.level == null) {
            return;
        }

        if (KeyBindings.DOUBLE_JUMP.consumeClick()) {
            minecraft.player.getPersistentData().putBoolean(
                    "ee_double_jump_request",
                    true
            );
        }

        if (KeyBindings.BOOSTER.consumeClick()) {
            minecraft.player.getPersistentData().putBoolean(
                    "ee_booster_request",
                    true
            );
        }
    }
}
