package com.neoloxal.movement_features.network.handler;

import com.neoloxal.movement_features.network.payload.ClientboundMovementStateSuccessPacket;
import com.neoloxal.movement_features.util.ClientHelper;
import com.neoloxal.movement_features.world.entity.attachment.MFDataAttachments;
import com.zigythebird.playeranim.animation.PlayerAnimationController;
import com.zigythebird.playeranimcore.api.firstPerson.FirstPersonMode;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public class MFClientPayloadHandler {
    public static void movementStateSuccessHandler(ClientboundMovementStateSuccessPacket payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            Player player = Minecraft.getInstance().level.getPlayerByUUID(payload.player());
            if (player != null && MFDataAttachments.getMovementStateMachine(player) == payload.newState()) {
                PlayerAnimationController controller = ClientHelper.getAnimationController(player);
                controller.stop();
                controller.setFirstPersonMode(FirstPersonMode.NONE);
                ClientHelper.getClientStateMachine(payload.newState()).getMovementState().clientEnterState(player);
                ClientHelper.getClientStateMachine(payload.oldState()).getMovementState().clientExitState(player);
                player.refreshDimensions();

                player.setData(MFDataAttachments.STATE_TICKS.get(), 0);
            }
        });
    }
}
