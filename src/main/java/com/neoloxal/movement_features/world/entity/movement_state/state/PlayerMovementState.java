package com.neoloxal.movement_features.world.entity.movement_state.state;

import com.neoloxal.movement_features.network.payload.ServerboundUpdateMovementStatePayload;
import com.neoloxal.movement_features.world.entity.movement_state.PlayerMovementRestriction;
import com.neoloxal.movement_features.world.entity.movement_state.PlayerMovementStateExitType;
import com.neoloxal.movement_features.world.entity.movement_state.PlayerMovementStateMachine;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.common.util.Lazy;

import java.util.Optional;

public class PlayerMovementState {
    public PlayerMovementStateMachine getStateMachineState() {
        return PlayerMovementStateMachine.VANILLA;
    }

    public void enterState(Player player) {}

    public void exitState(Player player) {}

    public Optional<Lazy<KeyMapping>> getKeyMapping() {
        return Optional.empty();
    }

    public void onKeyPressed(Player player, PlayerMovementStateMachine movementState, ClientPacketListener connection) {
        sendStatePayload(connection);
    }

    public PlayerMovementStateExitType getExitType() {
        return PlayerMovementStateExitType.OTHER;
    }

    public PlayerMovementRestriction getMovementRestriction() {
        return PlayerMovementRestriction.ALL;
    }

    public Optional<EntityDimensions> getEntityDimensions() {
        return Optional.empty();
    }

    protected void sendStatePayload(ClientPacketListener connection) {
        connection.send(new ServerboundUpdateMovementStatePayload(getStateMachineState()));
    }
}
