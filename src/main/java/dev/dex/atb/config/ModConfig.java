package dev.dex.atb.config;

import dev.dex.atb.DexAtb;
import dev.dex.atb.logging.DexLogger;

/**
 * Root configuration object for Dex ATB. Aggregates every sub-config so the whole
 * settings tree is persisted as a single JSON document.
 *
 * <p>Call {@link #sanitize()} after load to enforce hard business limits
 * (e.g. the DonutSMP 500,000 budget cap) regardless of what a hand-edited file says.</p>
 */
public class ModConfig {
    public BuildScannerConfig scanner = new BuildScannerConfig();
    public BuildControllerConfig controller = new BuildControllerConfig();
    public MaterialConfig material = new MaterialConfig();
    public HudConfig hud = new HudConfig();
    public GeneralConfig general = new GeneralConfig();
    public ServerConfig server = new ServerConfig();

    public ModConfig() {
    }

    /** Enforce invariant limits. Returns true if any value was corrected. */
    public boolean sanitize() {
        boolean changed = false;

        // Gson can explicitly write null for a missing/null sub-config. Restore safe defaults
        // instead of allowing a corrupt file to crash every runtime caller.
        if (scanner == null) { scanner = new BuildScannerConfig(); changed = true; }
        if (controller == null) { controller = new BuildControllerConfig(); changed = true; }
        if (material == null) { material = new MaterialConfig(); changed = true; }
        if (hud == null) { hud = new HudConfig(); changed = true; }
        if (general == null) { general = new GeneralConfig(); changed = true; }
        if (server == null) { server = new ServerConfig(); changed = true; }

        // DonutSMP purchasing hard limits (Phase 6).
        if (material.maxBudget > 500_000) {
            DexLogger.warn("material.maxBudget clamped to 500000 (hard cap).");
            material.maxBudget = 500_000;
            changed = true;
        }
        if (material.maxBudget < 0) {
            material.maxBudget = 0;
            changed = true;
        }
        if (material.maxListingThreshold > 1_000_000) {
            DexLogger.warn("material.maxListingThreshold clamped to 1000000 (hard cap).");
            material.maxListingThreshold = 1_000_000;
            changed = true;
        }
        if (material.maxListingThreshold < 0) {
            material.maxListingThreshold = 0;
            changed = true;
        }

        // Scan interval sanity (1 tick .. 1 minute).
        if (scanner.scanIntervalTicks < 1) {
            scanner.scanIntervalTicks = 1;
            changed = true;
        } else if (scanner.scanIntervalTicks > 1200) {
            scanner.scanIntervalTicks = 1200;
            changed = true;
        }

        // HUD scale / transparency bounds.
        if (hud.scale < 0.5) { hud.scale = 0.5; changed = true; }
        else if (hud.scale > 3.0) { hud.scale = 3.0; changed = true; }
        if (hud.transparency < 0.2) { hud.transparency = 0.2; changed = true; }
        else if (hud.transparency > 1.0) { hud.transparency = 1.0; changed = true; }

        // GUI animation bounds.
        if (general.guiAnimationMs < 0) general.guiAnimationMs = 0;
        else if (general.guiAnimationMs > 1000) general.guiAnimationMs = 1000;

        if (controller.reachRadius < 1) { controller.reachRadius = 1; changed = true; }
        else if (controller.reachRadius > 12) { controller.reachRadius = 12; changed = true; }
        if (controller.placeIntervalTicks < 1) { controller.placeIntervalTicks = 1; changed = true; }
        if (controller.maxRetries < 1) { controller.maxRetries = 1; changed = true; }
        else if (controller.maxRetries > 10) { controller.maxRetries = 10; changed = true; }
        if (scanner.auctionScanDepth < 1) { scanner.auctionScanDepth = 1; changed = true; }
        else if (scanner.auctionScanDepth > 100) { scanner.auctionScanDepth = 100; changed = true; }
        if (server.commandCooldownMs < 0) { server.commandCooldownMs = 0; changed = true; }
        if (server.maxRetries < 1) { server.maxRetries = 1; changed = true; }
        else if (server.maxRetries > 10) { server.maxRetries = 10; changed = true; }

        if (general.checkpointHomeName == null || general.checkpointHomeName.isBlank()) {
            general.checkpointHomeName = "ab_checkpoint";
            changed = true;
        }
        if (server.checkpointHome == null || server.checkpointHome.isBlank()) {
            server.checkpointHome = general.checkpointHomeName;
            changed = true;
        }
        if (server.orderTemplate == null) {
            server.orderTemplate = "";
            changed = true;
        }
        if (server.buyTemplate == null) {
            server.buyTemplate = "";
            changed = true;
        }

        // Per-purchase confirmation cannot be disabled by a corrupt/hand-edited file.
        if (!material.requireConfirmation) {
            material.requireConfirmation = true;
            changed = true;
        }

        // Server automation can never be auto-enabled by a corrupt file.
        if (server.enabled && !server.rulesConfirmed) {
            DexLogger.warn("Server automation disabled: rulesConfirmed=false. Gated by compliance policy.");
            server.enabled = false;
            changed = true;
        }

        return changed;
    }

    /** Convenience tint helper so config-driven UI matches the palette. */
    public int accentColor() {
        return DexAtb.COLOR_ACCENT;
    }
}
