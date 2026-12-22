package com.neoloxal.movement_features.world.entity.movement_state.state;

import com.neoloxal.movement_features.configuration.MFServerConfig;
import com.neoloxal.movement_features.world.entity.movement_state.PlayerMovementRestriction;
import com.neoloxal.movement_features.world.entity.movement_state.MovementStateExitType;
import com.neoloxal.movement_features.world.entity.movement_state.PlayerMovementStateMachine;
import net.minecraft.world.entity.EntityDimensions;

import java.util.Optional;

public class CrawlMovementState extends AbstractPlayerMovementState {
    private final MovementStateExitType exitType = new MovementStateExitType.Builder()
            .setJump(true)
            .setCrouch(true)
            .build();

    @Override
    public PlayerMovementStateMachine getStateMachineState() {
        return PlayerMovementStateMachine.CRAWL;
    }

    @Override
    public boolean isEnabled() {
        return MFServerConfig.CONFIG.enableCrawl.getAsBoolean();
    }

    @Override
    public MovementStateExitType getExitType() {
        return exitType;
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
        return 0.1f;
    }

    @Override
    public boolean canBonk() {
        return false;
    }
}
