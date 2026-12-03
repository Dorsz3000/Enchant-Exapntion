package com.dorsz3000.enchantment_expansion;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

public class WitheringEffect extends MobEffect {

    public WitheringEffect() {
        super(MobEffectCategory.HARMFUL, 0x54205E);
    }

    @Override
    public boolean applyEffectTick(LivingEntity entity, int amplifier) {
        if (!entity.level().isClientSide()) {
            entity.hurt(
                    entity.damageSources().magic(),
                    1.0F
            );
        }

        return true;
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(
            int tickCount,
            int amplifier
    ) {
        int interval = amplifier >= 1 ? 10 : 20;
        return tickCount % interval == 0;
    }
}
