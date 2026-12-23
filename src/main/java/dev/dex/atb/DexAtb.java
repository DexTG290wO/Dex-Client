package dev.dex.atb;

/**
 * Global constants for Dex ATB: mod identity and the neon-purple / silver dark palette.
 * Colors are packed 0xAARRGGBB to match Minecraft's rendering helpers.
 */
public final class DexAtb {
    public static final String MOD_ID = "dex_atb";
    public static final String MOD_NAME = "Dex ATB";

    // --- Neon purple + silver dark palette (0xAARRGGBB) ---
    public static final int COLOR_BG_BASE = 0xFF12101A;
    public static final int COLOR_BG_PANEL = 0xFF1B1726;
    public static final int COLOR_BG_PANEL_ALT = 0xFF221D33;
    public static final int COLOR_ACCENT = 0xFF9B5CFF;        // neon purple
    public static final int COLOR_ACCENT_DIM = 0xFF6B3FB0;
    public static final int COLOR_ACCENT_SOFT = 0x339B5CFF;   // translucent accent (alpha 0x33)
    public static final int COLOR_SILVER = 0xFFC8C8D4;
    public static final int COLOR_SILVER_DIM = 0xFF8A8A99;
    public static final int COLOR_TEXT = 0xFFEDEDF5;
    public static final int COLOR_TEXT_DIM = 0xFF9A9AAE;
    public static final int COLOR_OK = 0xFF4BE08A;
    public static final int COLOR_WARN = 0xFFFFC857;
    public static final int COLOR_ERROR = 0xFFFF5C7A;
    public static final int COLOR_BORDER = 0xFF3A3350;

    private DexAtb() {
    }
}
