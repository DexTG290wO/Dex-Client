package dev.dex.atb.gui.screens;

import dev.dex.atb.DexAtb;
import dev.dex.atb.config.ConfigManager;
import dev.dex.atb.controller.BuildController;
import dev.dex.atb.gui.DexGui;
import dev.dex.atb.gui.widgets.Button;
import dev.dex.atb.gui.widgets.Label;
import dev.dex.atb.gui.widgets.Slider;
import dev.dex.atb.gui.widgets.Toggle;

/** Phase 2/4.B - Build Controller settings + run controls. */
public class BuildControllerScreen extends DexScreen {
    @Override
    public int pageIndex() {
        return DexGui.PAGE_CONTROLLER;
    }

    @Override
    public String pageTitle() {
        return "Dex ATB - Build Controller";
    }

    @Override
    protected void build() {
        int x = contentX, y = contentY;
        var cfg = ConfigManager.get().controller;

        widgets.add(new Toggle(x, y, contentW, 24, "Enable controller", () -> cfg.enabled, v -> cfg.enabled = v));
        y += 30;
        widgets.add(new Toggle(x, y, contentW, 24, "Build bottom -> top (one layer at a time)", () -> cfg.buildBottomToTop, v -> cfg.buildBottomToTop = v));
        y += 30;
        widgets.add(new Toggle(x, y, contentW, 24, "Verify placement vs world", () -> cfg.verifyPlacement, v -> cfg.verifyPlacement = v));
        y += 30;
        widgets.add(new Toggle(x, y, contentW, 24, "Sneak placement", () -> cfg.sneakPlacement, v -> cfg.sneakPlacement = v));
        y += 30;
        widgets.add(new Toggle(x, y, contentW, 24, "Pathfind / check reachability", () -> cfg.pathfindReach, v -> cfg.pathfindReach = v));
        y += 30;
        widgets.add(new Toggle(x, y, contentW, 24, "Resume when materials arrive", () -> cfg.resumeOnMaterials, v -> cfg.resumeOnMaterials = v));
        y += 36;

        widgets.add(new Slider(x, y, contentW, 24, "Placement interval (ticks)", 1, 40, 1,
                () -> cfg.placeIntervalTicks, v -> cfg.placeIntervalTicks = v, v -> v + " ticks"));
        y += 40;
        widgets.add(new Slider(x, y, contentW, 24, "Max retries per block", 1, 10, 1,
                () -> cfg.maxRetries, v -> cfg.maxRetries = v, v -> Integer.toString(v)));
        y += 40;
        widgets.add(new Slider(x, y, contentW, 24, "Reach radius (blocks)", 1, 12, 1,
                () -> cfg.reachRadius, v -> cfg.reachRadius = v, v -> Integer.toString(v)));
        y += 44;

        widgets.add(new Button(x, y, 110, 28, "Start", () -> BuildController.getInstance().start()));
        widgets.add(new Button(x + 120, y, 110, 28, "Pause", () -> BuildController.getInstance().pause()));
        widgets.add(new Button(x + 240, y, 110, 28, "Stop", () -> BuildController.getInstance().stop()));
    }
}
