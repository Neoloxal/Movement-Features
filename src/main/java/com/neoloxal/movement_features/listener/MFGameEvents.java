package com.neoloxal.movement_features.listener;

import com.mojang.logging.LogUtils;
import com.neoloxal.movement_features.world.entity.attachment.MFDataAttachments;
import com.neoloxal.movement_features.world.entity.attribute.MFAttributes;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import org.slf4j.Logger;

public class MFGameEvents {
    private static final Logger LOGGER = LogUtils.getLogger();

    @SubscribeEvent
    public static void onPlayerLand(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.level().isClientSide() && player.onGround()) {
            player.setData(MFDataAttachments.JUMPS_LEFT, (int) player.getAttribute(MFAttributes.JUMPS).getValue());
        }
    }
}
