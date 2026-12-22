package com.neoloxal.movement_features.compat;

import com.neoloxal.movement_features.network.payload.ServerboundBonkPacket;
import com.neoloxal.movement_features.world.entity.movement_state.PlayerMovementStateMachine;
import dev.leo.sableplayerragdoll.api.DespawnCondition;
import dev.leo.sableplayerragdoll.api.RagdollAPI;
import dev.leo.sableplayerragdoll.api.RagdollLaunchOptions;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.List;

public class RagdollUtil {
    public static void bonkPlayer(Player player, Vec3 inVec) {
        if (player instanceof ServerPlayer serverPlayer) {
            bonkPlayerHandler(player, inVec);
        } else {
            PacketDistributor.sendToServer(new ServerboundBonkPacket(player.getUUID(), inVec));
        }
        PlayerMovementStateMachine.VANILLA.setAsMovementState(player, player instanceof ServerPlayer);
    }

    public static void bonkPlayerHandler(Player player, Vec3 inVec) {
        if (((ServerPlayer) player).gameMode.isSurvival()) {
            player.getFoodData().addExhaustion(0.5f);
        }
        RagdollLaunchOptions options = RagdollLaunchOptions.builder()
                .autoSeat(true)
                .despawnConditions(List.of(DespawnCondition.afterTicks(20)))
                .lockDismount(false)
                .build();
        RagdollAPI.launch((ServerPlayer) player, inVec.reverse().scale(3), options);
    }
}
