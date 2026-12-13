package com.neoloxal.movement_features;

import com.mojang.logging.LogUtils;
import com.neoloxal.movement_features.world.entity.attachment.MFDataAttachments;
import com.neoloxal.movement_features.world.entity.attribute.MFAttributes;
import com.neoloxal.movement_features.listener.MFGameEvents;
import com.neoloxal.movement_features.listener.MFModEvents;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;

@Mod(MovementFeatures.MODID)
public class MovementFeatures {
    public static final String MODID = "movement_features";
    private static final Logger LOGGER = LogUtils.getLogger();

    public MovementFeatures(IEventBus modEventBus, ModContainer modContainer) {
        MFAttributes.register(modEventBus);
        MFDataAttachments.register(modEventBus);

        modEventBus.register(MFModEvents.class);
        NeoForge.EVENT_BUS.register(MFGameEvents.class);
    }
}
