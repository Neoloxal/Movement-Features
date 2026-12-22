package com.neoloxal.movement_features.world.entity.movement_state.state;

import com.neoloxal.movement_features.configuration.MFServerConfig;
import com.neoloxal.movement_features.world.entity.movement_state.MovementStateExitType;
import com.neoloxal.movement_features.world.entity.movement_state.PlayerMovementRestriction;
import com.neoloxal.movement_features.world.entity.movement_state.PlayerMovementStateMachine;
import net.minecraft.world.entity.EntityDimensions;

import java.util.Optional;

public class RollMovementState extends AbstractPlayerMovementState {
    private static final Optional<EntityDimensions> ENTITY_DIMENSIONS = Optional.of(EntityDimensions.scalable(0.6F, 0.6F).withEyeHeight(0.4F));

    @Override
    public PlayerMovementStateMachine getStateMachineState() {
        return PlayerMovementStateMachine.ROLL;
    }

    @Override
    public boolean isEnabled() {
        return MFServerConfig.CONFIG.enableRoll.getAsBoolean();
    }

    @Override
    public MovementStateExitType getExitType() {
        return MovementStateExitType.OTHER;
    }

    @Override
    public PlayerMovementRestriction getMovementRestriction() {
        return PlayerMovementRestriction.NONE;
    }

    @Override
    public Optional<EntityDimensions> getEntityDimensions() {
        return ENTITY_DIMENSIONS;
    }

    @Override
    public float getFoodExhaustion() {
        return 0.4f;
    }

    @Override
    public boolean canBonk() {
        return true;
    }
}
