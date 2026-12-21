package com.neoloxal.movement_features.world.entity.movement_state.state.client;

import com.neoloxal.movement_features.MovementFeatures;
import com.neoloxal.movement_features.util.ClientHelper;
import com.neoloxal.movement_features.util.DirectionalVelocityHolder;
import com.neoloxal.movement_features.world.entity.attachment.MFDataAttachments;
import com.neoloxal.movement_features.world.entity.movement_state.PlayerMovementStateMachine;
import com.zigythebird.playeranim.animation.PlayerAnimationController;
import com.zigythebird.playeranimcore.api.firstPerson.FirstPersonConfiguration;
import com.zigythebird.playeranimcore.api.firstPerson.FirstPersonMode;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;

public class RollClientMovementState extends AbstractClientPlayerMovementState {
    private static final ResourceLocation ANIMATION_ID = ResourceLocation.fromNamespaceAndPath(MovementFeatures.MODID, "roll");

    @Override
    public PlayerMovementStateMachine getStateMachineState() {
        return PlayerMovementStateMachine.ROLL;
    }

    @Override
    public void clientEnterState(Player player) {
        player.setData(MFDataAttachments.EXTRA_VELOCITY.get(), new DirectionalVelocityHolder(0.8, player.getViewYRot(1), 0, 0.9));
        PlayerAnimationController controller = ClientHelper.getAnimationController(player);
        controller.triggerAnimation(ANIMATION_ID);
        controller.setFirstPersonConfiguration(new FirstPersonConfiguration()
                .setShowLeftArm(false)
                .setShowLeftItem(false)
                .setShowRightArm(false)
                .setShowRightItem(false));
        controller.setFirstPersonMode(FirstPersonMode.THIRD_PERSON_MODEL);
    }

    @Override
    public void clientTick(Player player) {
        if (player.getData(MFDataAttachments.EXTRA_VELOCITY.get()).velocity() < 0.2) {
            PlayerMovementStateMachine.SLIDE.setAsMovementState(player, false);
        }
    }
}
