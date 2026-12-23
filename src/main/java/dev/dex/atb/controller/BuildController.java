package dev.dex.atb.controller;

import dev.dex.atb.config.ConfigManager;
import dev.dex.atb.logging.DexLogger;
import dev.dex.atb.scanner.BuildScanner;
import dev.dex.atb.scanner.LayerPlanner;
import dev.dex.atb.scanner.Schematic;
import dev.dex.atb.state.BuildState;
import dev.dex.atb.util.ClientThreadDispatcher;
import dev.dex.atb.util.ThreadPools;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

/**
 * Build Controller orchestrator (Phase 4.B / Phase 5).
 *
 * Drives layer-by-layer construction using the pure planner classes and the runtime
 * helpers (InventoryManager, BlockStateVerifier, Pathfinder, SneakPlacement,
 * CheckpointManager). One placement attempt is made per scheduler tick, paced by the
 * configured placement interval. Minecraft interactions are dispatched to the client
 * thread; scheduler ticks never hold the controller monitor while waiting for that thread.
 *
 * [UNTESTED] The actual block placement path (interactBlock) requires an in-game client
 * and correct player positioning; it is implemented conservatively and must be verified
 * live. All progress/state flows are wired to BuildState for the HUD/dashboard.
 */
public final class BuildController {
    private static final BuildController INSTANCE = new BuildController();

    public static BuildController getInstance() {
        return INSTANCE;
    }

    private List<LayerPlanner.Layer> layers;
    private int layerIndex = 0;
    private List<PlacementPlanner.PlacementTask> tasks;
    private int taskIndex = 0;
    private int retryTaskIndex = -1;
    private int retryCount = 0;
    private volatile boolean paused = false;
    private volatile boolean running = false;
    private ScheduledFuture<?> future;

    private BuildController() {
    }

    public synchronized void start() {
        if (running) {
            DexLogger.warn("BuildController.start: already running.");
            return;
        }
        Schematic schematic = BuildScanner.getInstance().getSchematic();
        if (schematic == null || schematic.blocks.isEmpty()) {
            DexLogger.warn("BuildController.start: no schematic loaded.");
            BuildState.get().lastError = "No schematic loaded";
            return;
        }
        var cfg = ConfigManager.get().controller;
        layers = LayerPlanner.plan(schematic, cfg.buildBottomToTop);
        if (layers.isEmpty()) {
            BuildState.get().lastError = "Schematic has no placeable layers";
            return;
        }
        layerIndex = 0;
        taskIndex = 0;
        retryTaskIndex = -1;
        retryCount = 0;
        paused = false;
        running = true;
        ProgressTracker.init(layers);
        dev.dex.atb.server.PurchaseManager.resetSession();

        try {
            loadLayer();
            CheckpointManager.beforeLayer(layers.get(layerIndex).y());

            long periodMs = Math.max(50, (long) cfg.placeIntervalTicks * 50);
            future = ThreadPools.scheduler().scheduleAtFixedRate(this::tick, 500, periodMs, TimeUnit.MILLISECONDS);
            DexLogger.info("BuildController started: %d layers, tick=%dms", layers.size(), periodMs);
        } catch (RuntimeException e) {
            stop();
            BuildState.get().status = BuildState.Status.ERROR;
            BuildState.get().lastError = "controller start failed: " + e.getMessage();
            DexLogger.error("BuildController start failed", e);
        }
    }

    public synchronized void pause() {
        paused = true;
        BuildState.get().status = BuildState.Status.PAUSED;
        DexLogger.info("BuildController paused.");
    }

    public synchronized void stop() {
        running = false;
        paused = false;
        if (future != null) {
            future.cancel(true);
            future = null;
        }
        BuildState.get().status = BuildState.Status.IDLE;
        DexLogger.info("BuildController stopped.");
    }

    private void loadLayer() {
        tasks = PlacementPlanner.planLayer(layers.get(layerIndex));
        taskIndex = 0;
        retryTaskIndex = -1;
        retryCount = 0;
        ProgressTracker.layerStarted(layers.get(layerIndex).y());
    }

