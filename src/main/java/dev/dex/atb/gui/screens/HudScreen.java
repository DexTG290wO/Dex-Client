package dev.dex.atb.gui.screens;

import dev.dex.atb.DexAtb;
import dev.dex.atb.config.ConfigManager;
import dev.dex.atb.config.HudConfig;
import dev.dex.atb.gui.DexGui;
import dev.dex.atb.gui.widgets.Button;
import dev.dex.atb.gui.widgets.Label;
import dev.dex.atb.gui.widgets.Slider;
import dev.dex.atb.gui.widgets.Toggle;

/** Phase 3 - HUD customization. */
public class HudScreen extends DexScreen {
    @Override
    public int pageIndex() {
        return DexGui.PAGE_HUD;
    }

    @Override
    public String pageTitle() {
        return "Dex ATB - HUD";
    }

    @Override
    protected void build() {
        int x = contentX, y = contentY;
        var cfg = ConfigManager.get().hud;

        widgets.add(new Toggle(x, y, contentW, 24, "HUD enabled", () -> cfg.enabled, v -> cfg.enabled = v));
        y += 30;
        widgets.add(new Toggle(x, y, contentW, 24, "Visible (toggle key: H)", () -> cfg.visible, v -> cfg.visible = v));
        y += 36;
        widgets.add(new Slider(x, y, contentW, 24, "Scale", 50, 300, 5,
                () -> (int) (cfg.scale * 100), v -> cfg.scale = v / 100.0, v -> (v / 100.0) + "x"));
        y += 38;
        widgets.add(new Slider(x, y, contentW, 24, "Transparency", 20, 100, 1,
                () -> (int) (cfg.transparency * 100), v -> cfg.transparency = v / 100.0, v -> v + "%"));
        y += 42;

        widgets.add(new Label(x, y, "Anchor: " + cfg.anchor, DexAtb.COLOR_SILVER));
        widgets.add(new Button(x + 160, y, 120, 24, "Cycle anchor", () -> {
            HudConfig.Anchor[] v = HudConfig.Anchor.values();
            cfg.anchor = v[(cfg.anchor.ordinal() + 1) % v.length];
        }));
        y += 30;
        widgets.add(new Label(x, y, "Layout: " + cfg.layout, DexAtb.COLOR_SILVER));
        widgets.add(new Button(x + 160, y, 120, 24, "Cycle layout", () -> {
            HudConfig.Layout[] v = HudConfig.Layout.values();
            cfg.layout = v[(cfg.layout.ordinal() + 1) % v.length];
        }));
        y += 40;

        widgets.add(new Label(x, y, "Elements", DexAtb.COLOR_ACCENT));
        y += 22;
        int colW = contentW / 2;
        addEl(x, y, colW, "Build status", () -> cfg.showBuildStatus, v -> cfg.showBuildStatus = v);
        addEl(x + colW, y, colW, "Layer", () -> cfg.showLayer, v -> cfg.showLayer = v);
        addEl(x, y + 28, colW, "Progress", () -> cfg.showProgress, v -> cfg.showProgress = v);
        addEl(x + colW, y + 28, colW, "Blocks", () -> cfg.showBlocks, v -> cfg.showBlocks = v);
        addEl(x, y + 56, colW, "Missing", () -> cfg.showMissing, v -> cfg.showMissing = v);
        addEl(x + colW, y + 56, colW, "Inventory", () -> cfg.showInventory, v -> cfg.showInventory = v);
        addEl(x, y + 84, colW, "Order", () -> cfg.showOrder, v -> cfg.showOrder = v);
        addEl(x + colW, y + 84, colW, "Operation", () -> cfg.showOperation, v -> cfg.showOperation = v);
        addEl(x, y + 112, colW, "Checkpoint", () -> cfg.showCheckpoint, v -> cfg.showCheckpoint = v);
        addEl(x + colW, y + 112, colW, "Errors/Warnings", () -> cfg.showErrorWarn, v -> cfg.showErrorWarn = v);
    }

    private void addEl(int x, int y, int w, String name, java.util.function.Supplier<Boolean> g,
                       java.util.function.Consumer<Boolean> s) {
        widgets.add(new Toggle(x, y, w, 24, name, g, s));
    }
}
