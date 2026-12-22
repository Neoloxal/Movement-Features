package com.neoloxal.movement_features.compat;

import foundry.veil.api.client.render.VeilRenderSystem;
import foundry.veil.api.client.render.shader.uniform.ShaderUniformAccess;
import net.minecraft.resources.ResourceLocation;

import java.util.function.Consumer;

public class VeilUtil {
    protected static void addPostProcess(ResourceLocation pipeline) {
        VeilRenderSystem.renderer().getPostProcessingManager().add(pipeline);
    }

    protected static void removePostProcess(ResourceLocation pipeline) {
        VeilRenderSystem.renderer().getPostProcessingManager().remove(pipeline);
    }

    public static void setUniform(ResourceLocation pipeline, String uniform, Consumer<ShaderUniformAccess> consumer) {
        consumer.accept(VeilRenderSystem.renderer().getPostProcessingManager().getPipeline(pipeline).getUniform(uniform));
    }
}
