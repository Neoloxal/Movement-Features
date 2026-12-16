package com.neoloxal.movement_features.listener;

import com.mojang.logging.LogUtils;
import com.neoloxal.movement_features.network.payload.ServerboundUpdateMovementStatePacket;
import com.neoloxal.movement_features.world.entity.movement_state.PlayerMovementStateMachine;
import com.neoloxal.movement_features.world.entity.attachment.MFDataAttachments;
import com.neoloxal.movement_features.world.entity.movement_state.state.AbstractPlayerMovementState;
import com.neoloxal.movement_features.world.entity.movement_state.state.VanillaMovementState;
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
    public static void onClientTick(ClientTickEvent.Pre event) {
        Minecraft instance = Minecraft.getInstance();
        Player player = instance.player;
        ClientPacketListener connection = instance.getConnection();
        Options options = instance.options;
        if (player == null || connection == null) return;
        AbstractPlayerMovementState currentMovementState = MFDataAttachments.getMovementState(player);

        for (PlayerMovementStateMachine movementState : PlayerMovementStateMachine.values()) {
            AbstractPlayerMovementState movementState1 = movementState.getMovementState();
            // Enter
            if (currentMovementState.getStateMachineState() != movementState) {
                if (movementState1.getKeyMapping().isPresent()) {
                    if (movementState1.getKeyMapping().get().get().consumeClick()) {
                        movementState1.onKeyPressed(player, currentMovementState.getStateMachineState());
                    }
                }
            }

            // Exit
            if (movementState1.getExitType() != null) {
                ArrayList<Boolean> exitConditions = new ArrayList<>();
                if (movementState1.getExitType().exitFromCrouch()) exitConditions.add(options.keyShift.isDown());
                if (movementState1.getExitType().exitFromJump()) exitConditions.add(options.keyJump.isDown() && player.getData(MFDataAttachments.JUMPS_LEFT.get()) > 0);
                if (movementState1.getExitType().hasExitKeyMapping()) exitConditions.add(movementState1.getExitType().getExitKeyMapping().get().consumeClick());
                for (boolean exit : exitConditions) {
                    if (exit) {
                        connection.send(new ServerboundUpdateMovementStatePacket(PlayerMovementStateMachine.VANILLA));
                        break;
                    }
                }
            }
        }
    }
}
