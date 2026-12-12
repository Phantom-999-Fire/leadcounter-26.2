package com.leadcounter;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;

public class LeadCounterClient implements ClientModInitializer {

    public static final LeadCounterConfig CONFIG = LeadCounterConfig.load();

    private static volatile int leadCount = 0;

    public static int getLeadCount() {
        return leadCount;
    }

    @Override
    public void onInitializeClient() {
        // Jeder Tick wird der Stand aus den geladenen Entities neu berechnet, nichts wird mitgezaehlt.
        ClientTickEvents.END_CLIENT_TICK.register(client -> leadCount = countLeads(client));
        HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT,
                Identifier.fromNamespaceAndPath("leadcounter", "lead_counter"),
                LeadCounterHud::extract);
    }

    /** Zaehlt alle geladenen Mobs, deren Leine beim lokalen Spieler haengt. */
    static int countLeads(Minecraft client) {
        if (!CONFIG.enabled || client.level == null || client.player == null) return 0;
        int n = 0;
        for (Entity entity : client.level.entitiesForRendering()) {
            if (entity instanceof Mob mob && mob.getLeashHolder() == client.player) {
                n++;
            }
        }
        return n;
    }
}
