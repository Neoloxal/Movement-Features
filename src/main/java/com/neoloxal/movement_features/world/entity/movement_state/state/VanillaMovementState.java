package com.neoloxal.movement_features.world.entity.movement_state.state;

import com.neoloxal.movement_features.world.entity.movement_state.PlayerMovementRestriction;
import com.neoloxal.movement_features.world.entity.movement_state.PlayerMovementStateExitType;
import com.neoloxal.movement_features.world.entity.movement_state.PlayerMovementStateMachine;
import net.minecraft.client.KeyMapping;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.common.util.Lazy;

import java.util.Optional;

public class VanillaMovementState extends AbstractPlayerMovementState {
    @Override
    public PlayerMovementStateMachine getStateMachineState() {
        return PlayerMovementStateMachine.VANILLA;
    }

    @Override
    public PlayerMovementStateExitType getExitType() {
        return PlayerMovementStateExitType.OTHER;
    }

    @Override
    public PlayerMovementRestriction getMovementRestriction() {
        return PlayerMovementRestriction.ALL;
    }

    @Override
    public Optional<EntityDimensions> getEntityDimensions() {
        return Optional.empty();
    }
}
