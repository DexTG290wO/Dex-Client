package dev.dex.atb.gui.widgets;

import dev.dex.atb.DexAtb;
import dev.dex.atb.gui.theme.Theme;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

/** Neon button with hover accent. */
public class Button extends Widget {
    private final Component label;
    private final Runnable onClick;
    private boolean hovered;

    public Button(int x, int y, int w, int h, String label, Runnable onClick) {
        super(x, y, w, h);
        this.label = Component.literal(label);
        this.onClick = onClick;
    }

    @Override
    public void render(GuiGraphics ctx, int mx, int my, float delta) {
        if (!visible) return;
        hovered = contains(mx, my);
        Theme.button(ctx, x, y, width, height, hovered, 1f);
        String s = label.getString();
        int tx = x + (width - Theme.textWidth(s)) / 2;
        int ty = y + (height - 8) / 2;
        Theme.text(ctx, label, tx, ty, hovered ? DexAtb.COLOR_ACCENT : DexAtb.COLOR_TEXT, false);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (visible && contains(mx, my) && button == 0) {
            onClick.run();
            return true;
        }
        return false;
    }
}
