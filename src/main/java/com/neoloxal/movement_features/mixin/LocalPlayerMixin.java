package com.neoloxal.movement_features.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.mojang.authlib.GameProfile;
import com.neoloxal.movement_features.world.entity.movement_state.PlayerMovementRestriction;
import com.neoloxal.movement_features.world.entity.attachment.MFDataAttachments;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@OnlyIn(Dist.CLIENT)
@Mixin(LocalPlayer.class)
public abstract class LocalPlayerMixin extends AbstractClientPlayer {
    public LocalPlayerMixin(ClientLevel clientLevel, GameProfile gameProfile) {
        super(clientLevel, gameProfile);
    }

    @ModifyReturnValue(
            method = "canStartSprinting",
            at = @At("RETURN")
    )
    private boolean restrictSprint(boolean original) {
        return original && movementFeatures$getMovementRestrictions().canSprint();
    }

    @Unique
    private PlayerMovementRestriction movementFeatures$getMovementRestrictions() {
        if (Minecraft.getInstance().player != null) {
            return MFDataAttachments.getMovementState((LivingEntity) (Object) this).getMovementRestriction();
        }
        return PlayerMovementRestriction.ALL;
    }
}
