package dev.dex.atb.gui.screens;

import dev.dex.atb.DexAtb;
import dev.dex.atb.config.ConfigManager;
import dev.dex.atb.gui.DexGui;
import dev.dex.atb.gui.widgets.Button;
import dev.dex.atb.gui.widgets.Label;
import dev.dex.atb.gui.widgets.Slider;
import dev.dex.atb.gui.widgets.TextField;
import dev.dex.atb.gui.widgets.Toggle;
import dev.dex.atb.scanner.BuildScanner;

/** Phase 2/4.A - Build Scanner settings. */
public class BuildScannerScreen extends DexScreen {
    @Override
    public int pageIndex() {
        return DexGui.PAGE_SCANNER;
    }

    @Override
    public String pageTitle() {
        return "Dex ATB - Build Scanner";
    }

    @Override
    protected void build() {
        int x = contentX, y = contentY;
        var cfg = ConfigManager.get().scanner;

        widgets.add(new Toggle(x, y, contentW, 24, "Enable scanner", () -> cfg.enabled, v -> cfg.enabled = v));
        y += 30;
        widgets.add(new Toggle(x, y, contentW, 24, "Scan inventory", () -> cfg.scanInventory, v -> cfg.scanInventory = v));
        y += 30;
        widgets.add(new Toggle(x, y, contentW, 24, "Scan world", () -> cfg.scanWorld, v -> cfg.scanWorld = v));
        y += 30;
        widgets.add(new Toggle(x, y, contentW, 24, "Optimize materials", () -> cfg.optimizeMaterials, v -> cfg.optimizeMaterials = v));
        y += 30;
        widgets.add(new Toggle(x, y, contentW, 24, "Allow safe substitution", () -> cfg.allowSafeSubstitution, v -> cfg.allowSafeSubstitution = v));
        y += 30;
        widgets.add(new Toggle(x, y, contentW, 24, "Auction-house price scan (DonutSMP)", () -> cfg.auctionPriceScan, v -> cfg.auctionPriceScan = v));
        y += 36;

        widgets.add(new Slider(x, y, contentW, 24, "Scan interval (ticks)", 1, 1200, 1,
                () -> cfg.scanIntervalTicks, v -> cfg.scanIntervalTicks = v, v -> v + " ticks"));
        y += 40;
        widgets.add(new Slider(x, y, contentW, 24, "Auction scan depth", 1, 100, 1,
                () -> cfg.auctionScanDepth, v -> cfg.auctionScanDepth = v, v -> Integer.toString(v)));
        y += 40;

        widgets.add(new Label(x, y, "Schematic (.litematic) path", DexAtb.COLOR_SILVER));
        y += 18;
        TextField path = new TextField(x, y, contentW, 22, "C:/path/to/build.litematic", 512);
        path.setText(cfg.schematicPath);
        widgets.add(path);
        y += 30;
        widgets.add(new Button(x, y, 160, 28, "Load schematic", () -> {
            cfg.schematicPath = path.getText();
            BuildScanner.getInstance().loadSchematic(cfg.schematicPath);
        }));
    }
}
