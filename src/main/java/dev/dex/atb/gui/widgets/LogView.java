package dev.dex.atb.gui.widgets;

import dev.dex.atb.DexAtb;
import dev.dex.atb.gui.theme.Theme;
import net.minecraft.client.gui.GuiGraphics;

import java.util.List;

/** Scrollable, scissored text log viewer. */
public class LogView extends Widget {
    private final List<String> lines;
    private int scroll = 0;
    private final int lineH = 12;

    public LogView(int x, int y, int w, int h, List<String> lines) {
        super(x, y, w, h);
        this.lines = lines;
    }

    public void setScroll(int s) {
        int max = Math.max(0, lines.size() - visibleCount());
        this.scroll = Math.max(0, Math.min(max, s));
    }

    private int visibleCount() {
        return Math.max(1, height / lineH);
    }

    @Override
    public void render(GuiGraphics ctx, int mx, int my, float delta) {
        if (!visible) return;
        Theme.panel(ctx, x, y, width, height, DexAtb.COLOR_BG_BASE, 1f);
        Theme.border(ctx, x, y, width, height, DexAtb.COLOR_BORDER, 1f);
        ctx.enableScissor(x, y, x + width, y + height);
        int start = Math.min(scroll, Math.max(0, lines.size() - visibleCount()));
        int yy = y + 4;
        for (int i = start; i < lines.size() && yy < y + height - 2; i++, yy += lineH) {
            String s = lines.get(i);
            int color = s.contains("[ERROR]") ? DexAtb.COLOR_ERROR
                    : s.contains("[WARN]") ? DexAtb.COLOR_WARN : DexAtb.COLOR_TEXT_DIM;
            Theme.text(ctx, s, x + 4, yy, color, false);
        }
        ctx.disableScissor();
    }

    @Override
    public void mouseScrolled(double mx, double my, double amount) {
        if (contains(mx, my)) {
            setScroll(scroll + (amount > 0 ? -3 : 3));
        }
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (contains(mx, my)) {
            // drag-to-scroll is handled via mouseDragged; just absorb the click
            return true;
        }
        return false;
    }
}
