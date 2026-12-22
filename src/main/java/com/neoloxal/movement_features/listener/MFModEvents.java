package com.neoloxal.movement_features.listener;

import com.mojang.logging.LogUtils;
import com.neoloxal.movement_features.MovementFeatures;
import com.neoloxal.movement_features.compat.VeilSafeUtil;
import com.neoloxal.movement_features.compat.VeilUtil;
import com.neoloxal.movement_features.configuration.MFClientConfig;
import com.neoloxal.movement_features.network.handler.MFClientPayloadHandler;
import com.neoloxal.movement_features.network.handler.MFServerPayloadHandler;
import com.neoloxal.movement_features.network.payload.ClientboundMovementStateSuccessPacket;
import com.neoloxal.movement_features.network.payload.ServerboundBonkPacket;
import com.neoloxal.movement_features.network.payload.ServerboundUpdateMovementStatePacket;
import com.neoloxal.movement_features.util.ClientHelper;
import com.neoloxal.movement_features.world.entity.attribute.MFAttributes;
import net.minecraft.world.entity.EntityType;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeModificationEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import org.slf4j.Logger;

import java.util.Objects;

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
    }

    @SubscribeEvent
    public static void onConfigLoaded(ModConfigEvent.Reloading event) {
        ModConfig config = event.getConfig();
        if (config.getType() == ModConfig.Type.CLIENT && Objects.equals(config.getModId(), MovementFeatures.MODID)) {
            if (!MFClientConfig.CONFIG.enableSpeedShader.getAsBoolean()) {
                VeilSafeUtil.removePostProcess(VeilSafeUtil.ShaderLocations.SPEED_SHADER);
            }
            if (MFClientConfig.CONFIG.enableSpeedShader.getAsBoolean()) {
                VeilSafeUtil.addPostProcess(VeilSafeUtil.ShaderLocations.SPEED_SHADER);
            }
            if (!MFClientConfig.CONFIG.enableSepiaShader.getAsBoolean()) {
                VeilSafeUtil.removePostProcess(VeilSafeUtil.ShaderLocations.SEPIA_SHADER);
            }
        }
    }
}
