package com.neoloxal.movement_features.mixin;

import com.neoloxal.movement_features.attachment.MFDataAttachments;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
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
}
