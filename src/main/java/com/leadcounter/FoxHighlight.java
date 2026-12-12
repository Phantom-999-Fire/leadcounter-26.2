package com.leadcounter;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.fox.Fox;

/**
 * Hebt Fuechse ohne Gegenstand im Maul hervor. Der Umriss (Glow) wird vom Client gezeichnet
 * und ist durch Waende sichtbar. Der Mixin in EntityMixin fragt hier pro Frame nach.
 */
public final class FoxHighlight {

    private FoxHighlight() {
    }

    public static boolean shouldHighlight(Entity entity) {
        LeadCounterConfig cfg = LeadCounterClient.CONFIG;
        if (!cfg.foxHighlightEnabled) return false;
        if (!(entity instanceof Fox fox)) return false;
        if (fox.level() == null || !fox.level().isClientSide()) return false;
        return fox.getMainHandItem().isEmpty();
    }

    /** Highlight-Farbe (RGB), mit der Intensitaet abgedunkelt. */
    public static int color() {
        LeadCounterConfig cfg = LeadCounterClient.CONFIG;
        int i = cfg.foxHighlightIntensity;
        int c = cfg.foxHighlightColor;
        int r = ((c >> 16) & 0xFF) * i / 100;
        int g = ((c >> 8) & 0xFF) * i / 100;
        int b = (c & 0xFF) * i / 100;
        return (r << 16) | (g << 8) | b;
    }
}