    /** A scheduled executor suppresses future runs after an uncaught exception; contain tick errors. */
    private void tick() {
        if (!running || paused) return;
        try {
            tickInternal();
        } catch (RuntimeException e) {
            stop();
            BuildState.get().status = BuildState.Status.ERROR;
            BuildState.get().lastError = "controller tick failed: " + e.getMessage();
            DexLogger.error("BuildController tick failed", e);
        }
    }

    private void tickInternal() {
        var cfg = ConfigManager.get().controller;

        if (layerIndex >= layers.size()) {
            BuildState.get().status = BuildState.Status.IDLE;
            BuildState.get().currentOperation = "Build complete";
            DexLogger.info("Build complete.");
            stop();
            return;
        }

        if (taskIndex >= tasks.size()) {
            int y = layers.get(layerIndex).y();
            ProgressTracker.layerDone(y);
            CheckpointManager.afterLayer(y);
            layerIndex++;
            if (layerIndex < layers.size()) {
                loadLayer();
                CheckpointManager.beforeLayer(layers.get(layerIndex).y());
            }
            return;
        }

        PlacementPlanner.PlacementTask task = tasks.get(taskIndex);
        if (retryTaskIndex != taskIndex) {
            retryTaskIndex = taskIndex;
            retryCount = 0;
        }

        if (cfg.pathfindReach && !Pathfinder.reachable(task.pos(), cfg.reachRadius)) {
            DexLogger.warn("Unreachable block skipped at %s (layer %d)", task.pos(), layers.get(layerIndex).y());
            advanceTask();
            return;
        }

        if (!InventoryManager.ensureInHand(task.blockName())) {
            ProgressTracker.waitForMaterials();
            return; // retry next tick when materials arrive
        }

        if (cfg.sneakPlacement) SneakPlacement.begin();
        boolean placed = attemptPlace(task);
        if (cfg.sneakPlacement) SneakPlacement.end();

        if (placed && cfg.verifyPlacement) {
            if (BlockStateVerifier.matches(task.pos(), task.blockName())) {
                ProgressTracker.blockPlaced();
                advanceTask();
            } else {
                retryOrSkip(task, cfg.maxRetries, "placement mismatch");
            }
        } else if (placed) {
            ProgressTracker.blockPlaced();
            advanceTask();
        } else {
            retryOrSkip(task, cfg.maxRetries, "placement failed");
        }
    }

    private void retryOrSkip(PlacementPlanner.PlacementTask task, int maxRetries, String reason) {
        if (retryCount < Math.max(0, maxRetries)) {
            retryCount++;
            DexLogger.warn("%s at %s - retry %d/%d", reason, task.pos(), retryCount, maxRetries);
            return;
        }
        DexLogger.warn("%s at %s - giving up after %d retries", reason, task.pos(), maxRetries);
        BuildState.get().lastError = reason + " at " + task.pos();
        advanceTask();
    }

    private void advanceTask() {
        taskIndex++;
        retryTaskIndex = -1;
        retryCount = 0;
    }

    /** Dispatch the placement to the client thread; never access world/player state off-thread. */
    private boolean attemptPlace(PlacementPlanner.PlacementTask task) {
        try {
            return ClientThreadDispatcher.call(() -> attemptPlaceOnClientThread(task));
        } catch (RuntimeException e) {
            DexLogger.error("Placement dispatch failed", e);
            BuildState.get().lastError = "place dispatch error: " + e.getMessage();
            return false;
        }
    }

    /** [UNTESTED] Best-effort placement: target the face of the block below the slot. */
    private boolean attemptPlaceOnClientThread(PlacementPlanner.PlacementTask task) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.gameMode == null) return false;
        try {
            BlockPos below = new BlockPos(task.pos().getX(), task.pos().getY() - 1, task.pos().getZ());
            Vec3 hit = new Vec3(below.getX() + 0.5, below.getY() + 1.0, below.getZ() + 0.5);
            BlockHitResult result = new BlockHitResult(hit, Direction.UP, below, false);
            mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, result);
            return true;
        } catch (Exception e) {
            DexLogger.error("attemptPlace threw: " + e.getMessage(), e);
            BuildState.get().lastError = "place error: " + e.getMessage();
            return false;
        }
    }
}
