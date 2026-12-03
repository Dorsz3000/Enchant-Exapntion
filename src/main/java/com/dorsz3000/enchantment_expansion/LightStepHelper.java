package com.dorsz3000.enchantment_expansion;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;

public final class LightStepHelper {

    public static final TagKey<Block> LIGHT_STEP_BLOCKS =
            TagKey.create(
                    Registries.BLOCK,
                    ResourceLocation.fromNamespaceAndPath(
                            EnchantmentExpansion.MOD_ID,
                            "light_step_blocks"
                    )
            );

    private LightStepHelper() {
    }

    public static boolean hasLightStep(Entity entity) {

        if (!(entity instanceof Player player)
                || player.isShiftKeyDown()
                || player.isSpectator()) {
            return false;
        }

        return EnchantmentUtil.getLevel(
                player.registryAccess(),
                player.getItemBySlot(EquipmentSlot.FEET),
                EnchantmentKeys.LIGHT_STEP
        ) > 0;
    }

    public static boolean isLightStepBlock(
            LevelReader level,
            BlockPos pos
    ) {
        return level.getBlockState(pos).is(LIGHT_STEP_BLOCKS);
    }
}
