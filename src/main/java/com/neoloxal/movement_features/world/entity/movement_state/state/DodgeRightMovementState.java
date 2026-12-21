package com.neoloxal.movement_features.world.entity.movement_state.state;

import com.neoloxal.movement_features.world.entity.movement_state.PlayerMovementStateMachine;

public class DodgeRightMovementState extends AbstractDodgeMovementState {
    @Override
    public PlayerMovementStateMachine getStateMachineState() {
        return PlayerMovementStateMachine.DODGE_RIGHT;
    }
}
