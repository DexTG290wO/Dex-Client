package dev.dex.atb.gui.widgets;

import dev.dex.atb.DexAtb;
import dev.dex.atb.gui.theme.Theme;
import net.minecraft.client.gui.GuiGraphics;

import java.util.function.DoubleSupplier;

/** Animated progress bar (0..1). */
public class ProgressBar extends Widget {
    private final DoubleSupplier get;
    private double displayed = 0.0;

    public ProgressBar(int x, int y, int w, int h, DoubleSupplier get) {
        super(x, y, w, h);
        this.get = get;
    }

    @Override
    public void render(GuiGraphics ctx, int mx, int my, float delta) {
        if (!visible) return;
        double target = Math.max(0.0, Math.min(1.0, get.get()));
        // Smooth toward target for an animated fill.
        displayed += (target - displayed) * Math.min(1.0, delta * 6.0);
        Theme.panel(ctx, x, y, width, height, DexAtb.COLOR_BG_PANEL_ALT, 1f);
        Theme.border(ctx, x, y, width, height, DexAtb.COLOR_BORDER, 1f);
        int fw = (int) (width * displayed);
        if (fw > 0) {
            Theme.panel(ctx, x, y, fw, height, DexAtb.COLOR_ACCENT_DIM, 1f);
            Theme.panel(ctx, x, y, Math.min(3, fw), height, DexAtb.COLOR_ACCENT, 1f);
        }
    }
}
