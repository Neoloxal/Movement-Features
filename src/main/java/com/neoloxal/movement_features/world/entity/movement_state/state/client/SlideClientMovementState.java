package com.neoloxal.movement_features.world.entity.movement_state.state.client;

import com.neoloxal.movement_features.MovementFeatures;
import com.neoloxal.movement_features.keymapping.MFKeyMappings;
import com.neoloxal.movement_features.util.ClientHelper;
import com.neoloxal.movement_features.util.DirectionalVelocityHolder;
import com.neoloxal.movement_features.world.entity.attachment.MFDataAttachments;
import com.neoloxal.movement_features.world.entity.movement_state.PlayerMovementStateMachine;
import com.zigythebird.playeranim.animation.PlayerAnimResources;
import com.zigythebird.playeranim.animation.PlayerAnimationController;
import com.zigythebird.playeranimcore.animation.Animation;
import com.zigythebird.playeranimcore.api.firstPerson.FirstPersonConfiguration;
import com.zigythebird.playeranimcore.api.firstPerson.FirstPersonMode;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.common.util.Lazy;

import java.util.Map;
import java.util.Optional;

public class SlideClientMovementState extends AbstractClientPlayerMovementState {
    private static final Optional<Lazy<KeyMapping>> KEY_MAPPING = Optional.of(MFKeyMappings.SLIDE);
    private static final ResourceLocation ANIMATION_ID = ResourceLocation.fromNamespaceAndPath(MovementFeatures.MODID, "slide");
    private static final ResourceLocation FIRST_PERSON_ANIMATION_ID = ResourceLocation.fromNamespaceAndPath(MovementFeatures.MODID, "slide_first_person");

    @Override
    public PlayerMovementStateMachine getStateMachineState() {
        return PlayerMovementStateMachine.SLIDE;
    }

    @Override
    public void enterState(Player player) {
        player.setData(MFDataAttachments.EXTRA_VELOCITY.get(), new DirectionalVelocityHolder(0.8, player.getViewYRot(1), 0, 0.8));

        PlayerAnimationController controller = ClientHelper.getAnimationController(player);
        controller.triggerAnimation(ClientHelper.isFirstPersonAndLocal(player) ? FIRST_PERSON_ANIMATION_ID : ANIMATION_ID);
        controller.setFirstPersonConfiguration(new FirstPersonConfiguration()
                .setShowLeftArm(true)
                .setShowRightArm(true));
        controller.setFirstPersonMode(FirstPersonMode.THIRD_PERSON_MODEL);
        controller.setFirstPersonFollowsCamera(false);
    }

    @Override
    public void tick(Player player) {
        if (player.getData(MFDataAttachments.EXTRA_VELOCITY.get()).velocity() < 0.05) {
            PlayerMovementStateMachine.VANILLA.setAsMovementState(player, false);
        }

        PlayerAnimationController controller = ClientHelper.getAnimationController(player);
        ResourceLocation currentAnimation = null;
        for (Map.Entry<ResourceLocation, Animation> entry : PlayerAnimResources.getAnimations().entrySet()) {
            if (entry.getValue().uuid().equals(controller.getCurrentAnimationInstance().uuid())) {
                currentAnimation = entry.getKey();
                break;
            }
        }
        if (currentAnimation != null) {
            boolean isAnimationFirstPerson = currentAnimation.equals(FIRST_PERSON_ANIMATION_ID);
            if (!Minecraft.getInstance().options.getCameraType().isFirstPerson() && isAnimationFirstPerson) {
                controller.triggerAnimation(ANIMATION_ID);
            } else if (Minecraft.getInstance().options.getCameraType().isFirstPerson() && !isAnimationFirstPerson) {
                controller.triggerAnimation(FIRST_PERSON_ANIMATION_ID);
            }
        }
    }

    @Override
    public void exitState(Player player) {
        if (player.getData(MFDataAttachments.EXTRA_VELOCITY.get()).velocity() > 0.05) {
            player.getFoodData().addExhaustion(0.6f);
            player.setDeltaMovement(player.getDeltaMovement().subtract(player.getData(MFDataAttachments.EXTRA_VELOCITY.get()).getVec3()));
            player.setData(MFDataAttachments.EXTRA_VELOCITY.get(), new DirectionalVelocityHolder(0.2, player.getViewYRot(1), player.getViewXRot(1) / 2, 0.1));
        }
    }

    @Override
    public Optional<Lazy<KeyMapping>> getKeyMapping() {
        return KEY_MAPPING;
    }

    @Override
    public void onKeyPressed(Player player, PlayerMovementStateMachine movementState) {
        if (player.onGround()) {
            getStateMachineState().setAsMovementState(player, false);
        } else {
            player.setData(MFDataAttachments.SLIDE_BUFFER.get(), 10);
        }
    }
}
