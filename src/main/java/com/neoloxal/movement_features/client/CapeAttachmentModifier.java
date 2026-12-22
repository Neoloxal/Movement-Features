package com.neoloxal.movement_features.client;

import com.zigythebird.playeranimcore.animation.layered.modifier.AbstractModifier;
import com.zigythebird.playeranimcore.bones.PlayerAnimBone;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;

@OnlyIn(Dist.CLIENT)
public class CapeAttachmentModifier extends AbstractModifier {
    @Override
    public PlayerAnimBone get3DTransform(@NotNull PlayerAnimBone bone) {
        PlayerAnimBone superBone = super.get3DTransform(bone);
        if (bone.getName().equals("cape")) {
            PlayerAnimBone torso = getController().getBone("torso");
            if (torso != null) {
                bone.copyOtherBone(torso);
                return bone;
            }
        }
        return superBone;
    }
}
