package com.neoloxal.movement_features.network.handler;

import com.neoloxal.movement_features.network.payload.ClientboundMovementStateSuccessPayload;
import com.neoloxal.movement_features.network.payload.ServerboundUpdateMovementStatePayload;
import com.neoloxal.movement_features.world.entity.attachment.MFDataAttachments;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public class MFServerPayloadHandler {
    public static void updateMovementStateHandler(final ServerboundUpdateMovementStatePayload payload, final IPayloadContext context) {
        context.enqueueWork(() -> {
            context.player().setData(MFDataAttachments.MOVEMENT_STATE.get(), payload.movementState());
            context.player().refreshDimensions();
            context.reply(new ClientboundMovementStateSuccessPayload());
        });
    }
}
