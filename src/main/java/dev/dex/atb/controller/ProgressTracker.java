package dev.dex.atb.controller;

import dev.dex.atb.scanner.LayerPlanner;
import dev.dex.atb.state.BuildState;

/**
 * Tracks per-layer and overall progress and pushes it to {@link BuildState} for the HUD
 * and dashboard. Pure orchestration; no Minecraft access.
 */
public final class ProgressTracker {
    private ProgressTracker() {
    }

    public static void init(List<LayerPlanner.Layer> layers) {
        BuildState s = BuildState.get();
        s.reset();
        s.totalLayers = layers.size();
        long total = 0;
        for (LayerPlanner.Layer l : layers) total += l.blocks().size();
        s.blocksRemaining = total;
        s.blocksPlaced = 0;
    }

    public static void layerStarted(int y) {
        BuildState.get().currentLayer = y;
        BuildState.get().status = BuildState.Status.RUNNING;
        BuildState.get().currentOperation = "Building layer " + y;
    }

    public static void blockPlaced() {
        BuildState s = BuildState.get();
        s.blocksPlaced++;
        if (s.blocksRemaining > 0) s.blocksRemaining--;
    }

    public static void layerDone(int y) {
        BuildState.get().checkpointStatus = "Layer " + y + " complete";
    }

    public static void waitForMaterials() {
        BuildState s = BuildState.get();
        s.status = BuildState.Status.WAITING_MATERIALS;
        s.currentOperation = "Waiting for materials";
    }

    public static void error(String msg) {
        BuildState s = BuildState.get();
        s.status = BuildState.Status.ERROR;
        s.lastError = msg;
    }
}
