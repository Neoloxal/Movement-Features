package com.neoloxal.movement_features.world.entity.movement_state.state;

import com.neoloxal.movement_features.keymapping.MFKeyMappings;
import com.neoloxal.movement_features.world.entity.movement_state.PlayerMovementRestriction;
import com.neoloxal.movement_features.world.entity.movement_state.PlayerMovementStateExitType;
import com.neoloxal.movement_features.world.entity.movement_state.PlayerMovementStateMachine;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.Lazy;

import java.util.Optional;

public class DiveMovementState extends PlayerMovementState {
    private final Optional<EntityDimensions> entityDimensions = Optional.of(EntityDimensions.scalable(0.6F, 0.6F).withEyeHeight(0.4F));
    private final PlayerMovementRestriction movementRestriction = new PlayerMovementRestriction.Builder(PlayerMovementRestriction.NONE)
            .setJump(true)
            .build();
    private final PlayerMovementStateExitType exitType = new PlayerMovementStateExitType.Builder()
            .setJump(true)
            .setLanding(true)
            .build();
    private final Optional<Lazy<KeyMapping>> keyMapping = Optional.of(MFKeyMappings.DIVE);

    @Override
    public PlayerMovementStateMachine getStateMachineState() {
        return PlayerMovementStateMachine.DIVE;
    }

    @Override
    public void enterState(Player player) {
        Vec3 deltaMovement = player.getForward().scale(1);
        deltaMovement.add(0, .75, 0);
        player.addDeltaMovement(deltaMovement);
        if (player instanceof ServerPlayer serverPlayer) {
            serverPlayer.connection.send(new ClientboundSetEntityMotionPacket(player.getId(), deltaMovement));
        }
    }

    @Override
    public Optional<Lazy<KeyMapping>> getKeyMapping() {
        return keyMapping;
    }

    @Override
    public void onKeyPressed(Player player, PlayerMovementStateMachine movementState, ClientPacketListener connection) {
        if (!player.onGround()) {
            sendStatePayload(connection);
        }
    }

    @Override
    public Optional<EntityDimensions> getEntityDimensions() {
        return entityDimensions;
    }

    @Override
    public PlayerMovementRestriction getMovementRestriction() {
        return movementRestriction;
    }

    @Override
    public PlayerMovementStateExitType getExitType() {
        return exitType;
    }
}
