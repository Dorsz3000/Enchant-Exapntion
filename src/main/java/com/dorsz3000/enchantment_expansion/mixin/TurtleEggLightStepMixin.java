package com.dorsz3000.enchantment_expansion.mixin;

import com.dorsz3000.enchantment_expansion.EnchantmentKeys;
import com.dorsz3000.enchantment_expansion.EnchantmentUtil;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.TurtleEggBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TurtleEggBlock.class)
public abstract class TurtleEggLightStepMixin {

    private static boolean enchantmentExpansion$hasLightStep(Entity entity) {

        if (!(entity instanceof Player player)
                || player.isShiftKeyDown()) {
            return false;
        }

        return EnchantmentUtil.getLevel(
                player.registryAccess(),
                player.getItemBySlot(EquipmentSlot.FEET),
                EnchantmentKeys.LIGHT_STEP
        ) > 0;
    }

    @Inject(
            method = "stepOn",
            at = @At("HEAD"),
            cancellable = true
    )
    private void enchantmentExpansion$protectEggs(
            Level level,
            BlockPos pos,
            BlockState state,
            Entity entity,
            CallbackInfo ci
    ) {
        if (enchantmentExpansion$hasLightStep(entity)) {
            ci.cancel();
        }
    }

    @Inject(
            method = "fallOn",
            at = @At("HEAD"),
            cancellable = true
    )
    private void enchantmentExpansion$preventFallDamage(
            Level level,
            BlockState state,
            BlockPos pos,
            Entity entity,
            float fallDistance,
            CallbackInfo ci
    ) {
        if (enchantmentExpansion$hasLightStep(entity)) {
            ci.cancel();
        }
    }
}
