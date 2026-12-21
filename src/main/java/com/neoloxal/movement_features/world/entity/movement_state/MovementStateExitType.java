package com.neoloxal.movement_features.world.entity.movement_state;

import net.minecraft.client.KeyMapping;
import net.neoforged.neoforge.common.util.Lazy;

import java.util.Optional;

public class MovementStateExitType {
    public static final MovementStateExitType OTHER = new MovementStateExitType(false, false, false);

    private final boolean crouch;
    private final boolean jump;
    private final boolean landing;

    private MovementStateExitType(boolean crouch, boolean jump, boolean landing) {
        this.crouch = crouch;
        this.jump = jump;
        this.landing = landing;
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

    public static class Builder {
        private boolean crouch = false;
        private boolean jump = false;
        private boolean landing = false;

        public Builder() {}

        public MovementStateExitType.Builder setCrouch(boolean exitFromCrouch) {
            this.crouch = exitFromCrouch;
            return this;
        }

        public MovementStateExitType.Builder setJump(boolean exitFromJump) {
            this.jump = exitFromJump;
            return this;
        }

        public MovementStateExitType.Builder setLanding(boolean exitFromLanding) {
            this.landing = exitFromLanding;
            return this;
        }

        public MovementStateExitType build() {
            return new MovementStateExitType(this.crouch, this.jump, this.landing);
        }
    }
}
