package dev.dex.atb.gui.animation;

/**
 * Time-based 0..1 progress driver for transitions.
 * Uses a monotonic system clock for transition progress.
 */
public final class Animation {
    private long startMs;
    private final long durationMs;
    private boolean done;

    public Animation(long durationMs) {
        this.durationMs = Math.max(0, durationMs);
        this.startMs = now();
    }

    public void restart() {
        this.startMs = now();
        this.done = false;
    }

    /** Current eased-free progress in [0,1]. */
    public double progress() {
        if (durationMs <= 0) {
            done = true;
            return 1.0;
        }
        double t = (now() - startMs) / (double) durationMs;
        if (t >= 1.0) {
            done = true;
            return 1.0;
        }
        return Math.max(0.0, t);
    }

    public boolean isDone() {
        return done || durationMs <= 0;
    }

    private static long now() {
        return System.nanoTime() / 1_000_000L;
    }
}
