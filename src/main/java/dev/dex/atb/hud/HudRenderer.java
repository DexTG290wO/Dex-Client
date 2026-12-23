package dev.dex.atb.hud;

import dev.dex.atb.DexAtb;
import dev.dex.atb.config.ConfigManager;
import dev.dex.atb.config.HudConfig;
import dev.dex.atb.gui.theme.Theme;
import dev.dex.atb.state.BuildState;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphics;

import java.util.ArrayList;
import java.util.List;

/** Real-time in-game HUD (Phase 3), using the Fabric 1.21.11 HUD callback signature. */
public final class HudRenderer {
    private static final int BASE_W = 200;
    private static final int LINE_H = 14;

    private HudRenderer() {
    }

    public static void register() {
        HudRenderCallback.EVENT.register(HudRenderer::render);
    }

    private record Line(String label, String value, int color) {
    }

    private static void render(GuiGraphics ctx, DeltaTracker tickCounter) {
        HudConfig hud = ConfigManager.get().hud;
        if (!hud.enabled || !hud.visible) return;
        BuildState st = BuildState.get();

        List<Line> lines = new ArrayList<>();
        boolean compact = hud.layout == HudConfig.Layout.COMPACT;
        if (hud.showBuildStatus) lines.add(new Line("Status", statusText(st), statusColor(st)));
        if (hud.showLayer) lines.add(new Line("Layer", st.currentLayer + "/" + st.totalLayers, DexAtb.COLOR_TEXT));
        if (hud.showProgress) lines.add(new Line("Progress", String.format("%.1f%%", st.progressFraction() * 100.0), DexAtb.COLOR_ACCENT));
        if (hud.showBlocks) lines.add(new Line("Blocks", st.blocksPlaced + "/" + (st.blocksPlaced + st.blocksRemaining), DexAtb.COLOR_TEXT));
        if (!compact) {
            if (hud.showMissing) lines.add(new Line("Missing", Long.toString(st.missingTotal), st.missingTotal > 0 ? DexAtb.COLOR_WARN : DexAtb.COLOR_TEXT));
            if (hud.showInventory) lines.add(new Line("Inv", st.inventoryStatus, DexAtb.COLOR_TEXT));
            if (hud.showOrder) lines.add(new Line("Order", st.orderStatus, DexAtb.COLOR_TEXT));
            if (hud.showOperation) lines.add(new Line("Op", st.currentOperation, DexAtb.COLOR_TEXT_DIM));
            if (hud.showCheckpoint) lines.add(new Line("CP", st.checkpointStatus, DexAtb.COLOR_TEXT));
            if (hud.showErrorWarn && !st.lastError.isEmpty()) lines.add(new Line("ERR", st.lastError, DexAtb.COLOR_ERROR));
        }

        int barH = hud.showProgress ? 6 : 0;
        int headerH = 18;
        int h = headerH + (hud.showProgress ? barH + 6 : 0) + lines.size() * LINE_H + 8;
        int w = BASE_W;
        int screenW = ctx.guiWidth();
        int screenH = ctx.guiHeight();

        int ax = switch (hud.anchor) {
            case TOP_LEFT, BOTTOM_LEFT -> 4;
            case TOP_RIGHT, BOTTOM_RIGHT -> screenW - (int) (w * hud.scale) - 4;
        };
        int ay = switch (hud.anchor) {
            case TOP_LEFT, TOP_RIGHT -> 4;
            case BOTTOM_LEFT, BOTTOM_RIGHT -> screenH - (int) (h * hud.scale) - 4;
        };

        float prevAlpha = Theme.GLOBAL_ALPHA;
        Theme.GLOBAL_ALPHA = (float) hud.transparency;

        ctx.pose().pushMatrix();
        ctx.pose().translate((float) ax, (float) ay);
        ctx.pose().scale((float) hud.scale);

        Theme.panel(ctx, 0, 0, w, h, DexAtb.COLOR_BG_PANEL, 0.95f);
        Theme.border(ctx, 0, 0, w, h, DexAtb.COLOR_ACCENT_DIM, 1f);
        Theme.text(ctx, "DEX ATB", 8, 5, DexAtb.COLOR_ACCENT, false);

        int yy = headerH;
        if (hud.showProgress) {
            Theme.panel(ctx, 8, yy, w - 16, barH, DexAtb.COLOR_BG_BASE, 1f);
            int fw = (int) ((w - 16) * st.progressFraction());
            Theme.panel(ctx, 8, yy, Math.max(0, fw), barH, DexAtb.COLOR_ACCENT, 1f);
            yy += barH + 6;
        }

        int labelW = 64;
        for (Line line : lines) {
            Theme.text(ctx, line.label() + ":", 8, yy, DexAtb.COLOR_TEXT_DIM, false);
            Theme.text(ctx, line.value(), 8 + labelW, yy, line.color(), false);
            yy += LINE_H;
        }

        ctx.pose().popMatrix();
        Theme.GLOBAL_ALPHA = prevAlpha;
    }

    private static String statusText(BuildState st) {
        return switch (st.status) {
            case IDLE -> "Idle";
            case RUNNING -> "Running";
            case PAUSED -> "Paused";
            case WAITING_MATERIALS -> "Wait mats";
            case ERROR -> "Error";
        };
    }

    private static int statusColor(BuildState st) {
        return switch (st.status) {
            case IDLE -> DexAtb.COLOR_TEXT_DIM;
            case RUNNING -> DexAtb.COLOR_OK;
            case PAUSED, WAITING_MATERIALS -> DexAtb.COLOR_WARN;
            case ERROR -> DexAtb.COLOR_ERROR;
        };
    }
}
