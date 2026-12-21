package com.neoloxal.movement_features.world.entity.movement_state.state.client;

import com.neoloxal.movement_features.util.DirectionalVelocityHolder;
import com.neoloxal.movement_features.world.entity.attachment.MFDataAttachments;
import com.neoloxal.movement_features.world.entity.movement_state.PlayerMovementStateMachine;
import net.minecraft.world.entity.player.Player;

public abstract class AbstractDodgeClientMovementState extends AbstractClientPlayerMovementState {
    @Override
    public void clientTick(Player player) {
        if (player.getData(MFDataAttachments.EXTRA_VELOCITY.get()).velocity() < 0.05) {
            PlayerMovementStateMachine.VANILLA.setAsMovementState(player, false);
        }
    }

    protected final void giveVelocity(Player player, float angle) {
        player.setData(MFDataAttachments.EXTRA_VELOCITY.get(), new DirectionalVelocityHolder(0.5, player.getViewYRot(1) + angle, 0, 0.5));
    }
}
