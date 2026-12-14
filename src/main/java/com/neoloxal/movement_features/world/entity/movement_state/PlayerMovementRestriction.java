package com.neoloxal.movement_features.world.entity.movement_state;

public class PlayerMovementRestriction {
    public static final PlayerMovementRestriction ALL = new PlayerMovementRestriction.Builder().build();
    public static final PlayerMovementRestriction WALK = new PlayerMovementRestriction.Builder().setSprint(false).setCrouch(false).setJump(false).build();
    public static final PlayerMovementRestriction NONE = new PlayerMovementRestriction(false, false, false, false, false, false);

    private final boolean forward;
    private final boolean backwards;
    private final boolean strafe;
    private final boolean sprint;
    private final boolean crouch;
    private final boolean jump;

    private PlayerMovementRestriction(boolean forward, boolean backwards, boolean strafe, boolean sprint, boolean crouch, boolean jump) {
        this.forward = forward;
        this.backwards = backwards;
        this.strafe = strafe;
        this.sprint = sprint;
        this.crouch = crouch;
        this.jump = jump;
    }

    public boolean canMoveForwards() {
        return this.forward;
    }

    public boolean canMoveBackwards() {
        return this.backwards;
    }

    public boolean canStrafe() {
        return this.strafe;
    }

    public boolean canSprint() {
        return this.sprint;
    }

    public boolean canCrouch() {
        return this.crouch;
    }

    public boolean canJump() {
        return this.jump;
    }

    public static class Builder {
        private boolean forward = true;
        private boolean backwards = true;
        private boolean strafe = true;
        private boolean sprint = true;
        private boolean crouch = true;
        private boolean jump = true;

        public Builder() {}

        public Builder(PlayerMovementRestriction playerMovementRestriction) {
            this.forward = playerMovementRestriction.forward;
            this.backwards = playerMovementRestriction.backwards;
            this.strafe = playerMovementRestriction.strafe;
            this.sprint = playerMovementRestriction.sprint;
            this.crouch = playerMovementRestriction.crouch;
            this.jump = playerMovementRestriction.jump;
        }

        public Builder setBackwards(boolean backwards) {
            this.backwards = backwards;
            return this;
        }

        public Builder setForwardAndBackwards(boolean forwardAndBackwards) {
            this.forward = forwardAndBackwards;
            this.backwards = forwardAndBackwards;
            return this;
        }

        public Builder setStrafe(boolean canStrafe) {
            this.strafe = canStrafe;
            return this;
        }

        public Builder setCrouch(boolean canCrouch) {
            this.crouch = canCrouch;
            return this;
        }

        public Builder setSprint(boolean canSprint) {
            this.sprint = canSprint;
            return this;
        }

        public Builder setJump(boolean canJump) {
            this.jump = canJump;
            return this;
        }

        public PlayerMovementRestriction build() {
            return new PlayerMovementRestriction(this.forward, this.backwards, this.strafe, this.sprint, this.crouch, this.jump);
        }
    }
}
