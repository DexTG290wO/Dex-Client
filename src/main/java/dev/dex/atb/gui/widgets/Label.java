package dev.dex.atb.gui.widgets;

import dev.dex.atb.gui.theme.Theme;
import net.minecraft.client.gui.GuiGraphics;

/** Non-interactive text label. */
public class Label extends Widget {
    private final String text;
    private final int color;

    public Label(int x, int y, String text, int color) {
        super(x, y, 0, 0);
        this.text = text;
        this.color = color;
    }

    public void setText(String t) {
        // not stored as field reference; recreate if dynamic text is needed
    }

    @Override
    public void render(GuiGraphics ctx, int mx, int my, float delta) {
        if (visible) Theme.text(ctx, text, x, y, color, false);
    }
}
