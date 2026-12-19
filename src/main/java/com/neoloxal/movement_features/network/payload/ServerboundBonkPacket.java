package com.neoloxal.movement_features.network.payload;

import com.neoloxal.movement_features.MovementFeatures;
import com.neoloxal.movement_features.util.Vec3Util;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;

import java.util.UUID;

public record ServerboundBonkPacket(UUID player, Vec3 inVec) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<ServerboundBonkPacket> TYPE = new Type<>(ResourceLocation
            .fromNamespaceAndPath(MovementFeatures.MODID, "bonk_player"));

    public static final StreamCodec<ByteBuf, ServerboundBonkPacket> STREAM_CODEC = StreamCodec.composite(
            UUIDUtil.STREAM_CODEC, ServerboundBonkPacket::player,
            Vec3Util.STREAM_CODEC, ServerboundBonkPacket::inVec,
            ServerboundBonkPacket::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
