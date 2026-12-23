package dev.dex.atb.config;

/**
 * Build Controller settings (Phase 4.B). Persisted as part of {@link ModConfig}.
 */
public class BuildControllerConfig {
    public boolean enabled = false;

    /** Build from the bottom Y layer to the top, completing one layer first. */
    public boolean buildBottomToTop = true;

    /** Verify each placed block against the actual world block state. */
    public boolean verifyPlacement = true;

    /** Use sneak placement to avoid interacting with adjacent blocks/entities. */
    public boolean sneakPlacement = true;

    /** Plan a reachability path before placing (skip blocks the player cannot reach). */
    public boolean pathfindReach = true;

    /** Cooldown between placement attempts, in client ticks. */
    public int placeIntervalTicks = 2;

    /** Bounded retries per placement before marking a position failed. */
    public int maxRetries = 3;

    /** Resume automatically once missing materials become available. */
    public boolean resumeOnMaterials = true;

    /** Max placement reach radius from the player (blocks). */
    public int reachRadius = 6;

    public BuildControllerConfig() {
    }
}
