package com.neoloxal.movement_features.world.entity.movement_state.state;

import com.neoloxal.movement_features.world.entity.movement_state.PlayerMovementRestriction;
import com.neoloxal.movement_features.world.entity.movement_state.MovementStateExitType;
import com.neoloxal.movement_features.world.entity.movement_state.PlayerMovementStateMachine;
import net.minecraft.world.entity.EntityDimensions;

import java.util.Optional;

public class VanillaMovementState extends AbstractPlayerMovementState {
    @Override
    public PlayerMovementStateMachine getStateMachineState() {
        return PlayerMovementStateMachine.VANILLA;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }

    @Override
    public MovementStateExitType getExitType() {
        return MovementStateExitType.OTHER;
    }

    @Override
    public PlayerMovementRestriction getMovementRestriction() {
        return PlayerMovementRestriction.ALL;
    }

    @Override
    public Optional<EntityDimensions> getEntityDimensions() {
        return Optional.empty();
    }

    @Override
    public float getFoodExhaustion() {
        return 0;
    }

    @Override
    public boolean canBonk() {
        return false;
    }
}
