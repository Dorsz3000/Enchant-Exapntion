package com.dorsz3000.enchantment_expansion;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import org.lwjgl.glfw.GLFW;

@EventBusSubscriber(
        modid = EnchantmentExpansion.MOD_ID,
        bus = EventBusSubscriber.Bus.MOD,
        value = net.neoforged.api.distmarker.Dist.CLIENT
)
public final class KeyBindings {

    public static KeyMapping DOUBLE_JUMP;
    public static KeyMapping BOOSTER;

    private KeyBindings() {
    }

    @SubscribeEvent
    public static void register(RegisterKeyMappingsEvent event) {

        DOUBLE_JUMP = new KeyMapping(
                "key.enchantment_expansion.double_jump",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_SPACE,
                "key.categories.enchantment_expansion"
        );

        BOOSTER = new KeyMapping(
                "key.enchantment_expansion.booster",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_LEFT_SHIFT,
                "key.categories.enchantment_expansion"
        );

        event.register(DOUBLE_JUMP);
        event.register(BOOSTER);
    }
}
