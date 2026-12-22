package com.neoloxal.movement_features.configuration;

import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.ModConfigSpec;
import org.apache.commons.lang3.tuple.Pair;

import java.util.function.Supplier;

public class MFClientConfig {
    public static final MFClientConfig CONFIG;
    public static final ModConfigSpec CONFIG_SPEC;

    public final ModConfigSpec.BooleanValue enableRollCamera;

    public final ModConfigSpec.BooleanValue enableSpeedShader;
    public final ModConfigSpec.BooleanValue enableSepiaShader;

    // Checks
    private static final Supplier<Boolean> HAS_VEIL = () -> ModList.get().isLoaded("veil");

    private MFClientConfig(ModConfigSpec.Builder builder) {
        builder.push("effects");

        enableRollCamera = builder.define("enable_roll_camera", true);

        builder.push("compat.veil");
        
        enableSpeedShader = builder.define("enable_speed_shader", true);
        enableSepiaShader = builder.define("enable_sepia_shader", true);
        
        builder.pop();
    }

    static {
        Pair<MFClientConfig, ModConfigSpec> pair =
                new ModConfigSpec.Builder().configure(MFClientConfig::new);

        CONFIG = pair.getLeft();
        CONFIG_SPEC = pair.getRight();
    }
}
