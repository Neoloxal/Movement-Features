package com.neoloxal.movement_features.listener;

import com.mojang.brigadier.Command;
import com.mojang.logging.LogUtils;
import com.neoloxal.movement_features.compat.VeilSafeUtil;
import com.neoloxal.movement_features.compat.VeilUtil;
import com.neoloxal.movement_features.configuration.MFClientConfig;
import com.neoloxal.movement_features.configuration.MFServerConfig;
import com.neoloxal.movement_features.keymapping.MFKeyMappings;
import com.neoloxal.movement_features.util.ClientHelper;
import com.neoloxal.movement_features.world.entity.movement_state.PlayerMovementStateMachine;
import com.neoloxal.movement_features.world.entity.attachment.MFDataAttachments;
import com.neoloxal.movement_features.world.entity.movement_state.state.AbstractPlayerMovementState;
import com.neoloxal.movement_features.world.entity.movement_state.state.BulletTimeMovementState;
import com.neoloxal.movement_features.world.entity.movement_state.state.client.AbstractClientPlayerMovementState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.commands.Commands;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.*;
import org.slf4j.Logger;

import java.util.ArrayList;

public class MFClientGameEvents {
    private static final Logger LOGGER = LogUtils.getLogger();

    @SubscribeEvent
    public static void onJoin(ClientPlayerNetworkEvent.LoggingIn event) {
        if (MFClientConfig.CONFIG.enableSpeedShader.get()) {
            VeilSafeUtil.addPostProcess(VeilSafeUtil.ShaderLocations.SPEED_SHADER);
        }
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Pre event) {
        Minecraft instance = Minecraft.getInstance();
        Player player = instance.player;
        ClientPacketListener connection = instance.getConnection();
        Options options = instance.options;
        if (player == null || connection == null) return;
        AbstractPlayerMovementState currentMovementState = MFDataAttachments.getMovementState(player);

        for (PlayerMovementStateMachine movementState : PlayerMovementStateMachine.values()) {
            AbstractClientPlayerMovementState movementState1 = ClientHelper.getClientStateMachine(movementState).getMovementState();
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
            AbstractClientPlayerMovementState clientMovementState = ClientHelper.getClientStateMachine(currentMovementState.getStateMachineState()).getMovementState();
            if (clientMovementState.exitFromKey() && clientMovementState.getKeyMapping().isPresent()) exitConditions.add(clientMovementState.getKeyMapping().get().get().consumeClick());
            for (boolean exit : exitConditions) {
                if (exit) {
                    PlayerMovementStateMachine.VANILLA.setAsMovementState(player, false);
                    break;
                }
            }
        }

        // Set Mantling
        boolean mantleFlag = !player.onGround() && !player.getAbilities().flying && (options.keyJump.isDown() && currentMovementState.getMovementRestriction().canJump()) && MFServerConfig.CONFIG.enableMantling.getAsBoolean();
        if (player.getData(MFDataAttachments.MANTLING.get()) != mantleFlag) {
            player.setData(MFDataAttachments.MANTLING.get(), mantleFlag);
        }

        // Shader
        float partialTick = Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false);
        if (MFClientConfig.CONFIG.enableSepiaShader.get()) {
            float bulletTransitionProgress;
            if (currentMovementState instanceof BulletTimeMovementState bulletTimeMovementState) {
                bulletTransitionProgress = Math.min(1, (player.getData(MFDataAttachments.STATE_TICKS) + partialTick) / (10 * bulletTimeMovementState.timeScale));
            } else {
                bulletTransitionProgress = 0;
            }
            VeilSafeUtil.setUniformFloat(VeilSafeUtil.ShaderLocations.SEPIA_SHADER, "transitionProgress", bulletTransitionProgress);
        }

        if (MFClientConfig.CONFIG.enableSpeedShader.get()) {
            double speed = player.getDeltaMovement().horizontalDistance();
            float speedProgress = (float) Math.min(1.1, Math.max(0, speed - 0.6) / 1);
            VeilSafeUtil.setUniformFloat(VeilSafeUtil.ShaderLocations.SPEED_SHADER, "speedProgress", speedProgress);
        }

        // Elytra
        if (MFServerConfig.CONFIG.enableElytraExit.getAsBoolean()) {
            if (player.isFallFlying()) {
                int fallFlyingTime = player.getData(MFDataAttachments.FALL_FLYING_TIME.get()) + 1;
                player.setData(MFDataAttachments.FALL_FLYING_TIME.get(), fallFlyingTime);

                if (fallFlyingTime > 10) {
                    if (options.keyJump.isDown()) {
                        player.stopFallFlying();
                        player.setData(MFDataAttachments.FALL_FLYING_TIME.get(), 0);
                    }
                }
            }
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
        if (player.onGround() && MFDataAttachments.getMovementStateMachine(player) == PlayerMovementStateMachine.VANILLA
                && player.getData(MFDataAttachments.SLIDE_BUFFER.get()) > 0) {
            PlayerMovementStateMachine.SLIDE.setAsMovementState(player, false);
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

    @SubscribeEvent
    public static void OnComputeCameraAngles(ViewportEvent.ComputeCameraAngles event) {
        Player player = Minecraft.getInstance().player;
        if (player != null && Minecraft.getInstance().options.getCameraType().isFirstPerson()
                && MFDataAttachments.getMovementStateMachine(player) == PlayerMovementStateMachine.ROLL
                && MFClientConfig.CONFIG.enableRollCamera.getAsBoolean()) {
            double partialTicks = event.getPartialTick();
            int stateTicks = player.getData(MFDataAttachments.STATE_TICKS.get());
            if (stateTicks < 15) {
                event.setPitch((float) Mth.lerp(((double) stateTicks + partialTicks) / 14d, event.getPitch(), event.getPitch() + 360));
            }
        }
    }

    @SubscribeEvent
    public static void registerClientCommands(RegisterClientCommandsEvent event) {
        event.getDispatcher().register(
                Commands.literal("movement_features_client")
                        .then(Commands.literal("toggle_debug_gui")
                                .executes(context -> {
                                    Entity entity = context.getSource().getEntity();
                                    entity.setData(MFDataAttachments.SHOW_DEBUG.get(), !entity.getData(MFDataAttachments.SHOW_DEBUG.get()));
                                    return Command.SINGLE_SUCCESS;
                                })
                        )
        );
    }
}
