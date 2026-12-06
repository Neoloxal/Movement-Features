package com.neoloxal.movement_features.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
import java.util.Objects;

@Mixin(Entity.class)
public abstract class EntityMixin {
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

    @Inject(
            method = "collide",
            at = @At("RETURN"),
            cancellable = true
    )
    private void collideMixin(Vec3 vec, CallbackInfoReturnable<Vec3> cir,
                              @Local(ordinal = 0) AABB aabb, @Local(ordinal = 0) List<VoxelShape> list, @Local(ordinal = 1) boolean flag1) {
        if (this.maxUpStep() > 0.0F && this.onGround() && vec.y < 0 && !flag1) {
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
}
