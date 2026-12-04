package com.dorsz3000.enchantment_expansion;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.EvokerFangs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingShieldBlockEvent;

@EventBusSubscriber(modid = EnchantmentExpansion.MOD_ID)
public final class ShieldEvents {

    private ShieldEvents() {
    }

    @SubscribeEvent
    public static void onBlockedDamage(LivingShieldBlockEvent event) {

        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }

        if (!event.getOriginalBlock() || !event.getBlocked()) {
            return;
        }

        LivingEntity attacker = getAttacker(event.getDamageSource());

        if (attacker == null) {
            return;
        }

        ItemStack shield = getShield(player);

        if (shield.isEmpty()) {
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

        if (evoker > 0
                && player.getRandom().nextFloat() < evoker * 0.15F) {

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

        if (chorus > 0
                && player.getRandom().nextFloat() < chorus * 0.05F) {

            attacker.randomTeleport(
                    attacker.getX() + (player.getRandom().nextDouble() - 0.5) * 16,
                    attacker.getY(),
                    attacker.getZ() + (player.getRandom().nextDouble() - 0.5) * 16,
                    true
            );
        }
    }

    private static LivingEntity getAttacker(
            net.minecraft.world.damagesource.DamageSource source
    ) {

        Entity attacker = source.getEntity();

        if (attacker instanceof LivingEntity living) {
            return living;
        }

        Entity direct = source.getDirectEntity();

        if (direct instanceof Projectile projectile
                && projectile.getOwner() instanceof LivingEntity owner) {
            return owner;
        }

        if (direct instanceof LivingEntity living) {
            return living;
        }

        return null;
    }

    private static ItemStack getShield(ServerPlayer player) {

        ItemStack active = player.getUseItem();

        if (!active.isEmpty() && active.is(Items.SHIELD)) {
            return active;
        }

        ItemStack offhand = player.getOffhandItem();

        if (offhand.is(Items.SHIELD)) {
            return offhand;
        }

        ItemStack mainhand = player.getMainHandItem();

        if (mainhand.is(Items.SHIELD)) {
            return mainhand;
        }

        return ItemStack.EMPTY;
    }
}
