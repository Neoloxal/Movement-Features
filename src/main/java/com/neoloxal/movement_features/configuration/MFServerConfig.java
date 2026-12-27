package com.neoloxal.movement_features.configuration;

import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.ModConfigSpec;
import org.apache.commons.lang3.tuple.Pair;

import java.util.function.Supplier;

public class MFServerConfig {
    public static final MFServerConfig CONFIG;
    public static final ModConfigSpec CONFIG_SPEC;

    public final ModConfigSpec.BooleanValue enableStepDown;
    public final ModConfigSpec.BooleanValue enableDoubleJump;
    public final ModConfigSpec.BooleanValue enableMantling;
    public final ModConfigSpec.BooleanValue enableElytraExit;

    // States
    public final ModConfigSpec.BooleanValue enableCrawl;
    public final ModConfigSpec.BooleanValue enableDive;
    public final ModConfigSpec.BooleanValue enableSlide;
    public final ModConfigSpec.BooleanValue enableRoll;
    public final ModConfigSpec.BooleanValue enableBulletTime;
    public final ModConfigSpec.BooleanValue enableDodge;
    
    // Compat
    public final ModConfigSpec.BooleanValue enableBonk;

    // Checks
    private static final Supplier<Boolean> HAS_RAGDOLLS = () -> ModList.get().isLoaded("sable_player_ragdoll");
    
    private MFServerConfig(ModConfigSpec.Builder builder) {
        builder.push("enabled_movements");
        
        enableStepDown = builder.define("enable_step_down", true);
        enableDoubleJump = builder.define("enable_double_jump", true);
        enableMantling = builder.define("enable_mantling", true);
        enableElytraExit = builder.define("enable_elytra_exit", true);

        // States
        enableCrawl = builder.define("enable_crawl", true);
        enableDive = builder.define("enable_dive", true);
        enableSlide = builder.define("enable_slide", true);
        enableRoll = builder.define("enable_roll", true);
        enableBulletTime = builder.define("enable_bullet_time", true);
        enableDodge = builder.define("enable_dodge", true);
        
        builder.pop();
        builder.push("compat.sable_player_ragdoll");
        
        enableBonk = builder.define("enable_bonk", true);
        
        builder.pop();
    }

    static {
        Pair<MFServerConfig, ModConfigSpec> pair =
                new ModConfigSpec.Builder().configure(MFServerConfig::new);

        CONFIG = pair.getLeft();
        CONFIG_SPEC = pair.getRight();
    }
}
