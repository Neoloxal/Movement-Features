package com.neoloxal.movement_features;

import com.neoloxal.movement_features.keymapping.MFKeyMappings;
import com.neoloxal.movement_features.listener.MFClientGameEvents;
import com.neoloxal.movement_features.listener.MFClientModEvents;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;

@Mod(value = MovementFeatures.MODID, dist = Dist.CLIENT)
public class MovementFeaturesClient {
    public MovementFeaturesClient(IEventBus modEventBus, ModContainer modContainer) {
        modEventBus.register(MFClientModEvents.class);
        NeoForge.EVENT_BUS.register(MFClientGameEvents.class);
        MFKeyMappings.register();
    }
}
