package com.dorsz3000.enchantment_expansion;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;

@EventBusSubscriber(
        modid = EnchantmentExpansion.MOD_ID,
        bus = EventBusSubscriber.Bus.MOD
)
public final class NetworkHandler {

    private NetworkHandler() {
    }

    @SubscribeEvent
    public static void registerPayloads(RegisterPayloadHandlersEvent event) {

        event.registrar("1").playToServer(
                AbilityPayload.TYPE,
                AbilityPayload.STREAM_CODEC,
                NetworkHandler::handleAbility
        );
    }

    private static void handleAbility(
            AbilityPayload payload,
            IPayloadContext context
    ) {

        if (!(context.player() instanceof ServerPlayer player)
                || !player.isAlive()
                || player.isSpectator()
                || !payload.isKnownAbility()) {
            return;
        }

        switch (payload.ability()) {

            case AbilityPayload.DOUBLE_JUMP -> {
                int level = EnchantmentUtil.getLevel(
                        player.registryAccess(),
                        player.getItemBySlot(EquipmentSlot.FEET),
                        EnchantmentKeys.DOUBLE_JUMP
                );

                if (level > 0 && !player.onGround()) {
                    player.getPersistentData().putBoolean(
                            "ee_jump_request",
                            true
                    );
                }
            }

            case AbilityPayload.BOOSTER -> {
                int level = EnchantmentUtil.getLevel(
                        player.registryAccess(),
                        player.getItemBySlot(EquipmentSlot.CHEST),
                        EnchantmentKeys.BOOSTER
                );

                if (level > 0 && player.isFallFlying()) {
                    player.getPersistentData().putBoolean(
                            "ee_booster_request",
                            true
                    );
                }
            }

            default -> {
            }
        }
    }
}
