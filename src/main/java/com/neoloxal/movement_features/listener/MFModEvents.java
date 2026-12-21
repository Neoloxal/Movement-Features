package com.neoloxal.movement_features.listener;

import com.mojang.logging.LogUtils;
import com.neoloxal.movement_features.network.handler.MFClientPayloadHandler;
import com.neoloxal.movement_features.network.handler.MFServerPayloadHandler;
import com.neoloxal.movement_features.network.payload.ClientboundMovementStateSuccessPacket;
import com.neoloxal.movement_features.network.payload.ClientboundPlayAnimationPacket;
import com.neoloxal.movement_features.network.payload.ServerboundBonkPacket;
import com.neoloxal.movement_features.network.payload.ServerboundUpdateMovementStatePacket;
import com.neoloxal.movement_features.world.entity.attribute.MFAttributes;
import net.minecraft.world.entity.EntityType;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeModificationEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import org.slf4j.Logger;

public class MFModEvents {
    private static final Logger LOGGER = LogUtils.getLogger();

    @SubscribeEvent
    public static void registerAttributes(EntityAttributeModificationEvent event) {
        event.add(
                EntityType.PLAYER,
                MFAttributes.JUMPS
        );
    }

    @SubscribeEvent
    public static void registerPayloads(RegisterPayloadHandlersEvent event) {
        final PayloadRegistrar registrar = event.registrar("1");

        registrar.playToServer(
                ServerboundUpdateMovementStatePacket.TYPE,
                ServerboundUpdateMovementStatePacket.STREAM_CODEC,
                MFServerPayloadHandler::updateMovementStateHandler
        );

        registrar.playToServer(
                ServerboundBonkPacket.TYPE,
                ServerboundBonkPacket.STREAM_CODEC,
                MFServerPayloadHandler::bonkHandler
        );

        registrar.playToClient(
                ClientboundMovementStateSuccessPacket.TYPE,
                ClientboundMovementStateSuccessPacket.STREAM_CODEC,
                MFClientPayloadHandler::movementStateSuccessHandler
        );

        registrar.playToClient(
                ClientboundPlayAnimationPacket.TYPE,
                ClientboundPlayAnimationPacket.STREAM_CODEC,
                MFClientPayloadHandler::playAnimationHandler
        );
    }
}
