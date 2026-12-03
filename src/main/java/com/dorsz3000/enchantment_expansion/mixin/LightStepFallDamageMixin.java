package com.dorsz3000.enchantment_expansion.mixin;

import com.dorsz3000.enchantment_expansion.LightStepHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class LightStepFallDamageMixin {

    @Inject(
            method = "causeFallDamage",
            at = @At("HEAD"),
            cancellable = true
    )
    private void enchantmentExpansion$preventFallDamage(
            float fallDistance,
            float multiplier,
            DamageSource source,
            CallbackInfoReturnable<Boolean> cir
    ) {

        if (!((Object) this instanceof Player player)) {
            return;
        }

        if (!LightStepHelper.hasLightStep(player)) {
            return;
        }

        BlockPos feet = player.blockPosition();

        boolean delicate = LightStepHelper.isLightStepBlock(
                player.level(),
                feet
        ) || LightStepHelper.isLightStepBlock(
                player.level(),
                feet.below()
        );

        if (delicate) {
            cir.setReturnValue(false);
        }
    }
}
