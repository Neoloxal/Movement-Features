package com.neoloxal.movement_features.world.entity.movement_state.state.client;

import com.neoloxal.movement_features.MovementFeatures;
import com.neoloxal.movement_features.keymapping.MFKeyMappings;
import com.neoloxal.movement_features.util.ClientHelper;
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
import org.spongepowered.asm.mixin.injection.struct.InjectorGroupInfo;

import java.util.Map;
import java.util.Optional;

public class DiveClientMovementState extends AbstractClientPlayerMovementState {
    private static final Optional<Lazy<KeyMapping>> KEY_MAPPING = Optional.of(MFKeyMappings.DIVE);
    private static final ResourceLocation ANIMATION_ID = ResourceLocation.fromNamespaceAndPath(MovementFeatures.MODID, "dive");
    private static final ResourceLocation FIRST_PERSON_ANIMATION_ID = ResourceLocation.fromNamespaceAndPath(MovementFeatures.MODID, "dive_first_person");

    @Override
    public PlayerMovementStateMachine getStateMachineState() {
        return PlayerMovementStateMachine.DIVE;
    }

    @Override
    public void enterState(Player player) {
        PlayerAnimationController controller = ClientHelper.getAnimationController(player);
        controller.triggerAnimation(ClientHelper.isFirstPersonAndLocal(player) ? FIRST_PERSON_ANIMATION_ID : ANIMATION_ID);
        controller.setFirstPersonConfiguration(new FirstPersonConfiguration()
                .setShowLeftArm(true)
                .setShowRightArm(true));
        controller.setFirstPersonMode(FirstPersonMode.THIRD_PERSON_MODEL);
        controller.setFirstPersonFollowsCamera(true);
    }

    @Override
    public void tick(Player player) {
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
    public Optional<Lazy<KeyMapping>> getKeyMapping() {
        return KEY_MAPPING;
    }

    @Override
    public void onKeyPressed(Player player, PlayerMovementStateMachine movementState) {
        if (!player.onGround()) {
            getStateMachineState().setAsMovementState(player, false);
        }
    }
}
