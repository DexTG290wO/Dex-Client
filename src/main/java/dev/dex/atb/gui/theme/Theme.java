package dev.dex.atb.gui.theme;

import dev.dex.atb.DexAtb;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

/**
 * Neon-purple / silver dark theme drawing helpers.
 *
 * <p>A single global alpha multiplier is applied so the whole screen can fade in/out
 * during open/close transitions. Widgets draw through these helpers and therefore
 * inherit the animation alpha automatically.</p>
 */
public final class Theme {
    /** Global alpha applied to every draw call (0..1). Set per-frame by DexScreen. */
    public static float GLOBAL_ALPHA = 1.0f;

    private Theme() {
    }

    public static int withAlpha(int argb, float a) {
        float alpha = Math.max(0f, Math.min(1f, a)) * GLOBAL_ALPHA;
        int a8 = (int) (alpha * 255f) & 0xFF;
        return (argb & 0x00FFFFFF) | (a8 << 24);
    }

    public static void panel(GuiGraphics ctx, int x, int y, int w, int h, int color, float alpha) {
        ctx.fill(x, y, x + w, y + h, withAlpha(color, alpha));
    }

    public static void border(GuiGraphics ctx, int x, int y, int w, int h, int color, float alpha) {
        int a = withAlpha(color, alpha);
        ctx.fill(x, y, x + w, y + 1, a);
        ctx.fill(x, y + h - 1, x + w, y + h, a);
        ctx.fill(x, y, x + 1, y + h, a);
        ctx.fill(x + w - 1, y, x + w, y + h, a);
    }

    public static void text(GuiGraphics ctx, String s, int x, int y, int color, boolean shadow) {
        ctx.drawString(Minecraft.getInstance().font, Component.literal(s), x, y, color, shadow);
    }

    public static void text(GuiGraphics ctx, Component t, int x, int y, int color, boolean shadow) {
        ctx.drawString(Minecraft.getInstance().font, t, x, y, color, shadow);
    }

    public static int textWidth(String s) {
        return Minecraft.getInstance().font.width(s);
    }

    public static int textHeight() {
        return Minecraft.getInstance().font.lineHeight;
    }

    public static void button(GuiGraphics ctx, int x, int y, int w, int h, boolean hovered, float alpha) {
        panel(ctx, x, y, w, h, hovered ? DexAtb.COLOR_BG_PANEL_ALT : DexAtb.COLOR_BG_PANEL, alpha);
        border(ctx, x, y, w, h, hovered ? DexAtb.COLOR_ACCENT : DexAtb.COLOR_BORDER, alpha);
    }
}
