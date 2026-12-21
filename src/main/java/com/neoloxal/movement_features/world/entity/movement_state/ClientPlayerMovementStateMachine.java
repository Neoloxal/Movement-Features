package com.neoloxal.movement_features.world.entity.movement_state;

import com.neoloxal.movement_features.world.entity.movement_state.state.client.*;

public enum ClientPlayerMovementStateMachine {
    VANILLA(new VanillaClientMovementState()),
    CRAWL(new CrawlClientMovementState()),
    DIVE(new DiveClientMovementState()),
    SLIDE(new SlideClientMovementState()),
    ROLL(new RollClientMovementState()),
    DODGE_LEFT(new DodgeLeftClientMovementState()),
    DODGE_RIGHT(new DodgeRightClientMovementState()),
    BULLET_TIME(new BulletTimeClientMovementState());

    final AbstractClientPlayerMovementState movementState;

    ClientPlayerMovementStateMachine(AbstractClientPlayerMovementState movementState) {
        this.movementState = movementState;
    }

    public AbstractClientPlayerMovementState getMovementState() {
        return movementState;
    }
}
