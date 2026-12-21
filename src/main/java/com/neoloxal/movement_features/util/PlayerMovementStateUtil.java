package com.neoloxal.movement_features.util;

import com.neoloxal.movement_features.MovementFeatures;
import com.neoloxal.movement_features.network.payload.ClientboundMovementStateSuccessPacket;
import com.neoloxal.movement_features.network.payload.ServerboundUpdateMovementStatePacket;
import com.neoloxal.movement_features.world.entity.attachment.MFDataAttachments;
import com.neoloxal.movement_features.world.entity.movement_state.PlayerMovementStateMachine;
import com.neoloxal.movement_features.world.entity.movement_state.state.AbstractPlayerMovementState;
import com.zigythebird.playeranim.animation.PlayerAnimationController;
import com.zigythebird.playeranim.api.PlayerAnimationAccess;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.PacketDistributor;

public class PlayerMovementStateUtil {
    public static void sendStatePayload(Player player, AbstractPlayerMovementState movementState) {
        sendStatePayload(player, movementState, false);
    }

    public static void sendStatePayload(Player player, AbstractPlayerMovementState movementState, boolean serverSide) {
        if (!serverSide) {
            Minecraft.getInstance().getConnection().send(new ServerboundUpdateMovementStatePacket(player.getUUID(), movementState.getStateMachineState()));
        } else {
            handleStatePayload(player, MFDataAttachments.getMovementStateMachine(player), movementState.getStateMachineState());
        }
    }

    public static void handleStatePayload(Player player, PlayerMovementStateMachine oldState, PlayerMovementStateMachine newState) {
        if (oldState != newState) {
            boolean flag  = newState == PlayerMovementStateMachine.VANILLA;
            boolean flag1 = player.getFoodData().getFoodLevel() > 6;
            if (flag1 || flag) {
                player.setData(MFDataAttachments.MOVEMENT_STATE.get(), newState);
                player.setData(MFDataAttachments.STATE_TICKS.get(), 0);
                player.getFoodData().addExhaustion(newState.getMovementState().getFoodExhaustion());
                player.refreshDimensions();
                PacketDistributor.sendToAllPlayers(new ClientboundMovementStateSuccessPacket(player.getUUID(), oldState, newState));

                oldState.getMovementState().exitState(player);
                newState.getMovementState().enterState(player);
            }
        }
    }

    public static PlayerAnimationController getAnimationController(Player player) {
        return (PlayerAnimationController) PlayerAnimationAccess.getPlayerAnimationLayer(
                (AbstractClientPlayer) player, MovementFeatures.ANIMATION_LAYER_ID
        );
    }
}
