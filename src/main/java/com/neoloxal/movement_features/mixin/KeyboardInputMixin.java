package com.neoloxal.movement_features.mixin;

import com.neoloxal.movement_features.world.entity.movement_state.PlayerMovementRestriction;
import com.neoloxal.movement_features.world.entity.attachment.MFDataAttachments;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.Input;
import net.minecraft.client.player.KeyboardInput;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@OnlyIn(Dist.CLIENT)
@Mixin(KeyboardInput.class)
public abstract class KeyboardInputMixin extends Input {
    @Inject(
            method = "tick",
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/client/player/KeyboardInput;up:Z",
                    opcode = Opcodes.PUTFIELD,
                    shift = At.Shift.AFTER
            )
    )
    private void restrictUp(boolean isSneaking, float sneakingSpeedMultiplier, CallbackInfo ci) {
        this.up = this.up && movementFeatures$getMovementRestrictions().canMoveForwards();
    }

    @Inject(
            method = "tick",
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/client/player/KeyboardInput;down:Z",
                    opcode = Opcodes.PUTFIELD,
                    shift = At.Shift.AFTER
            )
    )
    private void restrictDown(boolean isSneaking, float sneakingSpeedMultiplier, CallbackInfo ci) {
        this.down = this.down && movementFeatures$getMovementRestrictions().canMoveBackwards();
    }

    @Inject(
            method = "tick",
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/client/player/KeyboardInput;right:Z",
                    opcode = Opcodes.PUTFIELD,
                    shift = At.Shift.AFTER
            )
    )
    private void restrictStrafe(boolean isSneaking, float sneakingSpeedMultiplier, CallbackInfo ci) {
        this.left = this.left && movementFeatures$getMovementRestrictions().canStrafe();
        this.right = this.right && movementFeatures$getMovementRestrictions().canStrafe();
    }

    @Inject(
            method = "tick",
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/client/player/KeyboardInput;jumping:Z",
                    opcode = Opcodes.PUTFIELD,
                    shift = At.Shift.AFTER
            )
    )
    private void restrictJump(boolean isSneaking, float sneakingSpeedMultiplier, CallbackInfo ci) {
        this.jumping = this.jumping && movementFeatures$getMovementRestrictions().canJump();
    }

    @Inject(
            method = "tick",
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/client/player/KeyboardInput;shiftKeyDown:Z",
                    opcode = Opcodes.PUTFIELD,
                    shift = At.Shift.AFTER
            )
    )
    private void restrictShift(boolean isSneaking, float sneakingSpeedMultiplier, CallbackInfo ci) {
        this.shiftKeyDown = this.shiftKeyDown && movementFeatures$getMovementRestrictions().canCrouch();
    }

    @Unique
    private PlayerMovementRestriction movementFeatures$getMovementRestrictions() {
        if (Minecraft.getInstance().player != null) {
            return MFDataAttachments.getMovementState(Minecraft.getInstance().player).getMovementRestriction();
        }
        return PlayerMovementRestriction.ALL;
    }
}
