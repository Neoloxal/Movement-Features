package com.neoloxal.movement_features.network.handler;

import com.neoloxal.movement_features.network.payload.ClientboundMovementStateSuccessPacket;
import com.neoloxal.movement_features.world.entity.attachment.MFDataAttachments;
import com.neoloxal.movement_features.world.entity.movement_state.state.PlayerMovementStateUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public class MFClientPayloadHandler {
    public static void movementStateSuccessHandler(ClientboundMovementStateSuccessPacket payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            Player player = Minecraft.getInstance().level.getPlayerByUUID(payload.player());
            if (player != null && MFDataAttachments.getMovementStateMachine(player) == payload.newState()) {
                PlayerMovementStateUtil.getAnimationController(player).stop();
                payload.oldState().getMovementState().clientExitState(player);
                payload.newState().getMovementState().clientEnterState(player);
                player.refreshDimensions();
            }
        });
    }
}
