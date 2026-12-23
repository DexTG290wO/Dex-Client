package dev.dex.atb.config;

/**
 * Material & purchasing settings (Phase 2 / Phase 6 rules).
 * Budget and threshold limits come straight from the DonutSMP purchasing rules.
 */
public class MaterialConfig {
    /** Automatically create orders for missing materials. */
    public boolean autoOrder = false;

    /** Maximum budget per session, in server currency. Hard cap = 500,000. */
    public int maxBudget = 500_000;

    /** Maximum acceptable single-listing price. Listings above this are ignored. */
    public int maxListingThreshold = 1_000_000;

    /** Prefer the cheapest valid listing when multiple exist. */
    public boolean preferCheapest = true;

    /** Require explicit user confirmation before EVERY purchase. */
    public boolean requireConfirmation = true;

    /** Stop immediately when the remaining budget is insufficient. */
    public boolean stopOnInsufficientBudget = true;

    public MaterialConfig() {
    }
}
