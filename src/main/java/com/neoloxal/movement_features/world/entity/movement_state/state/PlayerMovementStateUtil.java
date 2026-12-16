package com.neoloxal.movement_features.world.entity.movement_state.state;

import com.neoloxal.movement_features.MovementFeatures;
import com.neoloxal.movement_features.network.payload.ServerboundUpdateMovementStatePacket;
import com.zigythebird.playeranim.animation.PlayerAnimationController;
import com.zigythebird.playeranim.api.PlayerAnimationAccess;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.player.Player;

public class PlayerMovementStateUtil {
    public static void sendStatePayload(AbstractPlayerMovementState movementState) {
        Minecraft.getInstance().getConnection().send(new ServerboundUpdateMovementStatePacket(movementState.getStateMachineState()));
    }

    public static PlayerAnimationController getAnimationController(Player player) {
        return (PlayerAnimationController) PlayerAnimationAccess.getPlayerAnimationLayer(
                (AbstractClientPlayer) player, MovementFeatures.ANIMATION_LAYER_ID
        );
    }
}
