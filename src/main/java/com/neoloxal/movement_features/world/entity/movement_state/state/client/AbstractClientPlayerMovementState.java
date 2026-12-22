package com.neoloxal.movement_features.world.entity.movement_state.state.client;

import com.neoloxal.movement_features.world.entity.movement_state.PlayerMovementStateMachine;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.common.util.Lazy;

import java.util.Optional;

public abstract class AbstractClientPlayerMovementState {
    public abstract PlayerMovementStateMachine getStateMachineState();

    public void enterState(Player player) {}

    public void tick(Player player) {}

    public void exitState(Player player) {}

    public Optional<Lazy<KeyMapping>> getKeyMapping() {
        return Optional.empty();
    }

    public boolean exitFromKey() {
        return false;
    }

    public void onKeyPressed(Player player, PlayerMovementStateMachine playerMovementStateMachine) {
        this.getStateMachineState().setAsMovementState(player, false);
    }
}
