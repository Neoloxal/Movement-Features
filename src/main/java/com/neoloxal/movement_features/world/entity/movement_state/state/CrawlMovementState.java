package com.neoloxal.movement_features.world.entity.movement_state.state;

import com.neoloxal.movement_features.keymapping.MFKeyMappings;
import com.neoloxal.movement_features.world.entity.movement_state.PlayerMovementStateExitType;
import com.neoloxal.movement_features.world.entity.movement_state.PlayerMovementStateMachine;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.common.util.Lazy;

import java.util.Optional;

public class CrawlMovementState extends PlayerMovementState {
    private final PlayerMovementStateExitType exitType = new PlayerMovementStateExitType.Builder()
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
    public PlayerMovementStateExitType getExitType() {
        return exitType;
    }

    @Override
    public Optional<Lazy<KeyMapping>> getKeyMapping() {
        return keyMapping;
    }

    @Override
    public void onKeyPressed(Player player, PlayerMovementStateMachine movementState, ClientPacketListener connection) {
        if (player.onGround()) {
            sendStatePayload(connection);
        }
    }
}
