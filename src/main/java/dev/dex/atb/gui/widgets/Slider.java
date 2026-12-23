package dev.dex.atb.gui.widgets;

import dev.dex.atb.DexAtb;
import dev.dex.atb.gui.theme.Theme;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.IntSupplier;

/** Horizontal slider bound to an integer config value, with label + value readout. */
public class Slider extends Widget {
    private final Component label;
    private final IntSupplier get;
    private final Consumer<Integer> set;
    private final int min, max, step;
    private final Function<Integer, String> fmt;
    private boolean dragging;
    private boolean hovered;

    public Slider(int x, int y, int w, int h, String label, int min, int max, int step,
                  IntSupplier get, Consumer<Integer> set, Function<Integer, String> fmt) {
        super(x, y, w, h);
        this.label = Component.literal(label);
        this.min = min;
        this.max = max;
        this.step = Math.max(1, step);
        this.get = get;
        this.set = set;
        this.fmt = fmt;
    }

    private double fillFraction() {
        int v = get.get();
        if (max == min) return 0;
        return Math.max(0.0, Math.min(1.0, (double) (v - min) / (max - min)));
    }

    private void setValueFromMouse(double mx) {
        double t = Math.max(0.0, Math.min(1.0, (mx - x) / (double) width));
        int raw = min + (int) Math.round(t * (max - min) / (double) step) * step;
        raw = Math.max(min, Math.min(max, raw));
        if (raw != get.get()) set.accept(raw);
    }

    @Override
    public void render(GuiGraphics ctx, int mx, int my, float delta) {
        if (!visible) return;
        hovered = contains(mx, my) || dragging;
        // Label + value
        Theme.text(ctx, label, x, y, DexAtb.COLOR_TEXT, false);
        String val = fmt != null ? fmt.apply(get.get()) : Integer.toString(get.get());
        Theme.text(ctx, val, x + width - Theme.textWidth(val), y, DexAtb.COLOR_SILVER, false);
        // Track
        int ty = y + 16, th = 6;
        Theme.panel(ctx, x, ty, width, th, DexAtb.COLOR_BG_PANEL_ALT, 1f);
        Theme.border(ctx, x, ty, width, th, DexAtb.COLOR_BORDER, 1f);
        int fw = (int) (width * fillFraction());
        Theme.panel(ctx, x, ty, fw, th, DexAtb.COLOR_ACCENT_DIM, 1f);
        // Knob
        int kx = x + fw - 4;
        Theme.panel(ctx, kx, ty - 3, 8, th + 6, hovered ? DexAtb.COLOR_ACCENT : DexAtb.COLOR_SILVER, 1f);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (visible && contains(mx, my) && button == 0) {
            dragging = true;
            setValueFromMouse(mx);
            return true;
        }
        return false;
    }

    @Override
    public void mouseReleased(double mx, double my, int button) {
        dragging = false;
    }

    @Override
    public void mouseDragged(double mx, double my, double dx, double dy, int button) {
        if (dragging) setValueFromMouse(mx);
    }
}
