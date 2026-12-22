package com.neoloxal.movement_features.util;

import com.neoloxal.movement_features.network.payload.ClientboundMovementStateSuccessPacket;
import com.neoloxal.movement_features.network.payload.ServerboundUpdateMovementStatePacket;
import com.neoloxal.movement_features.world.entity.attachment.MFDataAttachments;
import com.neoloxal.movement_features.world.entity.movement_state.PlayerMovementStateMachine;
import com.neoloxal.movement_features.world.entity.movement_state.state.AbstractPlayerMovementState;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.PacketDistributor;

public class PlayerMovementStateUtil {
    public static void sendStatePayload(Player player, AbstractPlayerMovementState movementState, boolean serverSide) {
        if (!serverSide) {
            PacketDistributor.sendToServer(new ServerboundUpdateMovementStatePacket(player.getUUID(), movementState.getStateMachineState()));
        } else {
            handleStatePayload(player, MFDataAttachments.getMovementStateMachine(player), movementState.getStateMachineState());
        }
    }

    public static void handleStatePayload(Player player, PlayerMovementStateMachine oldState, PlayerMovementStateMachine newState) {
        if (oldState != newState) {
            boolean flag  = newState == PlayerMovementStateMachine.VANILLA;
            boolean flag1 = player.getFoodData().getFoodLevel() > 6 || ((ServerPlayer) player).gameMode.isCreative();
            boolean flag2 = newState.getMovementState().isEnabled();
            if ((flag1 || flag) && flag2) {
                player.setData(MFDataAttachments.MOVEMENT_STATE.get(), newState);
                player.setData(MFDataAttachments.STATE_TICKS.get(), 0);
                if (((ServerPlayer) player).gameMode.isSurvival()) {
                    player.getFoodData().addExhaustion(newState.getMovementState().getFoodExhaustion());
                }
                player.refreshDimensions();
                PacketDistributor.sendToAllPlayers(new ClientboundMovementStateSuccessPacket(player.getUUID(), oldState, newState));

                oldState.getMovementState().exitState(player);
                newState.getMovementState().enterState(player);
            }
        }
    }
}
