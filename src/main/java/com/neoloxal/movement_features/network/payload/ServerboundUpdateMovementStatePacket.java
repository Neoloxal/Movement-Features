package com.neoloxal.movement_features.network.payload;

import com.neoloxal.movement_features.MovementFeatures;
import com.neoloxal.movement_features.world.entity.movement_state.PlayerMovementStateMachine;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

import java.util.UUID;

public record ServerboundUpdateMovementStatePacket(UUID player, PlayerMovementStateMachine movementState) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<ServerboundUpdateMovementStatePacket> TYPE = new Type<>(ResourceLocation
            .fromNamespaceAndPath(MovementFeatures.MODID, "update_movement_state"));

    public static final StreamCodec<ByteBuf, ServerboundUpdateMovementStatePacket> STREAM_CODEC = StreamCodec.composite(
            UUIDUtil.STREAM_CODEC, ServerboundUpdateMovementStatePacket::player,
            PlayerMovementStateMachine.STREAM_CODEC, ServerboundUpdateMovementStatePacket::movementState,
            ServerboundUpdateMovementStatePacket::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
