package dev.dex.atb.config;

import dev.dex.atb.DexAtb;

/**
 * HUD customization (Phase 3). Persisted as part of {@link ModConfig}.
 */
public class HudConfig {
    public enum Layout {
        COMPACT, EXPANDED
    }

    public enum Anchor {
        TOP_LEFT, TOP_RIGHT, BOTTOM_LEFT, BOTTOM_RIGHT
    }

    public boolean enabled = true;
    public boolean visible = true;

    public double scale = 1.0;
    public double transparency = 0.82;        // 0..1 (1 = fully opaque)
    public Anchor anchor = Anchor.TOP_RIGHT;
    public Layout layout = Layout.EXPANDED;

    /** Per-element visibility flags, indexed by {@link HudElement}. */
    public boolean showBuildStatus = true;
    public boolean showLayer = true;
    public boolean showProgress = true;
    public boolean showBlocks = true;
    public boolean showMissing = true;
    public boolean showInventory = true;
    public boolean showOrder = true;
    public boolean showOperation = true;
    public boolean showCheckpoint = true;
    public boolean showErrorWarn = true;

    public HudConfig() {
    }

    /** Accent colour kept here so the HUD matches the GUI theme. */
    public int accent() {
        return DexAtb.COLOR_ACCENT;
    }
}
