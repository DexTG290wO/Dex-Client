package dev.dex.atb.gui.widgets;

import dev.dex.atb.DexAtb;
import dev.dex.atb.gui.theme.Theme;
import net.minecraft.client.gui.GuiGraphics;

/** Minimal single-line text field (focus, type, backspace, caret). */
public class TextField extends Widget {
    private String text = "";
    private final String placeholder;
    private final int maxLength;
    private boolean focused;
    private int caretTick;

    public TextField(int x, int y, int w, int h, String placeholder, int maxLength) {
        super(x, y, w, h);
        this.placeholder = placeholder;
        this.maxLength = maxLength;
    }

    public void setText(String s) {
        this.text = s == null ? "" : s;
    }

    public String getText() {
        return text;
    }

    public void setFocused(boolean f) {
        this.focused = f;
    }

    public boolean isFocused() {
        return focused;
    }

    public void type(char c) {
        boolean ok = Character.isLetterOrDigit(c) || c == '/' || c == '.' || c == '_'
                || c == '-' || c == ' ' || c == ':' || c == '\\' || c == '{' || c == '}';
        if (ok && text.length() < maxLength) text += c;
    }

    public void backspace() {
        if (!text.isEmpty()) text = text.substring(0, text.length() - 1);
    }

    @Override
    public void render(GuiGraphics ctx, int mx, int my, float delta) {
        if (!visible) return;
        caretTick++;
        Theme.panel(ctx, x, y, width, height, DexAtb.COLOR_BG_BASE, 1f);
        Theme.border(ctx, x, y, width, height, focused ? DexAtb.COLOR_ACCENT : DexAtb.COLOR_BORDER, 1f);
        int tx = x + 4, ty = y + (height - 8) / 2;
        if (text.isEmpty() && !focused) {
            Theme.text(ctx, placeholder, tx, ty, DexAtb.COLOR_TEXT_DIM, false);
        } else {
            Theme.text(ctx, text, tx, ty, DexAtb.COLOR_TEXT, false);
            if (focused && (caretTick / 30) % 2 == 0) {
                int cw = Theme.textWidth(text);
                Theme.panel(ctx, tx + cw + 1, ty - 1, 1, 10, DexAtb.COLOR_ACCENT, 1f);
            }
        }
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (visible && contains(mx, my) && button == 0) {
            focused = true;
            return true;
        }
        return false;
    }
}
