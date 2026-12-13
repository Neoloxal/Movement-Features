package com.neoloxal.movement_features.listener;

import com.mojang.logging.LogUtils;
import com.neoloxal.movement_features.keymapping.MFKeyMappings;
import com.neoloxal.movement_features.network.payload.ServerboundUpdateMovementStatePayload;
import com.neoloxal.movement_features.world.entity.PlayerMovementState;
import com.neoloxal.movement_features.world.entity.attachment.MFDataAttachments;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import org.slf4j.Logger;

import java.util.ArrayList;

public class MFClientGameEvents {
    private static final Logger LOGGER = LogUtils.getLogger();

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft instance = Minecraft.getInstance();
        Player player = instance.player;
        ClientPacketListener connection = instance.getConnection();
        Options options = instance.options;
        if (player == null || connection == null) return;
        if (!player.hasData(MFDataAttachments.MOVEMENT_STATE.get())) return;
        PlayerMovementState currentMovementState = player.getData(MFDataAttachments.MOVEMENT_STATE.get());

        for (PlayerMovementState movementState : PlayerMovementState.values()) {
            // Enter
            if (movementState.getKeyMapping() != null) {
                if (movementState.getKeyMapping().get().consumeClick()) {
                    movementState.getPressReaction().run(player, currentMovementState, connection);
                }
            }

            // Exit
            if (movementState.getExitType() != null) {
                ArrayList<Boolean> exitConditions = new ArrayList<>();
                if (movementState.getExitType().exitFromCrouch()) exitConditions.add(options.keyShift.isDown());
                if (movementState.getExitType().exitFromJump()) exitConditions.add(options.keyJump.isDown());
                if (movementState.getExitType().hasExitKeyMapping()) exitConditions.add(movementState.getExitType().getExitKeyMapping().get().consumeClick());
                for (boolean exit : exitConditions) {
                    if (exit) {
                        connection.send(new ServerboundUpdateMovementStatePayload(PlayerMovementState.VANILLA));
                        break;
                    }
                }
            }
        }
    }
}
