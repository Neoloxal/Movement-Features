package com.neoloxal.movement_features.world.entity.movement_state.state.client;

import com.neoloxal.movement_features.world.entity.movement_state.PlayerMovementStateMachine;

public class VanillaClientMovementState extends AbstractClientPlayerMovementState {
    @Override
    public PlayerMovementStateMachine getStateMachineState() {
        return PlayerMovementStateMachine.VANILLA;
    }
}
