package com.neoloxal.movement_features.network.handler;

import com.neoloxal.movement_features.network.payload.ServerboundBonkPacket;
import com.neoloxal.movement_features.network.payload.ServerboundUpdateMovementStatePacket;
import com.neoloxal.movement_features.compat.RagdollUtil;
import com.neoloxal.movement_features.world.entity.attachment.MFDataAttachments;
import com.neoloxal.movement_features.world.entity.movement_state.PlayerMovementStateMachine;
import com.neoloxal.movement_features.util.PlayerMovementStateUtil;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public class MFServerPayloadHandler {
    public static void updateMovementStateHandler(final ServerboundUpdateMovementStatePacket payload, final IPayloadContext context) {
        context.enqueueWork(() -> {
            Player player = context.player().level().getPlayerByUUID(payload.player());
            PlayerMovementStateMachine oldState = MFDataAttachments.getMovementStateMachine(player);
            PlayerMovementStateMachine newState = payload.movementState();

            PlayerMovementStateUtil.handleStatePayload(player, oldState, newState);
        });
    }

    public static void bonkHandler(final ServerboundBonkPacket payload, final IPayloadContext context) {
        context.enqueueWork(() -> {
            Player player = context.player().level().getPlayerByUUID(payload.player());
            assert player != null;
            RagdollUtil.bonkPlayerHandler(player, payload.inVec());
        });
    }
}
