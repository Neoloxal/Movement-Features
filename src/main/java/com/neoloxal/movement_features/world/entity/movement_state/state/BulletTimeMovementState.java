package com.neoloxal.movement_features.world.entity.movement_state.state;

import com.neoloxal.movement_features.configuration.MFServerConfig;
import com.neoloxal.movement_features.util.ClientHelper;
import com.neoloxal.movement_features.world.entity.movement_state.PlayerMovementRestriction;
import com.neoloxal.movement_features.world.entity.movement_state.MovementStateExitType;
import com.neoloxal.movement_features.world.entity.movement_state.PlayerMovementStateMachine;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.TickRateManager;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.Tags;

import java.util.Optional;

public class BulletTimeMovementState extends AbstractPlayerMovementState {
    private final MovementStateExitType exitType = new MovementStateExitType.Builder().setLanding(true).build();
    public final float timeScale = 0.5f;

    private float normalTickRate = 20;

    @Override
    public void enterState(Player player) {
        if (isSinglePlayer(player.level())) {
            TickRateManager manager = player.level().tickRateManager();
            float newNormalTickRate = manager.tickrate();
            if (newNormalTickRate == normalTickRate * timeScale) return;
            normalTickRate = newNormalTickRate;
            manager.setTickRate(normalTickRate * timeScale);
        }
    }

    @Override
    public void tick(Player player) {
        float exhaustion = 0.35f;
        if (isSinglePlayer(player.level())) {
            exhaustion *= 1 / timeScale;
        }
        if (((ServerPlayer) player).gameMode.isSurvival()) {
            player.causeFoodExhaustion(exhaustion);
        }
        if (!player.level().isClientSide()) {
            if (!player.getItemInHand(player.getUsedItemHand()).is(Tags.Items.TOOLS_BOW)) {
                PlayerMovementStateMachine.VANILLA.setAsMovementState(player, true);
            }
        }
    }

    @Override
    public void exitState(Player player) {
        if (isSinglePlayer(player.level())) {
            TickRateManager manager = player.level().tickRateManager();
            manager.setTickRate(normalTickRate);
        }
    }

    @Override
    public PlayerMovementStateMachine getStateMachineState() {
        return PlayerMovementStateMachine.BULLET_TIME;
    }

    @Override
    public boolean isEnabled() {
        return MFServerConfig.CONFIG.enableBulletTime.getAsBoolean();
    }

    @Override
    public MovementStateExitType getExitType() {
        return exitType;
    }

    @Override
    public PlayerMovementRestriction getMovementRestriction() {
        return PlayerMovementRestriction.ALL;
    }

    @Override
    public Optional<EntityDimensions> getEntityDimensions() {
        return Optional.empty();
    }

    @Override
    public float getFoodExhaustion() {
        return 0;
    }

    @Override
    public boolean canBonk() {
        return false;
    }

    public static boolean isSinglePlayer(Level level) {
        if (level instanceof ServerLevel serverLevel) {
            return !serverLevel.getServer().isPublished();
        }
        return ClientHelper.isSingleplayer();
    }
}
