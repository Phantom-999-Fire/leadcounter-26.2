package com.leadcounter;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class LeadCounterConfigScreen extends Screen {

    private static final int[] TEXT_COLORS = {0xFFFFFF, 0xFFD700, 0xC4CAD3, 0x55FF55, 0x55FFFF, 0xFF5555};
    private static final int[] HIGHLIGHT_COLORS = {0x55FFFF, 0xFF55FF, 0x55FF55, 0xFFAA00, 0xFF5555, 0xFFFFFF};
    private static final int ROW_H = 24;

    private record LabelEntry(String label, int y, Supplier<String> value) {
    }

    private final Screen parent;
    private final LeadCounterConfig cfg = LeadCounterClient.CONFIG;
    private final List<LabelEntry> labels = new ArrayList<>();

    public LeadCounterConfigScreen(Screen parent) {
        super(Component.literal("Lead Counter"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        labels.clear();
        int y = 40;

        cycle("Show counter", y, () -> onOff(cfg.enabled), () -> cfg.enabled = !cfg.enabled);
        y += ROW_H;
        cycle("Hide at 0 leads", y, () -> onOff(cfg.hideWhenZero), () -> cfg.hideWhenZero = !cfg.hideWhenZero);
        y += ROW_H;
        cycle("Position", y, () -> cfg.anchor.name(), () -> cfg.anchor = cfg.anchor.next());
        y += ROW_H;
        stepper("Offset X", y, () -> String.valueOf(cfg.offsetX),
                () -> cfg.offsetX = LeadCounterConfig.clamp(cfg.offsetX - 2, -500, 500),
                () -> cfg.offsetX = LeadCounterConfig.clamp(cfg.offsetX + 2, -500, 500));
        y += ROW_H;
        stepper("Offset Y", y, () -> String.valueOf(cfg.offsetY),
                () -> cfg.offsetY = LeadCounterConfig.clamp(cfg.offsetY - 2, -500, 500),
                () -> cfg.offsetY = LeadCounterConfig.clamp(cfg.offsetY + 2, -500, 500));
        y += ROW_H;
        cycle("Text color", y, () -> hex(cfg.textColor), () -> cfg.textColor = nextColor(TEXT_COLORS, cfg.textColor));
        y += ROW_H;
        stepper("Text opacity", y, () -> cfg.textOpacity + "%",
                () -> cfg.textOpacity = LeadCounterConfig.clamp(cfg.textOpacity - 10, 5, 100),
                () -> cfg.textOpacity = LeadCounterConfig.clamp(cfg.textOpacity + 10, 5, 100));
        y += ROW_H;
        stepper("Size", y, () -> cfg.scale + "%",
                () -> cfg.scale = LeadCounterConfig.clamp(cfg.scale - 10, 50, 200),
                () -> cfg.scale = LeadCounterConfig.clamp(cfg.scale + 10, 50, 200));
        y += ROW_H;
        stepper("Background", y, () -> cfg.backgroundOpacity + "%",
                () -> cfg.backgroundOpacity = LeadCounterConfig.clamp(cfg.backgroundOpacity - 10, 0, 100),
                () -> cfg.backgroundOpacity = LeadCounterConfig.clamp(cfg.backgroundOpacity + 10, 0, 100));
        y += ROW_H;

        cycle("Highlight foxes w/o items", y, () -> onOff(cfg.foxHighlightEnabled),
                () -> cfg.foxHighlightEnabled = !cfg.foxHighlightEnabled);
        y += ROW_H;
        cycle("Highlight color", y, () -> hex(cfg.foxHighlightColor),
                () -> cfg.foxHighlightColor = nextColor(HIGHLIGHT_COLORS, cfg.foxHighlightColor));
        y += ROW_H;
        stepper("Highlight intensity", y, () -> cfg.foxHighlightIntensity + "%",
                () -> cfg.foxHighlightIntensity = LeadCounterConfig.clamp(cfg.foxHighlightIntensity - 10, 20, 100),
                () -> cfg.foxHighlightIntensity = LeadCounterConfig.clamp(cfg.foxHighlightIntensity + 10, 20, 100));

        addRenderableWidget(Button.builder(Component.literal("Done"), b -> onClose())
                .bounds(width / 2 - 75, height - 36, 150, 20).build());
    }

    private static String onOff(boolean v) {
        return v ? "On" : "Off";
    }

    private static String hex(int rgb) {
        return String.format("#%06X", rgb);
    }

    private static int nextColor(int[] palette, int current) {
        int idx = 0;
        for (int i = 0; i < palette.length; i++) {
            if (palette[i] == current) idx = i;
        }
        return palette[(idx + 1) % palette.length];
    }

    private void cycle(String label, int y, Supplier<String> value, Runnable press) {
        int cx = width / 2;
        addRenderableWidget(Button.builder(Component.literal(value.get()), b -> {
            press.run();
            b.setMessage(Component.literal(value.get()));
        }).bounds(cx - 20, y, 120, 20).build());
        labels.add(new LabelEntry(label, y, null));
    }

    private void stepper(String label, int y, Supplier<String> value, Runnable dec, Runnable inc) {
        int cx = width / 2;
        addRenderableWidget(Button.builder(Component.literal("-"), b -> dec.run())
                .bounds(cx - 20, y, 20, 20).build());
        addRenderableWidget(Button.builder(Component.literal("+"), b -> inc.run())
                .bounds(cx + 80, y, 20, 20).build());
        labels.add(new LabelEntry(label, y, value));
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        int cx = width / 2;
        graphics.text(font, title, cx - font.width(title) / 2, 14, 0xFFFFFFFF, true);
        for (LabelEntry e : labels) {
            graphics.text(font, e.label(), cx - 160, e.y() + 6, 0xFFAAAAAA, true);
            if (e.value() != null) {
                String v = e.value().get();
                graphics.text(font, v, cx + 50 - font.width(v) / 2, e.y() + 6, 0xFFFFFFFF, true);
            }
        }
    }

    @Override
    public void onClose() {
        cfg.sanitize();
        cfg.save();
        Minecraft.getInstance().setScreen(parent);
    }
}
