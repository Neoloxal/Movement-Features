package com.neoloxal.movement_features.util;

import com.neoloxal.movement_features.world.entity.PlayerMovementState;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.world.entity.player.Player;

@FunctionalInterface
public interface KeyStateEntranceReaction {
    void run(Player player, PlayerMovementState currentState, ClientPacketListener connection);
}
