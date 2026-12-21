package com.neoloxal.movement_features.world.entity.movement_state.state;

import com.neoloxal.movement_features.MovementFeatures;
import com.neoloxal.movement_features.keymapping.MFKeyMappings;
import com.neoloxal.movement_features.util.DirectionalVelocityHolder;
import com.neoloxal.movement_features.util.PlayerMovementStateUtil;
import com.neoloxal.movement_features.world.entity.attachment.MFDataAttachments;
import com.neoloxal.movement_features.world.entity.movement_state.PlayerMovementRestriction;
import com.neoloxal.movement_features.world.entity.movement_state.MovementStateExitType;
import com.neoloxal.movement_features.world.entity.movement_state.PlayerMovementStateMachine;
import com.zigythebird.playeranim.animation.PlayerAnimationController;
import com.zigythebird.playeranimcore.api.firstPerson.FirstPersonConfiguration;
import com.zigythebird.playeranimcore.api.firstPerson.FirstPersonMode;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.common.util.Lazy;

import java.util.Optional;

public class SlideMovementState extends AbstractPlayerMovementState {
    private static final Optional<EntityDimensions> ENTITY_DIMENSIONS = Optional.of(EntityDimensions.scalable(0.6F, 0.6F).withEyeHeight(0.4F));
    private static final PlayerMovementRestriction MOVEMENT_RESTRICTION = new PlayerMovementRestriction.Builder(PlayerMovementRestriction.NONE)
            .setJump(true)
            .setStrafe(true)
            .build();
    private static final MovementStateExitType EXIT_TYPE = new MovementStateExitType.Builder()
            .setJump(true)
            .setLanding(true)
            .build();
    private static final ResourceLocation ANIMATION_ID = ResourceLocation.fromNamespaceAndPath(MovementFeatures.MODID, "slide");

    @Override
    public void clientEnterState(Player player) {
        player.setData(MFDataAttachments.EXTRA_VELOCITY.get(), new DirectionalVelocityHolder(0.8, player.getViewYRot(1), 0, 0.8));

        PlayerAnimationController controller = PlayerMovementStateUtil.getAnimationController(player);
        controller.triggerAnimation(ANIMATION_ID);
        controller.setFirstPersonConfiguration(new FirstPersonConfiguration()
                .setShowLeftArm(true)
                .setShowRightArm(true));
        controller.setFirstPersonMode(FirstPersonMode.THIRD_PERSON_MODEL);
        controller.setFirstPersonFollowsCamera(false);
    }

    @Override
    public void clientTick(Player player) {
        if (player.getData(MFDataAttachments.EXTRA_VELOCITY.get()).velocity() < 0.05) {
            PlayerMovementStateMachine.VANILLA.setAsMovementState(player, false);
        }
    }

    @Override
    public void clientExitState(Player player) {
        if (player.getData(MFDataAttachments.EXTRA_VELOCITY.get()).velocity() > 0.05) {
            player.getFoodData().addExhaustion(0.6f);
            player.setDeltaMovement(player.getDeltaMovement().subtract(player.getData(MFDataAttachments.EXTRA_VELOCITY.get()).getVec3()));
            player.setData(MFDataAttachments.EXTRA_VELOCITY.get(), new DirectionalVelocityHolder(0.2, player.getViewYRot(1), player.getViewXRot(1) / 2, 0.1));
        }
    }

    @Override
    public PlayerMovementStateMachine getStateMachineState() {
        return PlayerMovementStateMachine.SLIDE;
    }

    @Override
    public MovementStateExitType getExitType() {
        return EXIT_TYPE;
    }

    @Override
    public PlayerMovementRestriction getMovementRestriction() {
        return MOVEMENT_RESTRICTION;
    }

    @Override
    public Optional<EntityDimensions> getEntityDimensions() {
        return ENTITY_DIMENSIONS;
    }

    @Override
    public float getFoodExhaustion() {
        return 0.5f;
    }

    @Override
    public Optional<Lazy<KeyMapping>> getKeyMapping() {
        return Optional.of(MFKeyMappings.SLIDE);
    }

    @Override
    public void onKeyPressed(Player player, PlayerMovementStateMachine movementState) {
        if (player.onGround()) {
            sendStatePayload(player);
        } else {
            player.setData(MFDataAttachments.SLIDE_BUFFER.get(), 10);
        }
    }

    @Override
    public boolean canBonk() {
        return false;
    }
}
