package com.neoloxal.movement_features.world.entity.movement_state.state;

import com.neoloxal.movement_features.configuration.MFServerConfig;
import com.neoloxal.movement_features.world.entity.movement_state.PlayerMovementRestriction;
import com.neoloxal.movement_features.world.entity.movement_state.MovementStateExitType;
import com.neoloxal.movement_features.world.entity.movement_state.PlayerMovementStateMachine;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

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

    @Override
    public PlayerMovementStateMachine getStateMachineState() {
        return PlayerMovementStateMachine.DIVE;
    }

    @Override
    public boolean isEnabled() {
        return MFServerConfig.CONFIG.enableDive.getAsBoolean();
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
