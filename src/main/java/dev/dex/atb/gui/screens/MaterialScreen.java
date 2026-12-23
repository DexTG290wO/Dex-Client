package dev.dex.atb.gui.screens;

import dev.dex.atb.DexAtb;
import dev.dex.atb.config.ConfigManager;
import dev.dex.atb.gui.DexGui;
import dev.dex.atb.gui.widgets.Button;
import dev.dex.atb.gui.widgets.Label;
import dev.dex.atb.gui.widgets.Slider;
import dev.dex.atb.gui.widgets.TextField;
import dev.dex.atb.gui.widgets.Toggle;

/** Phase 2/6 - Material & purchasing settings. Server automation is GATED here. */
public class MaterialScreen extends DexScreen {
    @Override
    public int pageIndex() {
        return DexGui.PAGE_MATERIAL;
    }

    @Override
    public String pageTitle() {
        return "Dex ATB - Material & Purchase";
    }

    @Override
    protected void build() {
        int x = contentX, y = contentY;
        var cfg = ConfigManager.get().material;
        var srv = ConfigManager.get().server;

        widgets.add(new Label(x, y, "Budget / purchasing", DexAtb.COLOR_ACCENT));
        y += 22;
        widgets.add(new Slider(x, y, contentW, 24, "Max budget", 0, 500_000, 1_000,
                () -> cfg.maxBudget, v -> cfg.maxBudget = Math.min(500_000, v), v -> v + " / 500000 cap"));
        y += 38;
        widgets.add(new Slider(x, y, contentW, 24, "Max listing threshold", 0, 1_000_000, 5_000,
                () -> cfg.maxListingThreshold, v -> cfg.maxListingThreshold = Math.min(1_000_000, v), v -> Integer.toString(v)));
        y += 38;
        widgets.add(new Toggle(x, y, contentW, 24, "Auto-order missing materials", () -> cfg.autoOrder, v -> cfg.autoOrder = v));
        y += 30;
        widgets.add(new Toggle(x, y, contentW, 24, "Prefer cheapest valid listing", () -> cfg.preferCheapest, v -> cfg.preferCheapest = v));
        y += 30;
        widgets.add(new Toggle(x, y, contentW, 24, "Require confirmation before EVERY purchase", () -> cfg.requireConfirmation, v -> cfg.requireConfirmation = v));
        y += 30;
        widgets.add(new Toggle(x, y, contentW, 24, "Stop when budget insufficient", () -> cfg.stopOnInsufficientBudget, v -> cfg.stopOnInsufficientBudget = v));
        y += 40;

        widgets.add(new Label(x, y, "DonutSMP automation (gated)", DexAtb.COLOR_ACCENT));
        y += 22;
        widgets.add(new Toggle(x, y, contentW, 24, "I confirm server rules allow this automation",
                () -> srv.rulesConfirmed, v -> {
                    srv.rulesConfirmed = v;
                    if (!v) srv.enabled = false; // never auto-enable
                }));
        y += 30;
        widgets.add(new Toggle(x, y, contentW, 24, "Enable server automation module",
                () -> srv.enabled && srv.rulesConfirmed, v -> srv.enabled = v && srv.rulesConfirmed));
        y += 30;
        widgets.add(new Label(x, y, srv.enabled && srv.rulesConfirmed
                ? "Module ARMED - purchases still need per-action confirmation."
                : "Module DISABLED until rules confirmed. No automation runs.", DexAtb.COLOR_WARN));
    }
}
