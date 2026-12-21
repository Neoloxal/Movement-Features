package com.neoloxal.movement_features.util;

import com.zigythebird.playeranim.animation.PlayerAnimationController;
import com.zigythebird.playeranimcore.api.firstPerson.FirstPersonConfiguration;
import com.zigythebird.playeranimcore.api.firstPerson.FirstPersonMode;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;

public class ClientHelper {
    public static boolean isSingleplayer() {
        return Minecraft.getInstance().isSingleplayer();
    }

    public static void playAnimation(Player player, ResourceLocation animationId) {
        PlayerAnimationController controller = PlayerMovementStateUtil.getAnimationController(player);
        controller.stop();
        controller.setFirstPersonMode(FirstPersonMode.THIRD_PERSON_MODEL);
        controller.setFirstPersonFollowsCamera(false);
        controller.setFirstPersonConfiguration(new FirstPersonConfiguration()
                .setShowLeftArm(true)
                .setShowRightArm(true));
        controller.triggerAnimation(animationId);
    }
}
