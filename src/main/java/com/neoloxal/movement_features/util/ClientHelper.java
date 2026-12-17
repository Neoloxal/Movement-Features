package com.neoloxal.movement_features.util;

import net.minecraft.client.Minecraft;

public class ClientHelper {
    public static boolean isSingleplayer() {
        return Minecraft.getInstance().isSingleplayer();
    }
}
