package com.neoloxal.movement_features.world.entity.movement_state;

import net.minecraft.client.KeyMapping;
import net.neoforged.neoforge.common.util.Lazy;

import java.util.Optional;

public class PlayerMovementStateExitType {
    public static final PlayerMovementStateExitType OTHER = new PlayerMovementStateExitType(false, false, false, Optional.empty());

    private final boolean crouch;
    private final boolean jump;
    private final boolean landing;
    private final Optional<Lazy<KeyMapping>> keyMapping;

    private PlayerMovementStateExitType(boolean crouch, boolean jump, boolean landing, Optional<Lazy<KeyMapping>> keyMapping) {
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
        private boolean crouch = false;
        private boolean jump = false;
        private boolean landing = false;
        private Optional<Lazy<KeyMapping>> keyMapping = Optional.empty();

        public Builder() {}

        public PlayerMovementStateExitType.Builder setCrouch(boolean exitFromCrouch) {
            this.crouch = exitFromCrouch;
            return this;
        }

        public PlayerMovementStateExitType.Builder setJump(boolean exitFromJump) {
            this.jump = exitFromJump;
            return this;
        }

        public PlayerMovementStateExitType.Builder setLanding(boolean exitFromLanding) {
            this.landing = exitFromLanding;
            return this;
        }

        public PlayerMovementStateExitType.Builder setKeyMapping(Lazy<KeyMapping> keyMapping) {
            this.keyMapping = Optional.of(keyMapping);
            return this;
        }

        public PlayerMovementStateExitType build() {
            return new PlayerMovementStateExitType(this.crouch, this.jump, this.landing, this.keyMapping);
        }
    }
}
