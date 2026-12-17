package com.neoloxal.movement_features.client.gui;

import com.neoloxal.movement_features.world.entity.attachment.MFDataAttachments;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.LayeredDraw;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class MovementStateGuiLayer implements LayeredDraw.Layer {
    @Override
    public void render(GuiGraphics guiGraphics, DeltaTracker deltaTracker) {
        guiGraphics.drawString(
                Minecraft.getInstance().font,
                MFDataAttachments.getMovementStateMachine(Minecraft.getInstance().player).name(),
                0, 0,
                0xffffff
        );
    }
}
