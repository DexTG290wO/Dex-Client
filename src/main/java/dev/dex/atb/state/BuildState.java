package dev.dex.atb.state;

import dev.dex.atb.config.ModConfig;
import dev.dex.atb.config.ConfigManager;

/**
 * Shared, live build state. Written by the Scanner/Controller at runtime and read by
 * both the HUD and the Dashboard. Kept separate from config (which is persisted) so
 * transient runtime progress never gets written to disk.
 */
public final class BuildState {
    public enum Status {
        IDLE, RUNNING, PAUSED, WAITING_MATERIALS, ERROR
    }

    private static final BuildState INSTANCE = new BuildState();

    public static BuildState get() {
        return INSTANCE;
    }

    public volatile Status status = Status.IDLE;
    public volatile int currentLayer = 0;
    public volatile int totalLayers = 0;
    public volatile long blocksPlaced = 0;
    public volatile long blocksRemaining = 0;
    public volatile long missingTotal = 0;
    public volatile String inventoryStatus = "—";
    public volatile String orderStatus = "—";
    public volatile String currentOperation = "—";
    public volatile String checkpointStatus = "—";
    public volatile String lastError = "";

    public void reset() {
        status = Status.IDLE;
        currentLayer = 0;
        totalLayers = 0;
        blocksPlaced = 0;
        blocksRemaining = 0;
        missingTotal = 0;
        inventoryStatus = "—";
        orderStatus = "—";
        currentOperation = "—";
        checkpointStatus = "—";
        lastError = "";
    }

    public double progressFraction() {
        long total = blocksPlaced + blocksRemaining;
        if (total <= 0) return 0.0;
        return Math.max(0.0, Math.min(1.0, (double) blocksPlaced / total));
    }

    /** Helper so modules read the active checkpoint home name consistently. */
    public String checkpointHomeName() {
        ModConfig cfg = ConfigManager.get();
        return cfg.server.enabled && !cfg.server.checkpointHome.isBlank()
                ? cfg.server.checkpointHome
                : cfg.general.checkpointHomeName;
    }
}
