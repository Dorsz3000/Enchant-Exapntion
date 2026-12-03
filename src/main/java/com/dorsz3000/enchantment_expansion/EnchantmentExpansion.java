package com.dorsz3000.enchantment_expansion;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(EnchantmentExpansion.MOD_ID)
public class EnchantmentExpansion {

    public static final String MOD_ID = "enchantment_expansion";

    public EnchantmentExpansion(IEventBus modEventBus) {
        ModEffects.MOB_EFFECTS.register(modEventBus);
    }
}
