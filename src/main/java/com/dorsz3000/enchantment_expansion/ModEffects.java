package com.dorsz3000.enchantment_expansion;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.effect.MobEffect;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModEffects {

    public static final DeferredRegister<MobEffect> MOB_EFFECTS =
            DeferredRegister.create(
                    BuiltInRegistries.MOB_EFFECT,
                    EnchantmentExpansion.MOD_ID
            );

    public static final DeferredHolder<MobEffect, WitheringEffect> OBUMIERANIE =
            MOB_EFFECTS.register(
                    "obumieranie",
                    WitheringEffect::new
            );

    private ModEffects() {
    }
}
