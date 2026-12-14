package com.neoloxal.movement_features.network.payload;

import com.neoloxal.movement_features.MovementFeatures;
import com.neoloxal.movement_features.world.entity.movement_state.PlayerMovementStateMachine;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record ServerboundUpdateMovementStatePayload(PlayerMovementStateMachine movementState) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<ServerboundUpdateMovementStatePayload> TYPE = new Type<>(ResourceLocation
            .fromNamespaceAndPath(MovementFeatures.MODID, "update_movement_state"));

    public static final StreamCodec<ByteBuf, ServerboundUpdateMovementStatePayload> STREAM_CODEC = StreamCodec.composite(
            PlayerMovementStateMachine.STREAM_CODEC, ServerboundUpdateMovementStatePayload::movementState,
            ServerboundUpdateMovementStatePayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
