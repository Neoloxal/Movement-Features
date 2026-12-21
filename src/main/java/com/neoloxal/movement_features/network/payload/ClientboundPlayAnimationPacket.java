package com.neoloxal.movement_features.network.payload;

import com.neoloxal.movement_features.MovementFeatures;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

import java.util.UUID;

public record ClientboundPlayAnimationPacket(UUID player, ResourceLocation animationId) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<ClientboundPlayAnimationPacket> TYPE = new Type<>(ResourceLocation
            .fromNamespaceAndPath(MovementFeatures.MODID, "play_animation"));

    public static final StreamCodec<ByteBuf, ClientboundPlayAnimationPacket> STREAM_CODEC = StreamCodec.composite(
            UUIDUtil.STREAM_CODEC, ClientboundPlayAnimationPacket::player,
            ResourceLocation.STREAM_CODEC, ClientboundPlayAnimationPacket::animationId,
            ClientboundPlayAnimationPacket::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
