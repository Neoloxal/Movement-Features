package com.neoloxal.movement_features.world.entity.movement_state.state.client;

import com.neoloxal.movement_features.keymapping.MFKeyMappings;
import com.neoloxal.movement_features.world.entity.movement_state.PlayerMovementStateMachine;
import net.minecraft.client.KeyMapping;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.common.util.Lazy;

import java.util.Optional;

public class CrawlClientMovementState extends AbstractClientPlayerMovementState {
    private static final Optional<Lazy<KeyMapping>> KEY_MAPPING = Optional.of(MFKeyMappings.CRAWL);

    @Override
    public PlayerMovementStateMachine getStateMachineState() {
        return PlayerMovementStateMachine.CRAWL;
    }

    @Override
    public Optional<Lazy<KeyMapping>> getKeyMapping() {
        return KEY_MAPPING;
    }

    @Override
    public boolean exitFromKey() {
        return true;
    }

    @Override
    public void onKeyPressed(Player player, PlayerMovementStateMachine movementState) {
        if (player.onGround()) {
            getStateMachineState().setAsMovementState(player, false);
        }
    }
}
