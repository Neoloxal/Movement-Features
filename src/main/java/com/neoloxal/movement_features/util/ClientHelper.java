package com.neoloxal.movement_features.util;

import com.neoloxal.movement_features.MovementFeatures;
import com.neoloxal.movement_features.MovementFeaturesClient;
import com.neoloxal.movement_features.world.entity.movement_state.ClientPlayerMovementStateMachine;
import com.neoloxal.movement_features.world.entity.movement_state.PlayerMovementStateMachine;
import com.zigythebird.playeranim.animation.PlayerAnimationController;
import com.zigythebird.playeranim.api.PlayerAnimationAccess;
import com.zigythebird.playeranimcore.api.firstPerson.FirstPersonConfiguration;
import com.zigythebird.playeranimcore.api.firstPerson.FirstPersonMode;
import foundry.veil.api.client.render.VeilRenderSystem;
import foundry.veil.api.client.render.shader.uniform.ShaderUniformAccess;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.neoforged.fml.ModList;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

public class ClientHelper {
    private static final Map<PlayerMovementStateMachine, ClientPlayerMovementStateMachine> stateMachineMap = new HashMap<>();

    public static boolean isSingleplayer() {
        return Minecraft.getInstance().isSingleplayer();
    }

    public static void playAnimation(Player player, ResourceLocation animationId) {
        PlayerAnimationController controller = getAnimationController(player);
        controller.stop();
        controller.setFirstPersonMode(FirstPersonMode.THIRD_PERSON_MODEL);
        controller.setFirstPersonFollowsCamera(false);
        controller.setFirstPersonConfiguration(new FirstPersonConfiguration()
                .setShowLeftArm(true)
                .setShowRightArm(true));
        controller.triggerAnimation(animationId);
    }

    public static PlayerAnimationController getAnimationController(Player player) {
        return (PlayerAnimationController) PlayerAnimationAccess.getPlayerAnimationLayer(
                (AbstractClientPlayer) player, MovementFeaturesClient.ANIMATION_LAYER_ID
        );
    }

    public static ClientPlayerMovementStateMachine getClientStateMachine(PlayerMovementStateMachine stateMachine) {
        return stateMachineMap.getOrDefault(stateMachine, ClientPlayerMovementStateMachine.VANILLA);
    }

    public static void registerClientStateMachine(PlayerMovementStateMachine stateMachine, ClientPlayerMovementStateMachine clientStateMachine) {
        stateMachineMap.put(stateMachine, clientStateMachine);
    }

    public static class Veil {
        public static void addPostProcess(ResourceLocation pipeline) {
            if (ModList.get().isLoaded("veil")) {
                VeilRenderSystem.renderer().getPostProcessingManager().add(pipeline);
            }
        }

        public static void removePostProcess(ResourceLocation pipeline) {
            if (ModList.get().isLoaded("veil")) {
                VeilRenderSystem.renderer().getPostProcessingManager().remove(pipeline);
            }
        }

        public static void setUniform(ResourceLocation pipeline, String uniform, Consumer<ShaderUniformAccess> consumer) {
            if (ModList.get().isLoaded("veil")) {
                consumer.accept(VeilRenderSystem.renderer().getPostProcessingManager().getPipeline(pipeline).getUniform(uniform));
            }
        }

        public static class ShaderLocations {
            public static final ResourceLocation SPEED_SHADER = ResourceLocation.fromNamespaceAndPath(MovementFeatures.MODID, "speed_lines");
            public static final ResourceLocation SEPIA_SHADER = ResourceLocation.fromNamespaceAndPath(MovementFeatures.MODID, "sepia");
        }
    }
}
