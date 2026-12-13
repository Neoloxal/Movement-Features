package com.neoloxal.movement_features.world.entity.attribute;

import com.neoloxal.movement_features.MovementFeatures;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.world.entity.ai.attributes.Attribute;

public class MFAttributes {
    private static final DeferredRegister<Attribute> ATTRIBUTES =
            DeferredRegister.create(BuiltInRegistries.ATTRIBUTE, MovementFeatures.MODID);

    public static final Holder<Attribute> JUMPS = ATTRIBUTES.register(
            "jumps", () -> new RangedAttribute(
                    "attributes.movement_features.jumps",
                    2,
                    0, Integer.MAX_VALUE
            ).setSyncable(true)
    );

    public static void register(IEventBus eventBus) {
        ATTRIBUTES.register(eventBus);
    }
}
