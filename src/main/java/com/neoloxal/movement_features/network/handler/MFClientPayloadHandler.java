package com.neoloxal.movement_features.network.handler;

import com.neoloxal.movement_features.network.payload.ClientboundMovementStateSuccessPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public class MFClientPayloadHandler {
    public static void movementStateSuccessHandler(ClientboundMovementStateSuccessPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> context.player().refreshDimensions());
    }
}
