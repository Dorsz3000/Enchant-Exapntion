package com.dorsz3000.enchantment_expansion;

import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.ItemEnchantments;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

@EventBusSubscriber(
        modid = EnchantmentExpansion.MOD_ID,
        value = Dist.CLIENT
)
public final class EnchantmentTooltipEvents {

    private EnchantmentTooltipEvents() {
    }

    @SubscribeEvent
    public static void onItemTooltip(ItemTooltipEvent event) {

        ItemEnchantments enchantments =
                EnchantmentHelper.getEnchantmentsForCrafting(event.getItemStack());

        for (Holder<Enchantment> holder : enchantments.keySet()) {

            ResourceKey<Enchantment> key =
                    holder.unwrapKey().orElse(null);

            if (key == null) {
                continue;
            }

            if (!key.location().getNamespace()
                    .equals(EnchantmentExpansion.MOD_ID)) {
                continue;
            }

            String name = key.location().getPath();

            event.getToolTip().add(
                    Component.translatable(
                            "enchantment." + EnchantmentExpansion.MOD_ID
                                    + "." + name + ".desc"
                    ).withStyle(ChatFormatting.GRAY)
            );

            boolean rare = switch (name) {
                case "double_jump",
                     "honey_leggings",
                     "light_step",
                     "homing",
                     "booster",
                     "withering" -> true;

                default -> false;
            };

            event.getToolTip().add(
                    Component.translatable(
                            "enchantment." + EnchantmentExpansion.MOD_ID
                                    + ".rarity." + (rare ? "rare" : "common")
                    ).withStyle(ChatFormatting.DARK_BLUE)
            );
        }
    }
}
