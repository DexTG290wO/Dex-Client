package dev.dex.atb.gui.widgets;

import net.minecraft.client.gui.GuiGraphics;

/**
 * Base class for Dex ATB custom UI widgets.
 * All widgets draw through {@link dev.dex.atb.gui.theme.Theme} so they inherit the
 * global animation alpha and the neon/silver palette.
 */
public abstract class Widget {
    protected int x, y, width, height;
    protected boolean visible = true;

    protected Widget(int x, int y, int w, int h) {
        this.x = x;
        this.y = y;
        this.width = w;
        this.height = h;
    }

    public void setPosition(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public void setSize(int w, int h) {
        this.width = w;
        this.height = h;
    }

    public boolean isVisible() {
        return visible;
    }

    public void setVisible(boolean v) {
        this.visible = v;
    }

    public boolean contains(double mx, double my) {
        return mx >= x && mx <= x + width && my >= y && my <= y + height;
    }

    public abstract void render(GuiGraphics ctx, int mx, int my, float delta);

    public boolean mouseClicked(double mx, double my, int button) {
        return false;
    }

    public void mouseReleased(double mx, double my, int button) {
    }

    public void mouseDragged(double mx, double my, double dx, double dy, int button) {
    }

    public void mouseScrolled(double mx, double my, double amount) {
    }
}
