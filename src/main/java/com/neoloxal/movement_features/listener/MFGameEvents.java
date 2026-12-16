package com.neoloxal.movement_features.listener;

import com.mojang.logging.LogUtils;
import com.neoloxal.movement_features.network.payload.ServerboundUpdateMovementStatePacket;
import com.neoloxal.movement_features.world.entity.movement_state.PlayerMovementStateMachine;
import com.neoloxal.movement_features.world.entity.attachment.MFDataAttachments;
import com.neoloxal.movement_features.world.entity.attribute.MFAttributes;
import com.neoloxal.movement_features.world.entity.movement_state.state.AbstractPlayerMovementState;
import com.neoloxal.movement_features.world.entity.movement_state.state.VanillaMovementState;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import org.slf4j.Logger;

public class MFGameEvents {
    private static final Logger LOGGER = LogUtils.getLogger();

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.level().isClientSide() && player.onGround()) {
            player.setData(MFDataAttachments.JUMPS_LEFT, (int) player.getAttribute(MFAttributes.JUMPS).getValue());
        }
    }

    @SubscribeEvent
    public static void onPlayerLand(LivingFallEvent event) {
        LivingEntity entity = event.getEntity();
        if (entity.level().isClientSide()) {
            AbstractPlayerMovementState currentState = MFDataAttachments.getMovementState(entity);
            for (PlayerMovementStateMachine movementState : PlayerMovementStateMachine.values()) {
                AbstractPlayerMovementState movementState1 = movementState.getMovementState();
                if (currentState.getStateMachineState() == movementState) {
                    if (movementState1.getExitType().exitFromLanding()) {
                        Minecraft.getInstance().getConnection().send(new ServerboundUpdateMovementStatePacket(PlayerMovementStateMachine.VANILLA));
                    }
                }
            }
        }
    }
}
