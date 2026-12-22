package com.neoloxal.movement_features.client.gui;

import com.neoloxal.movement_features.util.DirectionalVelocityHolder;
import com.neoloxal.movement_features.world.entity.attachment.MFDataAttachments;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.LayeredDraw;
import net.minecraft.network.chat.Component;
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

        renderDebugString(guiGraphics, 0, "State: %s", MFDataAttachments.getMovementStateMachine(player).name());

        renderDebugString(guiGraphics, 1, "Ticks in state: %s", player.getData(MFDataAttachments.STATE_TICKS));

        renderDebugString(guiGraphics, 2, "Slide Buffer: %s", player.getData(MFDataAttachments.SLIDE_BUFFER));

        renderDebugString(guiGraphics, 3, "Jumps: %s", player.getData(MFDataAttachments.JUMPS_LEFT));

        DirectionalVelocityHolder velocityHolder = player.getData(MFDataAttachments.EXTRA_VELOCITY);
        renderDebugString(guiGraphics, 4, "EV: vel-%s yaw-%s pitch-%s damping-%s", velocityHolder.velocity(), velocityHolder.yaw(), velocityHolder.pitch(), velocityHolder.damp());

        renderDebugString(guiGraphics, 5, "Mantling: %s", player.getData(MFDataAttachments.MANTLING));

        double speed = player.getDeltaMovement().horizontalDistance();
        renderDebugString(guiGraphics, 6, "Speed: %s", speed);

        float speedProgress = (float) Math.min(1.1, Math.max(0, speed - 0.6) / 1.1);
        renderDebugString(guiGraphics, 7, "Speed Progress: %s", speedProgress);
    }

    private void renderDebugString(GuiGraphics guiGraphics, int id, String text, Object... values) {
        guiGraphics.drawStringWithBackdrop(
                Minecraft.getInstance().font,
                Component.literal(text.formatted(values)),
                0, Minecraft.getInstance().font.lineHeight * id,
                1, 0xffffff
        );
    }
}
