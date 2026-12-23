package dev.dex.atb.gui.screens;

import dev.dex.atb.DexAtb;
import dev.dex.atb.config.ConfigManager;
import dev.dex.atb.config.ModConfig;
import dev.dex.atb.gui.DexGui;
import dev.dex.atb.gui.animation.Animation;
import dev.dex.atb.gui.animation.Easing;
import dev.dex.atb.gui.theme.Theme;
import dev.dex.atb.gui.widgets.TextField;
import dev.dex.atb.gui.widgets.Widget;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

/** Base screen with the neon/silver chrome, animated fade, sidebar and input routing. */
public abstract class DexScreen extends Screen {
    protected final List<Widget> widgets = new ArrayList<>();
    private final Animation openAnim;
    protected int sidebarW = 172;
    protected int contentX, contentY, contentW, contentH;
    private TextField focusedField = null;

    private static final String[] NAV = {
            "Dashboard", "Build Scanner", "Build Controller",
            "Material & Purchase", "HUD", "General", "Activity Log"
    };

    protected DexScreen() {
        super(Component.literal(DexAtb.MOD_NAME));
        ModConfig c = ConfigManager.get();
        this.openAnim = new Animation(c.general.animations ? c.general.guiAnimationMs : 0);
    }

    public abstract int pageIndex();

    public abstract String pageTitle();

    /** Add widgets here. Called on open and on every resize. */
    protected abstract void build();

    @Override
    protected void init() {
        super.init();
        this.contentX = sidebarW + 18;
        this.contentY = 52;
        this.contentW = Math.max(50, this.width - contentX - 18);
        this.contentH = Math.max(50, this.height - contentY - 18);
        this.widgets.clear();
        this.focusedField = null;
        build();
    }

    @Override
    public void removed() {
        ConfigManager.save(); // persist any edits on navigation / close
        super.removed();
    }

    @Override
    public void render(GuiGraphics ctx, int mx, int my, float delta) {
        double p = Easing.easeOutCubic(openAnim.progress());
        Theme.GLOBAL_ALPHA = (float) p;

        Theme.panel(ctx, 0, 0, width, height, DexAtb.COLOR_BG_BASE, 1f);
        Theme.panel(ctx, 0, 0, sidebarW, height, DexAtb.COLOR_BG_PANEL, 1f);
        Theme.border(ctx, sidebarW - 1, 0, 1, height, DexAtb.COLOR_BORDER, 1f);

        int ny = 64;
        for (int i = 0; i < NAV.length; i++) {
            int rh = 30;
            boolean cur = i == pageIndex();
            boolean hov = mx >= 8 && mx <= sidebarW - 8 && my >= ny && my <= ny + rh;
            if (cur) {
                Theme.panel(ctx, 8, ny, sidebarW - 16, rh, DexAtb.COLOR_ACCENT_DIM, 0.45f);
                Theme.panel(ctx, 8, ny, 3, rh, DexAtb.COLOR_ACCENT, 1f);
            } else if (hov) {
                Theme.panel(ctx, 8, ny, sidebarW - 16, rh, DexAtb.COLOR_BG_PANEL_ALT, 1f);
            }
            Theme.text(ctx, NAV[i], 18, ny + 9, cur ? DexAtb.COLOR_ACCENT : DexAtb.COLOR_TEXT_DIM, false);
            ny += rh + 4;
        }

        Theme.text(ctx, pageTitle(), contentX, 18, DexAtb.COLOR_TEXT, false);
        boolean cx = mx >= width - 36 && mx <= width - 12 && my >= 14 && my <= 38;
        Theme.button(ctx, width - 36, 14, 24, 24, cx, 1f);
        Theme.text(ctx, "X", width - 36 + 8, 14 + 8, DexAtb.COLOR_SILVER, false);

        for (Widget w : widgets) {
            if (w.isVisible()) w.render(ctx, mx, my, delta);
        }

        Theme.GLOBAL_ALPHA = 1f;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mx = event.x();
        double my = event.y();
        int button = event.button();

        int ny = 64;
        for (int i = 0; i < NAV.length; i++) {
            int rh = 30;
            if (mx >= 8 && mx <= sidebarW - 8 && my >= ny && my <= ny + rh) {
                if (i != pageIndex()) DexGui.openPage(i);
                return true;
            }
            ny += rh + 4;
        }
        if (mx >= width - 36 && mx <= width - 12 && my >= 14 && my <= 38) {
            onClose();
            return true;
        }
        for (int i = widgets.size() - 1; i >= 0; i--) {
            Widget w = widgets.get(i);
            if (w.isVisible() && w.contains(mx, my)) {
                if (w.mouseClicked(mx, my, button)) {
                    if (w instanceof TextField tf) setFocus(tf);
                    return true;
                }
            }
        }
        setFocus(null);
        return true;
    }

    private void setFocus(TextField tf) {
        if (focusedField != null) focusedField.setFocused(false);
        focusedField = tf;
        if (tf != null) tf.setFocused(true);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        for (Widget w : widgets) w.mouseReleased(event.x(), event.y(), event.button());
        return true;
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        for (Widget w : widgets) w.mouseDragged(event.x(), event.y(), dx, dy, event.button());
        return true;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        for (Widget w : widgets) w.mouseScrolled(mouseX, mouseY, verticalAmount);
        return false;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (focusedField != null) {
            if (event.key() == GLFW.GLFW_KEY_BACKSPACE) {
                focusedField.backspace();
                return true;
            }
            if (event.key() == GLFW.GLFW_KEY_ESCAPE) {
                setFocus(null);
                return true;
            }
        }
        return super.keyPressed(event);
    }

    @Override
    public boolean charTyped(CharacterEvent event) {
        if (focusedField != null) {
            int codepoint = event.codepoint();
            if (codepoint >= 0 && codepoint <= Character.MAX_VALUE) {
                focusedField.type((char) codepoint);
            }
            return true;
        }
        return super.charTyped(event);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
