package com.neoloxal.movement_features.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.neoloxal.movement_features.world.entity.attachment.MFDataAttachments;
import com.neoloxal.movement_features.world.entity.PlayerMovementState;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Player.class)
public abstract class PlayerMixin extends LivingEntity {
    @Shadow public abstract void displayClientMessage(Component chatComponent, boolean actionBar);

    protected PlayerMixin(EntityType<? extends LivingEntity> entityType, Level level) {
        super(entityType, level);
    }
    @Inject(
            method = "jumpFromGround",
            at = @At("HEAD")
    )
    private void jumpFromGroundMixin(CallbackInfo ci) {
        if (this.level().isClientSide()) {
            this.setData(MFDataAttachments.JUMPS_LEFT, this.getData(MFDataAttachments.JUMPS_LEFT) - 1);
        }
    }

    @ModifyReturnValue(
            method = "getDefaultDimensions",
            at = @At("RETURN")
    )
    private EntityDimensions getDefaultDimensionsMixin(EntityDimensions defaultDimensions) {
        if (!hasData(MFDataAttachments.MOVEMENT_STATE.get())) return defaultDimensions;

        PlayerMovementState playerMovementState = getData(MFDataAttachments.MOVEMENT_STATE.get());
        if (playerMovementState == PlayerMovementState.VANILLA) return defaultDimensions;
        if (playerMovementState.getEntityDimensions() != null) return playerMovementState.getEntityDimensions();
        return defaultDimensions;
    }

    @Inject(
            method = "updatePlayerPose",
            at = @At("TAIL")
    )
    private void updatePlayerPoseMixin(CallbackInfo ci) {
        if (hasData(MFDataAttachments.MOVEMENT_STATE.get())) {
            PlayerMovementState movementState = getData(MFDataAttachments.MOVEMENT_STATE.get());
            if (movementState == PlayerMovementState.CRAWL) {
                setPose(Pose.SWIMMING);
            }
        }
    }
}
