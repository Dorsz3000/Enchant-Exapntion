package com.dorsz3000.enchantment_expansion;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.EvokerFangs;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;

@EventBusSubscriber(modid = EnchantmentExpansion.MOD_ID)
public final class ShieldEvents {

    private ShieldEvents() {
    }

    @SubscribeEvent
    public static void onBlockedDamage(LivingDamageEvent.Pre event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }

        if (!player.isBlocking()) {
            return;
        }

        if (!(event.getSource().getEntity() instanceof LivingEntity attacker)) {
            return;
        }

        var shield = player.getUseItem();

        if (shield.isEmpty() || !shield.is(Items.SHIELD)) {
            return;
        }

        int evoker = EnchantmentUtil.getLevel(
                player.registryAccess(),
                shield,
                EnchantmentKeys.EVOKER_SHIELD
        );

        int chorus = EnchantmentUtil.getLevel(
                player.registryAccess(),
                shield,
                EnchantmentKeys.CHORUS_SHIELD
        );

        if (evoker > 0) {
            float chance = evoker * 0.15F;

            if (player.getRandom().nextFloat() < chance) {
                Vec3 position = attacker.position();

                EvokerFangs fangs = new EvokerFangs(
                        player.level(),
                        position.x,
                        position.y,
                        position.z,
                        attacker.getYRot(),
                        0,
                        player
                );

                player.level().addFreshEntity(fangs);
            }
        }

        if (chorus > 0 && player.getRandom().nextFloat() < chorus * 0.05F) {
            attacker.randomTeleport(
                    attacker.getX() + (player.getRandom().nextDouble() - 0.5) * 16,
                    attacker.getY(),
                    attacker.getZ() + (player.getRandom().nextDouble() - 0.5) * 16,
                    true
            );
        }
    }
}
