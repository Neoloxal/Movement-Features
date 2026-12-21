package com.neoloxal.movement_features.listener;

import com.mojang.logging.LogUtils;
import com.neoloxal.movement_features.MovementFeatures;
import com.neoloxal.movement_features.client.gui.MovementStateGuiLayer;
import com.neoloxal.movement_features.keymapping.MFKeyMappings;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import org.slf4j.Logger;

public class MFClientModEvents {
    private static final Logger LOGGER = LogUtils.getLogger();

    @SubscribeEvent
    public static void registerKeyMappings(RegisterKeyMappingsEvent event) {
        event.register(MFKeyMappings.CRAWL.get());
        event.register(MFKeyMappings.DIVE.get());
        event.register(MFKeyMappings.SLIDE.get());
        event.register(MFKeyMappings.DODGE.get());
    }

    @SubscribeEvent
    public static void registerGuiLayers(RegisterGuiLayersEvent event) {
        event.registerAboveAll(ResourceLocation.fromNamespaceAndPath(MovementFeatures.MODID, "movement_state"), new MovementStateGuiLayer());
    }
}
