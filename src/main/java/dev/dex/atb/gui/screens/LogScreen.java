package dev.dex.atb.gui.screens;

import dev.dex.atb.DexAtb;
import dev.dex.atb.gui.DexGui;
import dev.dex.atb.gui.widgets.Label;
import dev.dex.atb.gui.widgets.LogView;
import dev.dex.atb.logging.ActivityLog;

import java.util.ArrayList;
import java.util.List;

/** Phase 2 - Error and activity log viewer. */
public class LogScreen extends DexScreen {
    @Override
    public int pageIndex() {
        return DexGui.PAGE_LOG;
    }

    @Override
    public String pageTitle() {
        return "Dex ATB - Activity Log";
    }

    @Override
    protected void build() {
        int x = contentX, y = contentY;
        widgets.add(new Label(x, y, "Recent activity (scroll to view). Stored in memory; persisted to config dir logs on demand.", DexAtb.COLOR_SILVER));
        y += 22;

        List<String> lines = new ArrayList<>();
        ActivityLog.all().forEach(e -> lines.add(e.formatted()));
        if (lines.isEmpty()) lines.add("[INFO] No log entries yet.");

        widgets.add(new LogView(x, y, contentW, Math.max(120, contentH - 40), lines));
    }
}
