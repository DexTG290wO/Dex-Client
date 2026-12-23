package dev.dex.atb.gui.widgets;

import dev.dex.atb.DexAtb;
import dev.dex.atb.gui.theme.Theme;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

import java.util.function.Consumer;
import java.util.function.Supplier;

/** Label + neon switch bound to a boolean config value. */
public class Toggle extends Widget {
    private final Component label;
    private final Supplier<Boolean> get;
    private final Consumer<Boolean> set;
    private boolean hovered;

    public Toggle(int x, int y, int w, int h, String label, Supplier<Boolean> get, Consumer<Boolean> set) {
        super(x, y, w, h);
        this.label = Component.literal(label);
        this.get = get;
        this.set = set;
    }

    @Override
    public void render(GuiGraphics ctx, int mx, int my, float delta) {
        if (!visible) return;
        hovered = contains(mx, my);
        Theme.text(ctx, label, x, y + 4, hovered ? DexAtb.COLOR_SILVER : DexAtb.COLOR_TEXT, false);
        int bx = x + width - 34, by = y + 3, bw = 28, bh = 14;
        boolean on = get.get();
        Theme.panel(ctx, bx, by, bw, bh, on ? DexAtb.COLOR_ACCENT_DIM : DexAtb.COLOR_BG_PANEL_ALT, 1f);
        Theme.border(ctx, bx, by, bw, bh, on ? DexAtb.COLOR_ACCENT : DexAtb.COLOR_BORDER, 1f);
        int knob = on ? bx + bw - 12 : bx + 2;
        Theme.panel(ctx, knob, by + 2, 10, 10, DexAtb.COLOR_SILVER, 1f);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (visible && contains(mx, my) && button == 0) {
            set.accept(!get.get());
            return true;
        }
        return false;
    }
}
