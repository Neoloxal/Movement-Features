package com.neoloxal.movement_features.network.payload;

import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.neoloxal.movement_features.MovementFeatures;
import com.neoloxal.movement_features.world.entity.movement_state.PlayerMovementStateMachine;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

import java.util.UUID;


public record ClientboundMovementStateSuccessPacket(UUID player, PlayerMovementStateMachine oldState, PlayerMovementStateMachine newState) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<ClientboundMovementStateSuccessPacket> TYPE = new Type<>(ResourceLocation
            .fromNamespaceAndPath(MovementFeatures.MODID, "movement_state_update_success"));

    public static final StreamCodec<ByteBuf, ClientboundMovementStateSuccessPacket> STREAM_CODEC = StreamCodec.composite(
            UUIDUtil.STREAM_CODEC, ClientboundMovementStateSuccessPacket::player,
            PlayerMovementStateMachine.STREAM_CODEC, ClientboundMovementStateSuccessPacket::oldState,
            PlayerMovementStateMachine.STREAM_CODEC, ClientboundMovementStateSuccessPacket::newState,
            ClientboundMovementStateSuccessPacket::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
