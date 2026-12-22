package com.neoloxal.movement_features.world.entity.movement_state.state;

import com.neoloxal.movement_features.world.entity.movement_state.PlayerMovementRestriction;
import com.neoloxal.movement_features.world.entity.movement_state.MovementStateExitType;
import com.neoloxal.movement_features.world.entity.movement_state.PlayerMovementStateMachine;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.player.Player;

import java.util.Optional;

public abstract class AbstractPlayerMovementState {
    public abstract PlayerMovementStateMachine getStateMachineState();

    public abstract boolean isEnabled();

    public void enterState(Player player) {}

    public void tick(Player player) {}

    public void exitState(Player player) {}

    public abstract MovementStateExitType getExitType();

    public abstract PlayerMovementRestriction getMovementRestriction();

    public abstract Optional<EntityDimensions> getEntityDimensions();

    public abstract float getFoodExhaustion();

    public abstract boolean canBonk();
}
