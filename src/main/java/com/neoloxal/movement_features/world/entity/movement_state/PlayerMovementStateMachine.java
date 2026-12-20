package com.neoloxal.movement_features.world.entity.movement_state;

import com.mojang.serialization.Codec;
import com.neoloxal.movement_features.util.PlayerMovementStateUtil;
import com.neoloxal.movement_features.world.entity.movement_state.state.*;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ByIdMap;
import net.minecraft.world.entity.player.Player;
import net.neoforged.fml.common.asm.enumextension.IExtensibleEnum;

import java.util.function.IntFunction;

public enum PlayerMovementStateMachine implements IExtensibleEnum {
    VANILLA(new VanillaMovementState()),
    CRAWL(new CrawlMovementState()),
    DIVE(new DiveMovementState()),
    SLIDE(new SlideMovementState()),
    ROLL(new RollMovementState()),
    DODGE_LEFT(new DodgeLeftMovementState()),
    DODGE_RIGHT(new DodgeRightMovementState()),
    BULLET_TIME(new BulletTimeMovementState());

    public static final IntFunction<PlayerMovementStateMachine> BY_ID = ByIdMap.continuous(PlayerMovementStateMachine::ordinal, values(), ByIdMap.OutOfBoundsStrategy.ZERO);
    public static final StreamCodec<ByteBuf, PlayerMovementStateMachine> STREAM_CODEC = ByteBufCodecs.idMapper(BY_ID, PlayerMovementStateMachine::ordinal);
    public static final Codec<PlayerMovementStateMachine> CODEC = Codec.INT.xmap(BY_ID::apply, PlayerMovementStateMachine::ordinal);

    final AbstractPlayerMovementState playerMovementState;

    PlayerMovementStateMachine(AbstractPlayerMovementState playerMovementState) {
        this.playerMovementState = playerMovementState;
    }

    public AbstractPlayerMovementState getMovementState() {
        return playerMovementState;
    }

    public void setAsMovementState(Player player, boolean serverSide) {
        PlayerMovementStateUtil.sendStatePayload(player, getMovementState(), serverSide);
    }
}
