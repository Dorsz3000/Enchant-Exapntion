package com.dorsz3000.enchantment_expansion;

import java.util.UUID;

import net.minecraft.client.Minecraft;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

@EventBusSubscriber(
        modid = EnchantmentExpansion.MOD_ID,
        value = net.neoforged.api.distmarker.Dist.CLIENT
)
public final class ClientEvents {

    private static UUID trackedPlayer;
    private static boolean wasGrounded;
    private static boolean initialized;

    private ClientEvents() {
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {

        Minecraft minecraft = Minecraft.getInstance();

        if (minecraft.player == null || minecraft.level == null) {
            trackedPlayer = null;
            initialized = false;
            return;
        }

        UUID currentPlayer = minecraft.player.getUUID();

        if (!currentPlayer.equals(trackedPlayer)) {
            trackedPlayer = currentPlayer;
            wasGrounded = minecraft.player.onGround();
            initialized = true;
        }

        if (KeyBindings.DOUBLE_JUMP != null
                && KeyBindings.DOUBLE_JUMP.consumeClick()) {

            boolean airborne = !minecraft.player.onGround();

            if (initialized && airborne && !wasGrounded) {
                PacketDistributor.sendToServer(
                        new AbilityPayload(AbilityPayload.DOUBLE_JUMP)
                );
            }
        }

        if (KeyBindings.BOOSTER != null
                && KeyBindings.BOOSTER.consumeClick()
                && minecraft.player.isFallFlying()) {

            PacketDistributor.sendToServer(
                    new AbilityPayload(AbilityPayload.BOOSTER)
            );
        }

        wasGrounded = minecraft.player.onGround();
    }
}
