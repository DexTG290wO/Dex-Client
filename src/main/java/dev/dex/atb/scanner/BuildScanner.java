package dev.dex.atb.scanner;

import dev.dex.atb.config.ConfigManager;
import dev.dex.atb.logging.DexLogger;
import dev.dex.atb.state.BuildState;
import dev.dex.atb.util.ThreadPools;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Build Scanner runtime (Phase 4.A). Loads a Litematica schematic, keeps the decoded model,
 * and runs periodic scans (inventory -> missing materials) off the render thread.
 *
 * File parsing and pure material logic run on the scan pool. Minecraft inventory access is
 * dispatched to the client thread by {@link InventoryScanner}; auction commands remain gated
 * by {@link dev.dex.atb.server.ServerAdapter}.
 */
public final class BuildScanner {
    private static final BuildScanner INSTANCE = new BuildScanner();

    public static BuildScanner getInstance() {
        return INSTANCE;
    }

    private volatile Schematic schematic;
    private ScheduledFuture<?> scanFuture;
    private final AtomicBoolean scanInProgress = new AtomicBoolean();
    private final AtomicLong loadGeneration = new AtomicLong();

    private BuildScanner() {
    }

    public Schematic getSchematic() {
        return schematic;
    }

    public boolean isLoaded() {
        Schematic current = schematic;
        return current != null && !current.blocks.isEmpty();
    }

    /** Start an asynchronous load; stale loads are discarded if another file is requested. */
    public void loadSchematic(String path) {
        if (path == null || path.isBlank()) {
            DexLogger.warn("loadSchematic: empty path.");
            return;
        }
        long generation = loadGeneration.incrementAndGet();
        schematic = null;
        BuildState state = BuildState.get();
        state.totalLayers = 0;
        state.currentOperation = "Loading schematic";
        state.lastError = "";
        try {
            ThreadPools.scanPool().execute(() -> loadSchematicAsync(path, generation));
        } catch (RuntimeException e) {
            state.lastError = "schematic load rejected: " + e.getMessage();
            DexLogger.error("Could not schedule schematic load", e);
        }
    }

    private void loadSchematicAsync(String path, long generation) {
        try {
            Schematic loaded = LitematicaParser.parse(Path.of(path));
            if (generation != loadGeneration.get()) {
                DexLogger.info("Discarded stale schematic load: %s", path);
                return;
            }
            schematic = loaded;
            DexLogger.info("Schematic loaded: %d blocks.", loaded.blocks.size());
            BuildState.get().totalLayers = loaded.layerCount();
            runScanNow();
        } catch (Exception e) {
            if (generation != loadGeneration.get()) return;
            schematic = null;
            BuildState.get().lastError = "schematic load failed: " + e.getMessage();
            DexLogger.error("Failed to load schematic: " + path, e);
        }
    }

    public synchronized void start() {
        if (scanFuture != null) return;
        var cfg = ConfigManager.get().scanner;
        cfg.enabled = true;
        long periodMs = Math.max(50, (long) cfg.scanIntervalTicks * 50);
        scanFuture = ThreadPools.scheduler().scheduleAtFixedRate(this::runScanNow, 1000, periodMs, TimeUnit.MILLISECONDS);
        DexLogger.info("BuildScanner started (interval %dms).", periodMs);
    }

    public synchronized void stop() {
        if (scanFuture != null) {
            scanFuture.cancel(true);
            scanFuture = null;
        }
        ConfigManager.get().scanner.enabled = false;
        DexLogger.info("BuildScanner stopped.");
    }

    /** One scan pass: inventory -> required -> missing. Overlapping passes are skipped. */
    public void runScanNow() {
        if (!scanInProgress.compareAndSet(false, true)) return;
        try {
            Schematic current = schematic;
            if (current == null || current.blocks.isEmpty()) return;
            var cfg = ConfigManager.get().scanner;
            Map<String, Integer> required = MaterialOptimizer.aggregate(current);
            Map<String, Integer> available = cfg.scanInventory
                    ? InventoryScanner.countInventory()
                    : Map.of();
            Map<String, Integer> missing = MissingMaterialCalculator.compute(required, available);

            BuildState s = BuildState.get();
            s.missingTotal = MissingMaterialCalculator.totalMissing(missing);
            s.inventoryStatus = available.isEmpty() ? "empty" : available.size() + " types";
            s.currentOperation = "Scanned " + required.size() + " material types";

            DexLogger.info("Scan: need %d types, missing %d blocks.", required.size(), s.missingTotal);

            if (cfg.auctionPriceScan && dev.dex.atb.server.ServerAdapter.isArmed()) {
                AuctionScanner.scan(missing);
            }
        } catch (RuntimeException e) {
            BuildState.get().lastError = "scan failed: " + e.getMessage();
            DexLogger.error("Build scan failed", e);
        } finally {
            scanInProgress.set(false);
        }
    }

    public List<PlaceableBlockView> previewMissing() {
        // lightweight view for UI if needed
        return List.of();
    }

    /** Tiny view type so the GUI need not depend on the full Schematic model. */
    public record PlaceableBlockView(String name, int x, int y, int z) {
    }
}
