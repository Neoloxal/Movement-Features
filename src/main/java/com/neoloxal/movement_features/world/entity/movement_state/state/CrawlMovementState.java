package com.neoloxal.movement_features.world.entity.movement_state.state;

import com.neoloxal.movement_features.keymapping.MFKeyMappings;
import com.neoloxal.movement_features.world.entity.movement_state.PlayerMovementRestriction;
import com.neoloxal.movement_features.world.entity.movement_state.MovementStateExitType;
import com.neoloxal.movement_features.world.entity.movement_state.PlayerMovementStateMachine;
import net.minecraft.client.KeyMapping;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.common.util.Lazy;

import java.util.Optional;

public class CrawlMovementState extends AbstractPlayerMovementState {
    private final MovementStateExitType exitType = new MovementStateExitType.Builder()
            .setJump(true)
            .setCrouch(true)
            .setKeyMapping(MFKeyMappings.CRAWL)
            .build();
    private final Optional<Lazy<KeyMapping>> keyMapping = Optional.of(MFKeyMappings.CRAWL);

    @Override
    public PlayerMovementStateMachine getStateMachineState() {
        return PlayerMovementStateMachine.CRAWL;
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

    @Override
    public Optional<Lazy<KeyMapping>> getKeyMapping() {
        return keyMapping;
    }

    @Override
    public void onKeyPressed(Player player, PlayerMovementStateMachine movementState) {
        if (player.onGround()) {
            sendStatePayload(player);
        }
    }
}
