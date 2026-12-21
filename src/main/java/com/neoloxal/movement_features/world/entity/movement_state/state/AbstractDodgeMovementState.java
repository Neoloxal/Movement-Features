package com.neoloxal.movement_features.world.entity.movement_state.state;

import com.neoloxal.movement_features.util.DirectionalVelocityHolder;
import com.neoloxal.movement_features.world.entity.attachment.MFDataAttachments;
import com.neoloxal.movement_features.world.entity.movement_state.MovementStateExitType;
import com.neoloxal.movement_features.world.entity.movement_state.PlayerMovementRestriction;
import com.neoloxal.movement_features.world.entity.movement_state.PlayerMovementStateMachine;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.player.Player;

import java.util.Optional;

public abstract class AbstractDodgeMovementState extends AbstractPlayerMovementState {
    @Override
    public void enterState(Player player) {
        player.setData(MFDataAttachments.INVULNERABILITY_TICKS.get(), 5);
    }

    @Override
    public void clientTick(Player player) {
        if (player.getData(MFDataAttachments.EXTRA_VELOCITY.get()).velocity() < 0.05) {
            PlayerMovementStateMachine.VANILLA.setAsMovementState(player, false);
        }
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
        return Optional.empty();
    }

    @Override
    public float getFoodExhaustion() {
        return 1.6f;
    }

    @Override
    public boolean canBonk() {
        return false;
    }

    protected final void giveVelocity(Player player, float angle) {
        player.setData(MFDataAttachments.EXTRA_VELOCITY.get(), new DirectionalVelocityHolder(0.5, player.getViewYRot(1) + angle, 0, 0.5));
    }
}
