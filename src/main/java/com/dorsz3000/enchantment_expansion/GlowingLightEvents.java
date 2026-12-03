package com.dorsz3000.enchantment_expansion;

import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

@EventBusSubscriber(
        modid = EnchantmentExpansion.MOD_ID,
        value = Dist.CLIENT
)
public final class GlowingLightEvents {

    private GlowingLightEvents() {
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        GlowingLightSource.update(Minecraft.getInstance());
    }
}
