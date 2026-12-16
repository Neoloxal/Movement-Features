package com.neoloxal.movement_features.network.handler;

import com.neoloxal.movement_features.network.payload.ClientboundMovementStateSuccessPacket;
import com.neoloxal.movement_features.network.payload.ServerboundUpdateMovementStatePacket;
import com.neoloxal.movement_features.world.entity.attachment.MFDataAttachments;
import com.neoloxal.movement_features.world.entity.movement_state.PlayerMovementStateMachine;
import com.neoloxal.movement_features.world.entity.movement_state.state.AbstractPlayerMovementState;
import com.neoloxal.movement_features.world.entity.movement_state.state.VanillaMovementState;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public class MFServerPayloadHandler {
    public static void updateMovementStateHandler(final ServerboundUpdateMovementStatePacket payload, final IPayloadContext context) {
        context.enqueueWork(() -> {
            Player player = context.player();
            AbstractPlayerMovementState oldState = MFDataAttachments.getMovementState(player);
            PlayerMovementStateMachine newState = payload.movementState();

            if (oldState.getStateMachineState() != newState) {
                player.setData(MFDataAttachments.MOVEMENT_STATE.get(), newState);
                player.refreshDimensions();
                PacketDistributor.sendToAllPlayers(new ClientboundMovementStateSuccessPacket(context.player().getUUID(), oldState.getStateMachineState(), newState));

                oldState.exitState(player);
                newState.getMovementState().enterState(player);
            }
        });
    }
}
