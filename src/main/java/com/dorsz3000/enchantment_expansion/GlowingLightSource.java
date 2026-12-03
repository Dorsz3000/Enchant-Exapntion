package com.dorsz3000.enchantment_expansion;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.state.BlockState;

public final class GlowingLightSource {

    private static ClientLevel activeLevel;
    private static BlockPos activePos;
    private static BlockState originalState;

    private static final BlockState LIGHT_STATE =
            Blocks.LIGHT.defaultBlockState()
                    .setValue(LightBlock.LEVEL, 14);

    private GlowingLightSource() {
    }

    public static void update(Minecraft minecraft) {

        if (minecraft.level == null || minecraft.player == null) {
            clear();
            return;
        }

        ClientLevel level = minecraft.level;

        if (activeLevel != null && activeLevel != level) {
            clear();
        }

        int glowing = EnchantmentUtil.getLevel(
                minecraft.player.registryAccess(),
                minecraft.player.getItemBySlot(
                        net.minecraft.world.entity.EquipmentSlot.HEAD
                ),
                EnchantmentKeys.GLOWING
        );

        if (glowing <= 0) {
            clear();
            return;
        }

        BlockPos target = minecraft.player.blockPosition().above();

        if (!level.hasChunkAt(target)) {
            clear();
            return;
        }

        if (activeLevel == level && target.equals(activePos)) {
            BlockState current = level.getBlockState(activePos);

            if (current.is(Blocks.LIGHT)
                    && current.getValue(LightBlock.LEVEL) == 14) {
                return;
            }

            clear();
        }

        clear();

        BlockState previous = level.getBlockState(target);

        if (!previous.isAir()) {
            target = minecraft.player.blockPosition();

            if (!level.hasChunkAt(target)
                    || !level.getBlockState(target).isAir()) {
                return;
            }

            previous = level.getBlockState(target);
        }

        if (level.setBlock(target, LIGHT_STATE, 3)) {
            activeLevel = level;
            activePos = target.immutable();
            originalState = previous;
        }
    }

    public static void clear() {

        if (activeLevel != null
                && activePos != null
                && originalState != null
                && activeLevel.hasChunkAt(activePos)) {

            BlockState current = activeLevel.getBlockState(activePos);

            if (current.is(Blocks.LIGHT)
                    && current.getValue(LightBlock.LEVEL) == 14) {

                activeLevel.setBlock(activePos, originalState, 3);
            }
        }

        activeLevel = null;
        activePos = null;
        originalState = null;
    }
}
