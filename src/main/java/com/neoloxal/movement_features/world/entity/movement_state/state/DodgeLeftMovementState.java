package com.neoloxal.movement_features.world.entity.movement_state.state;

import com.neoloxal.movement_features.world.entity.movement_state.PlayerMovementStateMachine;
import net.minecraft.world.entity.player.Player;

public class DodgeLeftMovementState extends AbstractDodgeMovementState {
    @Override
    public PlayerMovementStateMachine getStateMachineState() {
        return PlayerMovementStateMachine.DODGE_LEFT;
    }

    @Override
    public void clientEnterState(Player player) {
        giveVelocity(player, -90);
    }
}
