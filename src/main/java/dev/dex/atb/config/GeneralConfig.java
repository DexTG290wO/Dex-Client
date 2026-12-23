package dev.dex.atb.config;

/**
 * General configuration (Phase 2). Persisted as part of {@link ModConfig}.
 */
public class GeneralConfig {
    public String language = "en_us";

    /** Master toggle for opening/closing animations. */
    public boolean animations = true;

    /** Animation speed multiplier (1.0 = normal). */
    public double animationSpeed = 1.0;

    /** Reduce excessive glow / visual clutter when true. */
    public boolean reduceGlow = false;

    /** Duration of GUI open/close transitions, in milliseconds. */
    public int guiAnimationMs = 250;

    /** Name used for the build checkpoint home on DonutSMP. */
    public String checkpointHomeName = "ab_checkpoint";

    public GeneralConfig() {
    }
}
