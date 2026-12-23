package dev.dex.atb.gui.screens;

import dev.dex.atb.DexAtb;
import dev.dex.atb.config.ConfigManager;
import dev.dex.atb.gui.DexGui;
import dev.dex.atb.gui.widgets.Button;
import dev.dex.atb.gui.widgets.Label;
import dev.dex.atb.gui.widgets.Slider;
import dev.dex.atb.gui.widgets.TextField;
import dev.dex.atb.gui.widgets.Toggle;

/** Phase 2 - General configuration. */
public class GeneralScreen extends DexScreen {
    @Override
    public int pageIndex() {
        return DexGui.PAGE_GENERAL;
    }

    @Override
    public String pageTitle() {
        return "Dex ATB - General";
    }

    @Override
    protected void build() {
        int x = contentX, y = contentY;
        var cfg = ConfigManager.get().general;

        widgets.add(new Toggle(x, y, contentW, 24, "Animations", () -> cfg.animations, v -> cfg.animations = v));
        y += 30;
        widgets.add(new Slider(x, y, contentW, 24, "Animation speed", 25, 300, 5,
                () -> (int) (cfg.animationSpeed * 100), v -> cfg.animationSpeed = v / 100.0, v -> (v / 100.0) + "x"));
        y += 38;
        widgets.add(new Slider(x, y, contentW, 24, "GUI animation (ms)", 0, 1000, 10,
                () -> cfg.guiAnimationMs, v -> cfg.guiAnimationMs = v, v -> v + " ms"));
        y += 38;
        widgets.add(new Toggle(x, y, contentW, 24, "Reduce glow / clutter", () -> cfg.reduceGlow, v -> cfg.reduceGlow = v));
        y += 40;

        widgets.add(new Label(x, y, "Checkpoint home name", DexAtb.COLOR_SILVER));
        y += 18;
        TextField home = new TextField(x, y, Math.min(320, contentW), 22, "ab_checkpoint", 32);
        home.setText(cfg.checkpointHomeName);
        widgets.add(home);
        y += 38;
        widgets.add(new Button(x, y, 160, 28, "Save home name", () -> cfg.checkpointHomeName = home.getText().isBlank() ? "ab_checkpoint" : home.getText()));
    }
}
