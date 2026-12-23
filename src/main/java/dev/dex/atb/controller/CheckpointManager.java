package dev.dex.atb.controller;

import dev.dex.atb.logging.DexLogger;
import dev.dex.atb.server.HomeManager;
import dev.dex.atb.state.BuildState;

/**
 * Drives the per-layer checkpoint workflow via the DonutSMP home commands (Phase 6 step 1-6).
 * All commands are gated by ServerAdapter, so nothing happens unless automation is armed.
 */
public final class CheckpointManager {
    private CheckpointManager() {
    }

    /** Step 1 & 6: set checkpoint home before/for a layer. */
    public static void beforeLayer(int y) {
        DexLogger.info("Setting checkpoint for layer %d", y);
        BuildState.get().checkpointStatus = "Setting checkpoint (layer " + y + ")";
        HomeManager.ensureCheckpoint(() ->
                BuildState.get().checkpointStatus = "Checkpoint set (layer " + y + ")");
    }

    /** Step 4 & 5: delete checkpoint after a layer is verified complete. */
    public static void afterLayer(int y) {
        DexLogger.info("Deleting checkpoint for layer %d", y);
        BuildState.get().checkpointStatus = "Deleting checkpoint (layer " + y + ")";
        HomeManager.deleteCheckpoint(() ->
                BuildState.get().checkpointStatus = "Checkpoint cleared (layer " + y + ")");
    }
}
