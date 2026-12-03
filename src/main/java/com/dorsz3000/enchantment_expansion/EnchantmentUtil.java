package com.dorsz3000.enchantment_expansion;

import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

public final class EnchantmentUtil {

    private EnchantmentUtil() {
    }

    public static int getLevel(
            RegistryAccess registryAccess,
            ItemStack stack,
            net.minecraft.resources.ResourceKey<Enchantment> key
    ) {
        if (stack.isEmpty()) {
            return 0;
        }

        Holder<Enchantment> enchantment = registryAccess
                .lookupOrThrow(Registries.ENCHANTMENT)
                .get(key)
                .orElse(null);

        if (enchantment == null) {
            return 0;
        }

        return EnchantmentHelper.getItemEnchantmentLevel(enchantment, stack);
    }
}
