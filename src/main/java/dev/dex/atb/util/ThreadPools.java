package dev.dex.atb.util;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Centralised, named thread pools for Dex ATB.
 *
 * Design rules (Phase 7 - Performance & Reliability):
 *  - Expensive world/inventory scans run OFF the render thread on these pools.
 *  - We never block the client tick with scanning work.
 *  - Everything is shut down cleanly on mod unload to avoid leaking threads.
 */
public final class ThreadPools {
    // Keep background work bounded on high-core-count machines; one scheduler is sufficient
    // for the scanner/controller queues and avoids creating dozens of idle scan threads.
    private static final int SCAN_THREADS = Math.max(1,
            Math.min(4, Runtime.getRuntime().availableProcessors() - 1));

    private static ExecutorService scanPool;
    private static ScheduledExecutorService scheduledPool;

    private ThreadPools() {
    }

    public static synchronized void init() {
        if (scanPool == null) {
            scanPool = Executors.newFixedThreadPool(SCAN_THREADS, r -> {
                Thread t = new Thread(r, "dex-atb-scan");
                t.setDaemon(true);
                return t;
            });
        }
        if (scheduledPool == null) {
            scheduledPool = Executors.newSingleThreadScheduledExecutor(r -> {
                Thread t = new Thread(r, "dex-atb-scheduler");
                t.setDaemon(true);
                return t;
            });
        }
    }

    public static ExecutorService scanPool() {
        init();
        return scanPool;
    }

    public static ScheduledExecutorService scheduler() {
        init();
        return scheduledPool;
    }

    /** Run a task after a cooldown on the scheduler pool. */
    public static void schedule(Runnable task, long delayMs) {
        scheduler().schedule(task, delayMs, TimeUnit.MILLISECONDS);
    }

    public static synchronized void shutdown() {
        if (scanPool != null) {
            scanPool.shutdownNow();
            scanPool = null;
        }
        if (scheduledPool != null) {
            scheduledPool.shutdownNow();
            scheduledPool = null;
        }
    }
}
