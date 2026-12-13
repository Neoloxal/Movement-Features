package com.neoloxal.movement_features.keymapping;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.neoforged.neoforge.common.util.Lazy;
import org.lwjgl.glfw.GLFW;

public class MFKeyMappings {
    private static final KeyMapping CRAWL_KEY_MAPPING = new KeyMapping(
            "key.movement_features.crawl",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_C,
            KeyMapping.CATEGORY_GAMEPLAY
    );
    public static final Lazy<KeyMapping> CRAWL = Lazy.of(() -> CRAWL_KEY_MAPPING);

    public static void register() {}
}
