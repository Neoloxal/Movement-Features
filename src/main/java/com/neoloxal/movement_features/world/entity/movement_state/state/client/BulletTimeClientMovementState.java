package com.neoloxal.movement_features.world.entity.movement_state.state.client;

import com.neoloxal.movement_features.util.VeilUtil;
import com.neoloxal.movement_features.world.entity.movement_state.PlayerMovementStateMachine;
import com.neoloxal.movement_features.world.entity.movement_state.state.BulletTimeMovementState;
import foundry.veil.Veil;
import foundry.veil.api.client.render.VeilRenderSystem;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import java.util.function.Supplier;

import static com.neoloxal.movement_features.world.entity.movement_state.state.BulletTimeMovementState.isSinglePlayer;

public class BulletTimeClientMovementState extends AbstractClientPlayerMovementState {
    private final Supplier<Float> timeScale = () -> {
        if (getStateMachineState().getMovementState() instanceof BulletTimeMovementState bulletTimeMovementState) return bulletTimeMovementState.timeScale;
        return 1f;
    };

    @Override
    public PlayerMovementStateMachine getStateMachineState() {
        return PlayerMovementStateMachine.BULLET_TIME;
    }

    @Override
    public void clientEnterState(Player player) {
        if (!isSinglePlayer(player.level())) {
            Vec3 timeScaledVelocity = player.getDeltaMovement().scale(timeScale.get());
            player.setDeltaMovement(timeScaledVelocity);
        }
        VeilRenderSystem.renderer().getPostProcessingManager().add(VeilUtil.ShaderLocations.SEPIA_SHADER);
    }

    @Override
    public void clientExitState(Player player) {
        if (!isSinglePlayer(player.level())) {
            Vec3 timeScaledVelocity = player.getDeltaMovement().scale(1 / timeScale.get());
            player.setDeltaMovement(timeScaledVelocity);
        }
        VeilRenderSystem.renderer().getPostProcessingManager().remove(VeilUtil.ShaderLocations.SEPIA_SHADER);
    }
}
