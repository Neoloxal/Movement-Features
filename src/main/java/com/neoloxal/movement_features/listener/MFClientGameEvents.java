package com.neoloxal.movement_features.listener;

import com.mojang.logging.LogUtils;
import com.neoloxal.movement_features.keymapping.MFKeyMappings;
import com.neoloxal.movement_features.network.payload.ServerboundUpdateMovementStatePayload;
import com.neoloxal.movement_features.world.entity.PlayerMovementState;
import com.neoloxal.movement_features.world.entity.attachment.MFDataAttachments;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import org.slf4j.Logger;

public class MFClientGameEvents {
    private static final Logger LOGGER = LogUtils.getLogger();

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft instance = Minecraft.getInstance();
        Player player = instance.player;
        ClientPacketListener connection = instance.getConnection();
        if (player == null || connection == null) return;
        if (!player.hasData(MFDataAttachments.MOVEMENT_STATE.get())) return;
        PlayerMovementState movementState = player.getData(MFDataAttachments.MOVEMENT_STATE.get());

        if (MFKeyMappings.CRAWL.get().consumeClick()) {
            if (player.onGround()) {
                if (movementState == PlayerMovementState.CRAWL) {
                    connection.send(new ServerboundUpdateMovementStatePayload(PlayerMovementState.VANILLA));
                } else {
                    connection.send(new ServerboundUpdateMovementStatePayload(PlayerMovementState.CRAWL));
                }
            }
        }

        if (movementState == PlayerMovementState.CRAWL) {
            if (instance.options.keyJump.isDown() || instance.options.keyShift.isDown()) {
                connection.send(new ServerboundUpdateMovementStatePayload(PlayerMovementState.VANILLA));
            }
        }
    }
}
