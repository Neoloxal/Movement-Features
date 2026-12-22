package com.neoloxal.movement_features.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.neoloxal.movement_features.MovementFeatures;
import com.neoloxal.movement_features.configuration.MFServerConfig;
import com.neoloxal.movement_features.network.payload.ServerboundBonkPacket;
import com.neoloxal.movement_features.util.ClientHelper;
import com.neoloxal.movement_features.util.DirectionalVelocityHolder;
import com.neoloxal.movement_features.world.entity.attachment.MFDataAttachments;
import com.neoloxal.movement_features.world.entity.movement_state.PlayerMovementStateMachine;
import dev.leo.sableplayerragdoll.api.DespawnCondition;
import dev.leo.sableplayerragdoll.api.RagdollAPI;
import dev.leo.sableplayerragdoll.api.RagdollLaunchOptions;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(Entity.class)
public abstract class EntityMixin {
    @Unique private final ResourceLocation mantleAnimationId = ResourceLocation.fromNamespaceAndPath(MovementFeatures.MODID, "mantle");

    @Shadow public abstract float maxUpStep();

    @Shadow public abstract boolean onGround();

    @Shadow
    protected static List<VoxelShape> collectColliders(@Nullable Entity entity, Level level, List<VoxelShape> collisions, AABB boundingBox) {
        return null;
    }

    @Shadow private Level level;

    @Shadow
    protected static Vec3 collideWithShapes(Vec3 deltaMovement, AABB entityBB, List<VoxelShape> shapes) {
        return null;
    }

    @Shadow
    private boolean onGround;

    @Shadow
    public int invulnerableTime;

    @Inject(method = "collide", at = @At("RETURN"), cancellable = true)
    private void collideMixin(Vec3 vec, CallbackInfoReturnable<Vec3> cir,
                              @Local(ordinal = 1) Vec3 outVec, @Local(ordinal = 0) AABB aabb, @Local(ordinal = 0) List<VoxelShape> list, @Local(ordinal = 0) boolean flag, @Local(ordinal = 1) boolean flag1, @Local(ordinal = 2) boolean flag2) {
        if ((flag || flag2) && cir.getReturnValue().equals(outVec)) {
            if ((Entity) (Object) this instanceof Player player) {
                player.setData(MFDataAttachments.EXTRA_VELOCITY.get(), DirectionalVelocityHolder.NONE);
                if (MFServerConfig.CONFIG.enableBonk.get() && MFDataAttachments.getMovementState(player).canBonk()) {
                    movementFeatures$ragdoll(player, vec);
                }
            }
        }
        if (this.maxUpStep() > 0.0F && this.onGround() && vec.y < 0 && !flag1 && MFServerConfig.CONFIG.enableStepDown.getAsBoolean()) {
            Vec3 movement = cir.getReturnValue();
            AABB aabb1 = aabb.move(movement);

            AABB aabb2 = aabb1.expandTowards(0, -this.maxUpStep(), 0);
            List<VoxelShape> colliders = collectColliders((Entity) (Object) this, this.level, list, aabb2);
            Vec3 collidedPos = collideWithShapes(new Vec3(0, -this.maxUpStep(), 0), aabb1, colliders);

            if (collidedPos != null && !collidedPos.equals(new Vec3(0, -this.maxUpStep(), 0))) {
                cir.setReturnValue(movement.add(collidedPos));
            }
        }
    }

    @ModifyExpressionValue(
            method = "collide",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/Entity;onGround()Z"
            )
    )
    private boolean stepUpMantleMixin(boolean original) {
        if ((Entity) (Object) this instanceof Player player) {
            return player.getData(MFDataAttachments.MANTLING.get()) || original;
        }
        return original;
    }

    @Inject(method = "collide", at = @At(value = "RETURN", ordinal = 0))
    private void mantleAnimationMixin(Vec3 vec, CallbackInfoReturnable<Vec3> cir) {
        if ((Entity) (Object) this instanceof Player player && player.level().isClientSide() && player.getData(MFDataAttachments.MANTLING.get())) {
            player.getFoodData().addExhaustion(0.5f);
            ClientHelper.playAnimation(player, mantleAnimationId);
        }
    }

    @Unique
    private void movementFeatures$ragdoll(Player player, Vec3 inVec) {
        if (!ModList.get().isLoaded("sable_ragdolls")) return;
        RagdollLaunchOptions options = RagdollLaunchOptions.builder()
                .autoSeat(true)
                .despawnConditions(List.of(DespawnCondition.afterTicks(20)))
                .lockDismount(false)
                .build();
        if (player instanceof ServerPlayer serverPlayer) {
            RagdollAPI.launch(serverPlayer, inVec.reverse().scale(3), options);
        } else {
            PacketDistributor.sendToServer(new ServerboundBonkPacket(player.getUUID(), inVec));
        }
        PlayerMovementStateMachine.VANILLA.setAsMovementState(player, player instanceof ServerPlayer);
    }
}
