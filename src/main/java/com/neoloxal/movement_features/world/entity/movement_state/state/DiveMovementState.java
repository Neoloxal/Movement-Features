package com.neoloxal.movement_features.world.entity.movement_state.state;

import com.neoloxal.movement_features.MovementFeatures;
import com.neoloxal.movement_features.keymapping.MFKeyMappings;
import com.neoloxal.movement_features.util.PlayerMovementStateUtil;
import com.neoloxal.movement_features.world.entity.movement_state.PlayerMovementRestriction;
import com.neoloxal.movement_features.world.entity.movement_state.MovementStateExitType;
import com.neoloxal.movement_features.world.entity.movement_state.PlayerMovementStateMachine;
import com.zigythebird.playeranim.animation.PlayerAnimationController;
import com.zigythebird.playeranimcore.api.firstPerson.FirstPersonConfiguration;
import com.zigythebird.playeranimcore.api.firstPerson.FirstPersonMode;
import net.minecraft.client.KeyMapping;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.Lazy;

import java.util.Optional;

public class DiveMovementState extends AbstractPlayerMovementState {
    private static final Optional<EntityDimensions> ENTITY_DIMENSIONS = Optional.of(EntityDimensions.scalable(0.6F, 0.6F).withEyeHeight(0.4F));
    private static final PlayerMovementRestriction MOVEMENT_RESTRICTION = new PlayerMovementRestriction.Builder(PlayerMovementRestriction.NONE)
            .setJump(true)
            .build();
    private static final MovementStateExitType EXIT_TYPE = new MovementStateExitType.Builder()
            .setJump(true)
            .setLanding(true)
            .build();
    private static final Optional<Lazy<KeyMapping>> KEY_MAPPING = Optional.of(MFKeyMappings.DIVE);
    private static final ResourceLocation ANIMATION_ID = ResourceLocation.fromNamespaceAndPath(MovementFeatures.MODID, "dive");

    @Override
    public PlayerMovementStateMachine getStateMachineState() {
        return PlayerMovementStateMachine.DIVE;
    }

    @Override
    public void enterState(Player player) {
        Vec3 deltaMovement = player.getForward().scale(player.isSprinting() ? 1.1 : 0.9);
        deltaMovement = new Vec3(deltaMovement.x(), 0.4, deltaMovement.z());
        player.addDeltaMovement(deltaMovement);
        if (player instanceof ServerPlayer serverPlayer) {
            serverPlayer.connection.send(new ClientboundSetEntityMotionPacket(player.getId(), deltaMovement));
        }
    }

    @Override
    public void clientEnterState(Player player) {
        PlayerAnimationController controller = PlayerMovementStateUtil.getAnimationController(player);
        controller.triggerAnimation(ANIMATION_ID);
        controller.setFirstPersonConfiguration(new FirstPersonConfiguration()
                .setShowLeftArm(true)
                .setShowRightArm(true));
        controller.setFirstPersonMode(FirstPersonMode.THIRD_PERSON_MODEL);
        controller.setFirstPersonFollowsCamera(true);
    }

    @Override
    public Optional<Lazy<KeyMapping>> getKeyMapping() {
        return KEY_MAPPING;
    }

    @Override
    public void onKeyPressed(Player player, PlayerMovementStateMachine movementState) {
        if (!player.onGround()) {
            sendStatePayload(player);
        }
    }

    @Override
    public Optional<EntityDimensions> getEntityDimensions() {
        return ENTITY_DIMENSIONS;
    }

    @Override
    public float getFoodExhaustion() {
        return 0.8f;
    }

    @Override
    public boolean canBonk() {
        return true;
    }

    @Override
    public PlayerMovementRestriction getMovementRestriction() {
        return MOVEMENT_RESTRICTION;
    }

    @Override
    public MovementStateExitType getExitType() {
        return EXIT_TYPE;
    }
}
