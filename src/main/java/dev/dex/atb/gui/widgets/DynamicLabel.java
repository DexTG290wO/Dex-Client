package dev.dex.atb.gui.widgets;

import dev.dex.atb.gui.theme.Theme;
import net.minecraft.client.gui.GuiGraphics;

import java.util.function.Supplier;

/** Text label whose content is evaluated every frame (for live state). */
public class DynamicLabel extends Widget {
    private final Supplier<String> get;
    private final int color;

    public DynamicLabel(int x, int y, Supplier<String> get, int color) {
        super(x, y, 0, 0);
        this.get = get;
        this.color = color;
    }

    @Override
    public void render(GuiGraphics ctx, int mx, int my, float delta) {
        if (visible) Theme.text(ctx, get.get(), x, y, color, false);
    }
}
