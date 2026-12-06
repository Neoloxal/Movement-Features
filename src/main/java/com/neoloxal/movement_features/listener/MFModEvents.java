package com.neoloxal.movement_features.listener;

import com.neoloxal.movement_features.attribute.MFAttributes;
import net.minecraft.world.entity.EntityType;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeModificationEvent;

public class MFModEvents {
    @SubscribeEvent
    public static void registerAttributes(EntityAttributeModificationEvent event) {
        event.add(
                EntityType.PLAYER,
                MFAttributes.JUMPS
        );
    }
}
