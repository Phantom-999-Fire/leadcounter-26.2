package com.leadcounter;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public final class LeadCounterHud {

    private static final int MARGIN = 4;

    private LeadCounterHud() {
    }

    static void extract(GuiGraphicsExtractor graphics, DeltaTracker tracker) {
        LeadCounterConfig cfg = LeadCounterClient.CONFIG;
        Minecraft client = Minecraft.getInstance();
        if (!cfg.enabled || client.options.hideGui || client.player == null) return;

        int count = LeadCounterClient.getLeadCount();
        if (count == 0 && cfg.hideWhenZero) return;

        String text = "Leads: " + count;
        Font font = client.font;
        float s = cfg.scale / 100f;
        int w = Math.round(font.width(text) * s);
        int h = Math.round(font.lineHeight * s);

        int[] p = place(cfg.anchor, graphics.guiWidth(), graphics.guiHeight(), w, h, cfg.offsetX, cfg.offsetY);
        int x = p[0];
        int y = p[1];

        if (cfg.backgroundOpacity > 0) {
            graphics.fill(x - 2, y - 2, x + w + 2, y + h + 2, alpha(cfg.backgroundOpacity) << 24);
        }

        // Ab 1.21.6 braucht Text ARGB (Alpha im oberen Byte), sonst ist er unsichtbar.
        int color = (alpha(cfg.textOpacity) << 24) | cfg.textColor;
            var matrices = graphics.pose();
        matrices.pushMatrix();
        matrices.translate(x, y);
        matrices.scale(s, s);
        graphics.text(font, text, 0, 0, color, false);
        matrices.popMatrix();
    }

    static int[] place(LeadCounterConfig.Anchor anchor, int sw, int sh, int w, int h, int offX, int offY) {
        String n = anchor.name();
        int x = n.endsWith("LEFT") ? MARGIN : n.endsWith("RIGHT") ? sw - w - MARGIN : (sw - w) / 2;
        int y = n.startsWith("TOP") ? MARGIN : n.startsWith("BOTTOM") ? sh - h - MARGIN : (sh - h) / 2;
        x = Math.max(0, Math.min(sw - w, x + offX));
        y = Math.max(0, Math.min(sh - h, y + offY));
        return new int[]{x, y};
    }

    static int alpha(int percent) {
        return Math.round(percent * 255f / 100f);
    }
}
