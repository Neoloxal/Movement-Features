package com.neoloxal.movement_features.world.entity.movement_state.state.client;

import com.neoloxal.movement_features.world.entity.movement_state.PlayerMovementStateMachine;
import net.minecraft.world.entity.player.Player;

public class DodgeRightClientMovementState extends AbstractDodgeClientMovementState {
    @Override
    public PlayerMovementStateMachine getStateMachineState() {
        return PlayerMovementStateMachine.DODGE_RIGHT;
    }

    @Override
    public void clientEnterState(Player player) {
        giveVelocity(player, 90);
    }
}
