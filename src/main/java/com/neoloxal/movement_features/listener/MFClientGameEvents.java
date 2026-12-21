package com.neoloxal.movement_features.listener;

import com.mojang.logging.LogUtils;
import com.neoloxal.movement_features.keymapping.MFKeyMappings;
import com.neoloxal.movement_features.world.entity.movement_state.PlayerMovementStateMachine;
import com.neoloxal.movement_features.world.entity.attachment.MFDataAttachments;
import com.neoloxal.movement_features.world.entity.movement_state.state.AbstractPlayerMovementState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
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
        }

        // Exit
        if (currentMovementState.getExitType() != null) {
            ArrayList<Boolean> exitConditions = new ArrayList<>();
            if (currentMovementState.getExitType().exitFromCrouch()) exitConditions.add(options.keyShift.isDown());
            if (currentMovementState.getExitType().exitFromJump()) exitConditions.add(options.keyJump.isDown() && player.getData(MFDataAttachments.JUMPS_LEFT.get()) > 0);
            if (currentMovementState.getExitType().hasExitKeyMapping()) exitConditions.add(currentMovementState.getExitType().getExitKeyMapping().get().consumeClick());
            for (boolean exit : exitConditions) {
                if (exit) {
                    PlayerMovementStateMachine.VANILLA.setAsMovementState(player, false);
                    break;
                }
            }
        }

        boolean mantleFlag = !player.onGround() && (options.keyJump.isDown() && currentMovementState.getMovementRestriction().canJump());
        if (player.getData(MFDataAttachments.MANTLING.get()) != mantleFlag) {
            player.setData(MFDataAttachments.MANTLING.get(), mantleFlag);
        }
    }

    @SubscribeEvent
    public static void onPlayerInput(InputEvent.Key event) {
        Minecraft instance = Minecraft.getInstance();
        Options options = instance.options;
        Player player = instance.player;
        if (player == null) return;
        if (player.onGround() && MFDataAttachments.getMovementStateMachine(player) == PlayerMovementStateMachine.VANILLA
                && options.keyShift.isDown() && options.keySprint.isDown()) {
            PlayerMovementStateMachine.ROLL.setAsMovementState(player, false);
        }

        PlayerMovementStateMachine movementState = MFDataAttachments.getMovementStateMachine(player);
        if (movementState == PlayerMovementStateMachine.VANILLA) {
            if (MFKeyMappings.DODGE.get().consumeClick()) {
                if (options.keyLeft.isDown() ^ options.keyRight.isDown()) {
                    if (options.keyLeft.isDown()) {
                        PlayerMovementStateMachine.DODGE_LEFT.setAsMovementState(player, false);
                    } else {
                        PlayerMovementStateMachine.DODGE_RIGHT.setAsMovementState(player, false);
                    }
                }
            }
        }
    }
}
