package com.neoloxal.movement_features.world.entity.movement_state.state;

import com.neoloxal.movement_features.util.PlayerMovementStateUtil;
import com.neoloxal.movement_features.world.entity.movement_state.PlayerMovementRestriction;
import com.neoloxal.movement_features.world.entity.movement_state.MovementStateExitType;
import com.neoloxal.movement_features.world.entity.movement_state.PlayerMovementStateMachine;
import net.minecraft.client.KeyMapping;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.common.util.Lazy;

import java.util.Optional;

public abstract class AbstractPlayerMovementState {
    public abstract PlayerMovementStateMachine getStateMachineState();

    public void enterState(Player player) {}

    public void clientEnterState(Player player) {}

    public void tick(Player player) {}

    public void clientTick(Player player) {}

    public void exitState(Player player) {}

    public void clientExitState(Player player) {}

    // Move key mapping stuff to client movement states.
    public Optional<Lazy<KeyMapping>> getKeyMapping() {
        return Optional.empty();
    }

    public void onKeyPressed(Player player, PlayerMovementStateMachine playerMovementStateMachine) {this.sendStatePayload(player);}

    public abstract MovementStateExitType getExitType();

    public abstract PlayerMovementRestriction getMovementRestriction();

    public abstract Optional<EntityDimensions> getEntityDimensions();

    public abstract float getFoodExhaustion();

    public abstract boolean canBonk();

    protected final void sendStatePayload(Player player) {
        PlayerMovementStateUtil.sendStatePayload(player, this);
    }
}
