package com.neoloxal.movement_features.keymapping;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.neoforged.neoforge.common.util.Lazy;
import org.lwjgl.glfw.GLFW;

public class MFKeyMappings {
    private static final KeyMapping CRAWL_KEY_MAPPING = new KeyMapping(
            "key.movement_features.crawl",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_RIGHT_ALT,
            KeyMapping.CATEGORY_MOVEMENT
    );
    public static final Lazy<KeyMapping> CRAWL = Lazy.of(() -> CRAWL_KEY_MAPPING);
    private static final KeyMapping DIVE_KEY_MAPPING = new KeyMapping(
            "key.movement_features.dive",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_R,
            KeyMapping.CATEGORY_MOVEMENT
    );
    public static final Lazy<KeyMapping> DIVE = Lazy.of(() -> DIVE_KEY_MAPPING);
    private static final KeyMapping SLIDE_KEY_MAPPING = new KeyMapping(
            "key.movement_features.slide",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_C,
            KeyMapping.CATEGORY_MOVEMENT
    );
    public static final Lazy<KeyMapping> SLIDE = Lazy.of(() -> SLIDE_KEY_MAPPING);
    private static final KeyMapping DODGE_KEY_MAPPING = new KeyMapping(
            "key.movement_features.dodge",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_LEFT_ALT,
            KeyMapping.CATEGORY_MOVEMENT
    );
    public static final Lazy<KeyMapping> DODGE = Lazy.of(() -> DODGE_KEY_MAPPING);

    public static void register() {}
}
