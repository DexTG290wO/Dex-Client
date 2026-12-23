package dev.dex.atb.controller;

import dev.dex.atb.util.ClientThreadDispatcher;
import net.minecraft.client.Minecraft;

/**
 * Toggles sneak during placement so adjacent blocks/entities are not triggered
 * (Phase 4.B: "Sneak placement"). [UNTESTED] Requires an active client player. Minecraft
 * access is dispatched to the client thread when called in background.
 */
public final class SneakPlacement {
    private SneakPlacement() {
    }

    public static void begin() {
        ClientThreadDispatcher.execute(SneakPlacement::beginOnClientThread);
    }

    public static void end() {
        ClientThreadDispatcher.execute(SneakPlacement::endOnClientThread);
    }

    private static void beginOnClientThread() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) mc.player.setShiftKeyDown(true);
    }

    private static void endOnClientThread() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) mc.player.setShiftKeyDown(false);
    }
}
