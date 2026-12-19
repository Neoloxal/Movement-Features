package com.neoloxal.movement_features.world.entity.movement_state.state;

import com.neoloxal.movement_features.MovementFeatures;
import com.neoloxal.movement_features.util.DirectionalVelocityHolder;
import com.neoloxal.movement_features.util.PlayerMovementStateUtil;
import com.neoloxal.movement_features.world.entity.attachment.MFDataAttachments;
import com.neoloxal.movement_features.world.entity.movement_state.MovementStateExitType;
import com.neoloxal.movement_features.world.entity.movement_state.PlayerMovementRestriction;
import com.neoloxal.movement_features.world.entity.movement_state.PlayerMovementStateMachine;
import com.zigythebird.playeranim.animation.PlayerAnimationController;
import com.zigythebird.playeranimcore.api.firstPerson.FirstPersonConfiguration;
import com.zigythebird.playeranimcore.api.firstPerson.FirstPersonMode;
import dev.leo.sableplayerragdoll.neoforge.network.RagdollTriggerPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.player.Player;

import java.util.Optional;

public class RollMovementState extends AbstractPlayerMovementState {
    private static final Optional<EntityDimensions> ENTITY_DIMENSIONS = Optional.of(EntityDimensions.scalable(0.6F, 0.6F).withEyeHeight(0.4F));
    private static final ResourceLocation ANIMATION_ID = ResourceLocation.fromNamespaceAndPath(MovementFeatures.MODID, "roll");

    @Override
    public void clientEnterState(Player player) {
        player.setData(MFDataAttachments.EXTRA_VELOCITY.get(), new DirectionalVelocityHolder(0.8, player.getViewYRot(1), 0, 0.9));
        PlayerAnimationController controller = PlayerMovementStateUtil.getAnimationController(player);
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

    @Override
    public PlayerMovementStateMachine getStateMachineState() {
        return PlayerMovementStateMachine.ROLL;
    }

    @Override
    public MovementStateExitType getExitType() {
        return MovementStateExitType.OTHER;
    }

    @Override
    public PlayerMovementRestriction getMovementRestriction() {
        return PlayerMovementRestriction.NONE;
    }

    @Override
    public Optional<EntityDimensions> getEntityDimensions() {
        return ENTITY_DIMENSIONS;
    }

    @Override
    public boolean canBonk() {
        return true;
    }
}
