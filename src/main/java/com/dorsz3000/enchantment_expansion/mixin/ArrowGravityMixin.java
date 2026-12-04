package com.dorsz3000.enchantment_expansion.mixin;

import com.dorsz3000.enchantment_expansion.EnchantmentExpansion;
import net.minecraft.world.entity.projectile.AbstractArrow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractArrow.class)
public abstract class ArrowGravityMixin {

    @Inject(
            method = "getDefaultGravity()D",
            at = @At("RETURN"),
            cancellable = true
    )
    private void enchantmentExpansion$reduceArrowGravity(
            CallbackInfoReturnable<Double> cir
    ) {

        AbstractArrow arrow = (AbstractArrow) (Object) this;

        int level = arrow.getPersistentData()
                .getInt("ee_low_gravity");

        if (level <= 0) {
            return;
        }

        double reduction = switch (level) {
            case 1 -> 0.25;
            case 2 -> 0.50;
            default -> 0.75;
        };

        cir.setReturnValue(
                cir.getReturnValue() * (1.0 - reduction)
        );
    }
}
