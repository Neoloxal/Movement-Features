package com.neoloxal.movement_features.network.handler;

import com.neoloxal.movement_features.network.payload.ClientboundMovementStateSuccessPayload;
import com.neoloxal.movement_features.network.payload.ServerboundUpdateMovementStatePayload;
import com.neoloxal.movement_features.world.entity.attachment.MFDataAttachments;
import com.neoloxal.movement_features.world.entity.movement_state.PlayerMovementStateMachine;
import com.neoloxal.movement_features.world.entity.movement_state.state.PlayerMovementState;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public class MFServerPayloadHandler {
    public static void updateMovementStateHandler(final ServerboundUpdateMovementStatePayload payload, final IPayloadContext context) {
        context.enqueueWork(() -> {
            Player player = context.player();
            PlayerMovementState oldState = MFDataAttachments.getMovementState(player);
            PlayerMovementStateMachine newState = payload.movementState();

            if (oldState.getStateMachineState() != newState) {
                player.setData(MFDataAttachments.MOVEMENT_STATE.get(), newState);
                player.refreshDimensions();
                context.reply(new ClientboundMovementStateSuccessPayload());

                oldState.exitState(player);
                newState.getMovementState().enterState(player);
            }
        });
    }
}
