package com.neoloxal.movement_features.client.gui;

import com.neoloxal.movement_features.util.DirectionalVelocityHolder;
import com.neoloxal.movement_features.world.entity.attachment.MFDataAttachments;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.LayeredDraw;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class MovementStateGuiLayer implements LayeredDraw.Layer {
    @Override
    public void render(GuiGraphics guiGraphics, DeltaTracker deltaTracker) {
        Player player = Minecraft.getInstance().player;

        if (!player.getData(MFDataAttachments.SHOW_DEBUG)) return;
        if (Minecraft.getInstance().getDebugOverlay().showDebugScreen()) return;

        guiGraphics.drawString(
                Minecraft.getInstance().font,
                "State: %s".formatted(MFDataAttachments.getMovementStateMachine(player).name()),
                0, 0,
                0xffffff
        );
        guiGraphics.drawString(
                Minecraft.getInstance().font,
                "Ticks in state: %s".formatted(player.getData(MFDataAttachments.STATE_TICKS)),
                0, Minecraft.getInstance().font.lineHeight,
                0xffffff
        );
        guiGraphics.drawString(
                Minecraft.getInstance().font,
                "Slide Buffer: %s".formatted(player.getData(MFDataAttachments.SLIDE_BUFFER)),
                0, Minecraft.getInstance().font.lineHeight * 2,
                0xffffff
        );
        guiGraphics.drawString(
                Minecraft.getInstance().font,
                "Jumps: %s".formatted(player.getData(MFDataAttachments.JUMPS_LEFT)),
                0, Minecraft.getInstance().font.lineHeight * 3,
                0xffffff
        );
        DirectionalVelocityHolder velocityHolder = player.getData(MFDataAttachments.EXTRA_VELOCITY);
        guiGraphics.drawString(
                Minecraft.getInstance().font,
                "EV: vel-%s yaw-%s pitch-%s damping-%s".formatted(velocityHolder.velocity(), velocityHolder.yaw(), velocityHolder.pitch(), velocityHolder.damp()),
                0, Minecraft.getInstance().font.lineHeight * 4,
                0xffffff
        );
        guiGraphics.drawString(
                Minecraft.getInstance().font,
                "Mantling: %s".formatted(player.getData(MFDataAttachments.MANTLING)),
                0, Minecraft.getInstance().font.lineHeight * 5,
                0xffffff
        );
    }
}
