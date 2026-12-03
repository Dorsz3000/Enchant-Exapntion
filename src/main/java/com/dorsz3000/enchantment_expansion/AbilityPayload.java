package com.dorsz3000.enchantment_expansion;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record AbilityPayload(int ability) implements CustomPacketPayload {

    public static final int DOUBLE_JUMP = 0;
    public static final int BOOSTER = 1;

    public static final Type<AbilityPayload> TYPE =
            new Type<>(
                    ResourceLocation.fromNamespaceAndPath(
                            EnchantmentExpansion.MOD_ID,
                            "ability_request"
                    )
            );

    public static final StreamCodec<ByteBuf, AbilityPayload> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.VAR_INT,
                    AbilityPayload::ability,
                    AbilityPayload::new
            );

    public boolean isKnownAbility() {
        return ability == DOUBLE_JUMP || ability == BOOSTER;
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
