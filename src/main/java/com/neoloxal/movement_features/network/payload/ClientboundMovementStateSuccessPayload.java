package com.neoloxal.movement_features.network.payload;

import com.neoloxal.movement_features.MovementFeatures;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record ClientboundMovementStateSuccessPayload() implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<ClientboundMovementStateSuccessPayload> TYPE = new Type<>(ResourceLocation
            .fromNamespaceAndPath(MovementFeatures.MODID, "movement_state_update_success"));

    public static final StreamCodec<ByteBuf, ClientboundMovementStateSuccessPayload> STREAM_CODEC = StreamCodec.unit(new ClientboundMovementStateSuccessPayload());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
