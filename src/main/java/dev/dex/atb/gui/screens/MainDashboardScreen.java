package dev.dex.atb.gui.screens;

import dev.dex.atb.DexAtb;
import dev.dex.atb.gui.DexGui;
import dev.dex.atb.gui.widgets.Button;
import dev.dex.atb.gui.widgets.DynamicLabel;
import dev.dex.atb.gui.widgets.Label;
import dev.dex.atb.gui.widgets.ProgressBar;
import dev.dex.atb.state.BuildState;

/** Phase 2 - Main dashboard: live build overview. */
public class MainDashboardScreen extends DexScreen {
    @Override
    public int pageIndex() {
        return DexGui.PAGE_DASHBOARD;
    }

    @Override
    public String pageTitle() {
        return "Dex ATB - Dashboard";
    }

    @Override
    protected void build() {
        int x = contentX, y = contentY;

        widgets.add(new Label(x, y, "Build Status", DexAtb.COLOR_SILVER));
        widgets.add(new DynamicLabel(x + 130, y, () -> statusText(), statusColor()));
        y += 22;

        widgets.add(new Label(x, y, "Layer", DexAtb.COLOR_SILVER));
        widgets.add(new DynamicLabel(x + 130, y, () -> BuildState.get().currentLayer + " / " + BuildState.get().totalLayers, DexAtb.COLOR_TEXT));
        y += 22;

        widgets.add(new Label(x, y, "Progress", DexAtb.COLOR_SILVER));
        widgets.add(new ProgressBar(x + 130, y, Math.min(280, contentW - 130), 12, () -> BuildState.get().progressFraction()));
        y += 26;

        widgets.add(new Label(x, y, "Blocks Placed", DexAtb.COLOR_SILVER));
        widgets.add(new DynamicLabel(x + 130, y, () -> Long.toString(BuildState.get().blocksPlaced), DexAtb.COLOR_TEXT));
        y += 22;

        widgets.add(new Label(x, y, "Blocks Remaining", DexAtb.COLOR_SILVER));
        widgets.add(new DynamicLabel(x + 130, y, () -> Long.toString(BuildState.get().blocksRemaining), DexAtb.COLOR_TEXT));
        y += 22;

        widgets.add(new Label(x, y, "Missing Materials", DexAtb.COLOR_SILVER));
        widgets.add(new DynamicLabel(x + 130, y, () -> Long.toString(BuildState.get().missingTotal), DexAtb.COLOR_TEXT));
        y += 22;

        widgets.add(new Label(x, y, "Inventory", DexAtb.COLOR_SILVER));
        widgets.add(new DynamicLabel(x + 130, y, () -> BuildState.get().inventoryStatus, DexAtb.COLOR_TEXT));
        y += 22;

        widgets.add(new Label(x, y, "Order", DexAtb.COLOR_SILVER));
        widgets.add(new DynamicLabel(x + 130, y, () -> BuildState.get().orderStatus, DexAtb.COLOR_TEXT));
        y += 22;

        widgets.add(new Label(x, y, "Operation", DexAtb.COLOR_SILVER));
        widgets.add(new DynamicLabel(x + 130, y, () -> BuildState.get().currentOperation, DexAtb.COLOR_TEXT));
        y += 22;

        widgets.add(new Label(x, y, "Checkpoint", DexAtb.COLOR_SILVER));
        widgets.add(new DynamicLabel(x + 130, y, () -> BuildState.get().checkpointStatus, DexAtb.COLOR_TEXT));
        y += 26;

        widgets.add(new DynamicLabel(x, y, () -> BuildState.get().lastError.isEmpty() ? "" : "ERR: " + BuildState.get().lastError,
                DexAtb.COLOR_ERROR));
        y += 30;

        widgets.add(new Button(x, y, 150, 28, "Open Scanner", () -> DexGui.openPage(DexGui.PAGE_SCANNER)));
        widgets.add(new Button(x + 165, y, 150, 28, "Open Controller", () -> DexGui.openPage(DexGui.PAGE_CONTROLLER)));
    }

    private String statusText() {
        return switch (BuildState.get().status) {
            case IDLE -> "Idle";
            case RUNNING -> "Running";
            case PAUSED -> "Paused";
            case WAITING_MATERIALS -> "Waiting for materials";
            case ERROR -> "Error";
        };
    }

    private int statusColor() {
        return switch (BuildState.get().status) {
            case IDLE -> DexAtb.COLOR_TEXT_DIM;
            case RUNNING -> DexAtb.COLOR_OK;
            case PAUSED -> DexAtb.COLOR_WARN;
            case WAITING_MATERIALS -> DexAtb.COLOR_WARN;
            case ERROR -> DexAtb.COLOR_ERROR;
        };
    }
}
