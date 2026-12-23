package dev.dex.atb.config;

/**
 * Build Scanner settings (Phase 4.A). Persisted as part of {@link ModConfig}.
 */
public class BuildScannerConfig {
    public boolean enabled = false;

    /** Absolute or working-directory path to the last loaded .litematic file. */
    public String schematicPath = "";

    /** Configurable scan interval in client ticks (20 ticks = 1s). Default 2s. */
    public int scanIntervalTicks = 40;

    public boolean scanInventory = true;
    public boolean scanWorld = true;

    /** Material optimisation: merge equivalent stacks / order quantities. */
    public boolean optimizeMaterials = true;

    /** Allow automatic same-function block substitution only when verified compatible. */
    public boolean allowSafeSubstitution = false;

    /** DonutSMP auction-house price scanning (requires server module). */
    public boolean auctionPriceScan = false;

    /** How many auction listings to inspect per scan pass. */
    public int auctionScanDepth = 24;

    public BuildScannerConfig() {
    }
}
