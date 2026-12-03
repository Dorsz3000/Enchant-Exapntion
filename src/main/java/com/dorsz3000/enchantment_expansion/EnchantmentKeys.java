package com.dorsz3000.enchantment_expansion;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.enchantment.Enchantment;

public final class EnchantmentKeys {

    private EnchantmentKeys() {
    }

    public static ResourceKey<Enchantment> key(String name) {
        return ResourceKey.create(
                Registries.ENCHANTMENT,
                ResourceLocation.fromNamespaceAndPath(
                        EnchantmentExpansion.MOD_ID,
                        name
                )
        );
    }

    public static final ResourceKey<Enchantment> POISONING = key("poisoning");
    public static final ResourceKey<Enchantment> DOUBLE_JUMP = key("double_jump");
    public static final ResourceKey<Enchantment> RAGE = key("rage");
    public static final ResourceKey<Enchantment> EVOKER_SHIELD = key("evoker_shield");
    public static final ResourceKey<Enchantment> CHORUS_SHIELD = key("chorus_shield");
    public static final ResourceKey<Enchantment> GLOWING = key("glowing");
    public static final ResourceKey<Enchantment> HONEY_LEGGINGS = key("honey_leggings");
    public static final ResourceKey<Enchantment> LIGHT_STEP = key("light_step");
    public static final ResourceKey<Enchantment> SATIATING_MINING = key("satiating_mining");
    public static final ResourceKey<Enchantment> LOW_GRAVITY = key("low_gravity");
    public static final ResourceKey<Enchantment> HOMING = key("homing");
    public static final ResourceKey<Enchantment> PROTECTIVE_STRIKE = key("protective_strike");
    public static final ResourceKey<Enchantment> SPEED_STRIKE = key("speed_strike");
    public static final ResourceKey<Enchantment> BLOOD_REPAIR = key("blood_repair");
    public static final ResourceKey<Enchantment> SOFT_COLLISION = key("soft_collision");
    public static final ResourceKey<Enchantment> BOOSTER = key("booster");
    public static final ResourceKey<Enchantment> DODGE = key("dodge");
    public static final ResourceKey<Enchantment> WITHERING = key("withering");
}
