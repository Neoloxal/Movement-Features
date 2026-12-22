package com.neoloxal.movement_features.compat;

import com.neoloxal.movement_features.MovementFeatures;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.fml.ModList;

public class VeilSafeUtil {
    public static void addPostProcess(ResourceLocation pipeline) {
        if (ModList.get().isLoaded("veil")) {
            VeilUtil.addPostProcess(pipeline);
        }
    }

    public static void removePostProcess(ResourceLocation pipeline) {
        if (ModList.get().isLoaded("veil")) {
            VeilUtil.removePostProcess(pipeline);
        }
    }

    public static void setUniformFloat(ResourceLocation pipeline, String uniform, float value) {
        if (ModList.get().isLoaded("veil")) {
            VeilUtil.setUniform(pipeline, uniform, uniformAccess -> uniformAccess.setFloat(value));
        }
    }

    public static class ShaderLocations {
        public static final ResourceLocation SPEED_SHADER = ResourceLocation.fromNamespaceAndPath(MovementFeatures.MODID, "speed_lines");
        public static final ResourceLocation SEPIA_SHADER = ResourceLocation.fromNamespaceAndPath(MovementFeatures.MODID, "sepia");
    }
}
