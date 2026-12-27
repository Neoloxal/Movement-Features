package com.neoloxal.movement_features.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.neoloxal.movement_features.configuration.MFServerConfig;
import com.neoloxal.movement_features.util.DirectionalVelocityHolder;
import com.neoloxal.movement_features.world.entity.attachment.MFDataAttachments;
import com.neoloxal.movement_features.world.entity.movement_state.PlayerMovementStateMachine;
import com.neoloxal.movement_features.world.entity.movement_state.state.BulletTimeMovementState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin extends Entity {
    @Shadow
    public abstract ItemStack getItemBySlot(EquipmentSlot slot);

    public LivingEntityMixin(EntityType<?> entityType, Level level) {
        super(entityType, level);
    }

    @ModifyExpressionValue(
            method = "aiStep",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/LivingEntity;onGround()Z",
                    ordinal = 3
            )
    )
    private boolean aiStepMixin(boolean original) {
        if (MFServerConfig.CONFIG.enableDoubleJump.getAsBoolean()) {
            return this.getData(MFDataAttachments.JUMPS_LEFT) > 0 && (!getItemBySlot(EquipmentSlot.CHEST).is(Items.ELYTRA) || original);
        }
        return original;
    }

    @ModifyReturnValue(method = "getDefaultGravity", at = @At("RETURN"))
    private double getDefaultGravityMixin(double original) {
        if (BulletTimeMovementState.isSinglePlayer(level())) return original;
        if (MFDataAttachments.getMovementStateMachine((LivingEntity) (Object) this) == PlayerMovementStateMachine.BULLET_TIME) {
            return original * Math.pow(((BulletTimeMovementState) PlayerMovementStateMachine.BULLET_TIME.getMovementState()).timeScale, 2);
        }
        return original;
    }

    @ModifyReturnValue(method = "getFlyingSpeed", at = @At("RETURN"))
    private float getFlyingSpeedMixin(float original) {
        if (BulletTimeMovementState.isSinglePlayer(level())) return original;
        if (MFDataAttachments.getMovementStateMachine((LivingEntity) (Object) this) == PlayerMovementStateMachine.BULLET_TIME) {
            return (float) (original * Math.pow(((BulletTimeMovementState) PlayerMovementStateMachine.BULLET_TIME.getMovementState()).timeScale, 2));
        }
        return original;
    }

    @ModifyVariable(method = "travel", at = @At("STORE"), ordinal = 1)
    private float lowerHorizontalDrag(float original) {
        if (BulletTimeMovementState.isSinglePlayer(level())) return original;
        if (MFDataAttachments.getMovementStateMachine((LivingEntity) (Object) this) == PlayerMovementStateMachine.BULLET_TIME) {
            return (float) (Math.pow(original, ((BulletTimeMovementState) PlayerMovementStateMachine.BULLET_TIME.getMovementState()).timeScale));
        }
        return original;
    }

    @ModifyExpressionValue(
            method = "travel",
            at = @At(
                    value = "CONSTANT",
                    args = "doubleValue=0.9800000190734863",
                    ordinal = 1
            )
    )
    private double lowerVerticalDrag(double original) {
        if (BulletTimeMovementState.isSinglePlayer(level())) return original;
        if (MFDataAttachments.getMovementStateMachine((LivingEntity) (Object) this) == PlayerMovementStateMachine.BULLET_TIME) {
            return Math.pow(original, ((BulletTimeMovementState) PlayerMovementStateMachine.BULLET_TIME.getMovementState()).timeScale);
        }
        return original;
    }

    @Inject(method = "travel", at = @At("RETURN"))
    private void addExtraVelocity(Vec3 travelVector, CallbackInfo ci) {
        DirectionalVelocityHolder velocityHolder = getData(MFDataAttachments.EXTRA_VELOCITY.get());
        setDeltaMovement(getDeltaMovement().add(velocityHolder.getVec3()));
    }

    @ModifyReturnValue(method = "maxUpStep", at = @At("RETURN"))
    private float maxUpStepMixin(float original) {
        return getData(MFDataAttachments.MANTLING.get()) ? original + 2 : original;
    }
}
