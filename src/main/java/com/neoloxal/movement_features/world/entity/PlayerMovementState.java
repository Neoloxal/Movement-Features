package com.neoloxal.movement_features.world.entity;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ByIdMap;
import net.minecraft.world.entity.EntityDimensions;

import java.util.function.IntFunction;

public enum PlayerMovementState {
    VANILLA,
    CRAWL;

    public static final IntFunction<PlayerMovementState> BY_ID = ByIdMap.continuous(PlayerMovementState::ordinal, values(), ByIdMap.OutOfBoundsStrategy.ZERO);
    public static final StreamCodec<ByteBuf, PlayerMovementState> STREAM_CODEC = ByteBufCodecs.idMapper(BY_ID, PlayerMovementState::ordinal);
    public static final Codec<PlayerMovementState> CODEC = Codec.INT.xmap(BY_ID::apply, PlayerMovementState::ordinal);

    final EntityDimensions entityDimensions;

    PlayerMovementState() {
        this(null);
    }

    PlayerMovementState(EntityDimensions entityDimensions) {
        this.entityDimensions = entityDimensions;
    }

    public EntityDimensions getEntityDimensions() {
        return entityDimensions;
    }
}
