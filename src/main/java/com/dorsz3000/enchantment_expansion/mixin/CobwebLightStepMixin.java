package com.dorsz3000.enchantment_expansion.mixin;

import com.dorsz3000.enchantment_expansion.LightStepHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.WebBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WebBlock.class)
public abstract class CobwebLightStepMixin {

    @Inject(
            method = "entityInside",
            at = @At("HEAD"),
            cancellable = true
    )
    private void enchantmentExpansion$preventCobwebSlowdown(
            BlockState state,
            Level level,
            BlockPos pos,
            Entity entity,
            CallbackInfo ci
    ) {
        if (LightStepHelper.hasLightStep(entity)) {
            ci.cancel();
        }
    }
}
