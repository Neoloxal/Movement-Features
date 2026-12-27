package com.neoloxal.movement_features.world.entity.attachment;

import com.mojang.serialization.Codec;
import com.neoloxal.movement_features.MovementFeatures;
import com.neoloxal.movement_features.util.DirectionalVelocityHolder;
import com.neoloxal.movement_features.world.entity.movement_state.PlayerMovementStateMachine;
import com.neoloxal.movement_features.world.entity.movement_state.state.AbstractPlayerMovementState;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.entity.LivingEntity;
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

    public static final Supplier<AttachmentType<PlayerMovementStateMachine>> MOVEMENT_STATE = ATTACHMENT_TYPES.register(
            "movement_state", () -> AttachmentType.builder(() -> PlayerMovementStateMachine.VANILLA)
                    .serialize(PlayerMovementStateMachine.CODEC)
                    .build()
    );

    public static final Supplier<AttachmentType<Integer>> STATE_TICKS = ATTACHMENT_TYPES.register(
            "state_ticks", () -> AttachmentType.builder(() -> 0).serialize(Codec.INT).build()
    );

    public static final Supplier<AttachmentType<DirectionalVelocityHolder>> EXTRA_VELOCITY = ATTACHMENT_TYPES.register(
            "extra_velocity", () -> AttachmentType.builder(() -> DirectionalVelocityHolder.NONE).build()
    );

    public static final Supplier<AttachmentType<Integer>> INVULNERABILITY_TICKS = ATTACHMENT_TYPES.register(
            "invulnerability_ticks", () -> AttachmentType.builder(() -> 0).serialize(Codec.INT).build()
    );

    public static final Supplier<AttachmentType<Integer>> SLIDE_BUFFER = ATTACHMENT_TYPES.register(
            "slide_buffer", () -> AttachmentType.builder(() -> 0).serialize(Codec.INT).build()
    );

    public static final Supplier<AttachmentType<Integer>> FALL_FLYING_TIME = ATTACHMENT_TYPES.register(
            "fall_flying_time", () -> AttachmentType.builder(() -> 0).build()
    );

    public static final Supplier<AttachmentType<Boolean>> MANTLING = booleanAttachmentSynced("mantling", false);

    public static final Supplier<AttachmentType<Boolean>> SHOW_DEBUG = ATTACHMENT_TYPES.register(
            "show_debug", () -> AttachmentType.builder(() -> false).serialize(Codec.BOOL).copyOnDeath().build()
    );

    public static void register(IEventBus eventBus) {
        ATTACHMENT_TYPES.register(eventBus);
    }

    public static AbstractPlayerMovementState getMovementState(LivingEntity entity) {
        return getMovementStateMachine(entity).getMovementState();
    }

    public static PlayerMovementStateMachine getMovementStateMachine(LivingEntity entity) {
        if (entity.hasData(MOVEMENT_STATE.get())) return entity.getData(MOVEMENT_STATE.get());
        return PlayerMovementStateMachine.VANILLA;
    }

    // Might be useful later...
    private static Supplier<AttachmentType<Boolean>> booleanAttachment(final String name, final boolean defaultValue) {
        return ATTACHMENT_TYPES.register(
                name, () -> AttachmentType.builder(() -> defaultValue).serialize(Codec.BOOL).build()
        );
    }

    private static Supplier<AttachmentType<Boolean>> booleanAttachmentSynced(final String name, final boolean defaultValue) {
        return ATTACHMENT_TYPES.register(
                name, () -> AttachmentType.builder(() -> defaultValue).serialize(Codec.BOOL).sync(ByteBufCodecs.BOOL).build()
        );
    }
}
