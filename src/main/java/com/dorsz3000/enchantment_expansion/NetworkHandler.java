package com.dorsz3000.enchantment_expansion;

import net.minecraft.server.level.ServerPlayer;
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

        if (!(context.player() instanceof ServerPlayer player)) {
            return;
        }

        switch (payload.ability()) {

            case AbilityPayload.DOUBLE_JUMP ->
                    player.getPersistentData().putBoolean(
                            "ee_jump_request",
                            true
                    );

            case AbilityPayload.BOOSTER ->
                    player.getPersistentData().putBoolean(
                            "ee_booster_request",
                            true
                    );

            default -> {
            }
        }
    }
}
