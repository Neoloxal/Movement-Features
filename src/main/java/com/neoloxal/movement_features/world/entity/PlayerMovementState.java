package com.neoloxal.movement_features.world.entity;

import com.mojang.serialization.Codec;
import com.neoloxal.movement_features.keymapping.MFKeyMappings;
import com.neoloxal.movement_features.network.payload.ServerboundUpdateMovementStatePayload;
import com.neoloxal.movement_features.util.KeyStateEntranceReaction;
import io.netty.buffer.ByteBuf;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ByIdMap;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.common.util.Lazy;

import java.util.Optional;
import java.util.function.IntFunction;

public enum PlayerMovementState {
    VANILLA(null, null, ExitType.OTHER),
    CRAWL(MFKeyMappings.CRAWL, PlayerMovementState::crawlReaction, new ExitType.Builder().setJump(true).setCrouch(true).setKeyMapping(MFKeyMappings.CRAWL).build());

    public static final IntFunction<PlayerMovementState> BY_ID = ByIdMap.continuous(PlayerMovementState::ordinal, values(), ByIdMap.OutOfBoundsStrategy.ZERO);
    public static final StreamCodec<ByteBuf, PlayerMovementState> STREAM_CODEC = ByteBufCodecs.idMapper(BY_ID, PlayerMovementState::ordinal);
    public static final Codec<PlayerMovementState> CODEC = Codec.INT.xmap(BY_ID::apply, PlayerMovementState::ordinal);

    final Lazy<KeyMapping> keyMapping;
    final KeyStateEntranceReaction pressReaction;
    final ExitType exitType;
    final PlayerMovementRestriction movementRestriction;
    final EntityDimensions entityDimensions;

    PlayerMovementState(Lazy<KeyMapping> keyMapping, KeyStateEntranceReaction keyStateEntranceReaction, ExitType exitType) {
        this(keyMapping, keyStateEntranceReaction, exitType, PlayerMovementRestriction.ALL);
    }

    PlayerMovementState(Lazy<KeyMapping> keyMapping, KeyStateEntranceReaction keyStateEntranceReaction, ExitType exitType, PlayerMovementRestriction movementRestriction) {
        this(keyMapping, keyStateEntranceReaction, exitType, movementRestriction, null);
    }

    PlayerMovementState(Lazy<KeyMapping> keyMapping, KeyStateEntranceReaction keyStateEntranceReaction, ExitType exitType, PlayerMovementRestriction movementRestriction, EntityDimensions entityDimensions) {
        this.keyMapping = keyMapping;
        this.pressReaction = keyStateEntranceReaction;
        this.exitType = exitType;
        this.movementRestriction = movementRestriction;
        this.entityDimensions = entityDimensions;
    }

    public EntityDimensions getEntityDimensions() {
        return entityDimensions;
    }

    public Lazy<KeyMapping> getKeyMapping() {
        return keyMapping;
    }

    public KeyStateEntranceReaction getPressReaction() {
        return pressReaction;
    }

    public ExitType getExitType() {
        return exitType;
    }

    public PlayerMovementRestriction getMovementRestriction() {
        return movementRestriction;
    }

    // What should make the player exit to the vanilla state.
    public static class ExitType {
        public static final ExitType OTHER = new ExitType(false, false, false, Optional.empty());

        private final boolean crouch;
        private final boolean jump;
        private final boolean landing;
        private final Optional<Lazy<KeyMapping>> keyMapping;

        private ExitType(boolean crouch, boolean jump, boolean landing, Optional<Lazy<KeyMapping>> keyMapping) {
            this.crouch = crouch;
            this.jump = jump;
            this.landing = landing;
            this.keyMapping = keyMapping;
        }

        public boolean exitFromCrouch() {
            return this.crouch;
        }

        public boolean exitFromJump() {
            return this.jump;
        }

        public boolean exitFromLanding() {
            return this.landing;
        }

        public boolean hasExitKeyMapping() {
            return keyMapping.isPresent();
        }

        public Lazy<KeyMapping> getExitKeyMapping() {
            return keyMapping.get();
        }

        public static class Builder {
            private boolean crouch = true;
            private boolean jump = true;
            private boolean landing = true;
            private Optional<Lazy<KeyMapping>> keyMapping = Optional.empty();

            public Builder() {}

            public ExitType.Builder setCrouch(boolean exitFromCrouch) {
                this.crouch = exitFromCrouch;
                return this;
            }

            public ExitType.Builder setJump(boolean exitFromJump) {
                this.jump = exitFromJump;
                return this;
            }

            public ExitType.Builder setLanding(boolean exitFromLanding) {
                this.landing = exitFromLanding;
                return this;
            }

            public ExitType.Builder setKeyMapping(Lazy<KeyMapping> keyMapping) {
                this.keyMapping = Optional.of(keyMapping);
                return this;
            }

            public ExitType build() {
                return new ExitType(this.crouch, this.jump, this.landing, this.keyMapping);
            }
        }
    }

    public static void crawlReaction(Player player, PlayerMovementState movementState, ClientPacketListener connection) {
        if (player.onGround()) {
            connection.send(new ServerboundUpdateMovementStatePayload(CRAWL));
        }
    }
}
