package com.neoloxal.movement_features.attachment;

import com.mojang.serialization.Codec;
import com.neoloxal.movement_features.MovementFeatures;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.entity.Entity;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.Supplier;

public class MFDataAttachments {
    private static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, MovementFeatures.MODID);

    public static final Supplier<AttachmentType<Integer>> JUMPS_LEFT = ATTACHMENT_TYPES.register(
            "jumps_left", () -> AttachmentType.builder(() -> 2).serialize(Codec.INT).build()
    );

    public static void register(IEventBus eventBus) {
        ATTACHMENT_TYPES.register(eventBus);
    }
}
