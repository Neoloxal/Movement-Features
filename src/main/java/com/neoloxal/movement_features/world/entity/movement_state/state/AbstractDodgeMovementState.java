package com.neoloxal.movement_features.world.entity.movement_state.state;

import com.neoloxal.movement_features.configuration.MFServerConfig;
import com.neoloxal.movement_features.world.entity.attachment.MFDataAttachments;
import com.neoloxal.movement_features.world.entity.movement_state.MovementStateExitType;
import com.neoloxal.movement_features.world.entity.movement_state.PlayerMovementRestriction;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.player.Player;

import java.util.Optional;

public abstract class AbstractDodgeMovementState extends AbstractPlayerMovementState {
    @Override
    public boolean isEnabled() {
        return MFServerConfig.CONFIG.enableDodge.getAsBoolean();
    }

    @Override
    public void enterState(Player player) {
        player.setData(MFDataAttachments.INVULNERABILITY_TICKS.get(), 5);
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
        return 8f;
    }

    @Override
    public boolean canBonk() {
        return false;
    }
}
