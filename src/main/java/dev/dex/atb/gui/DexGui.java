package dev.dex.atb.gui;

import dev.dex.atb.gui.screens.BuildControllerScreen;
import dev.dex.atb.gui.screens.BuildScannerScreen;
import dev.dex.atb.gui.screens.DexScreen;
import dev.dex.atb.gui.screens.GeneralScreen;
import dev.dex.atb.gui.screens.HudScreen;
import dev.dex.atb.gui.screens.LogScreen;
import dev.dex.atb.gui.screens.MainDashboardScreen;
import dev.dex.atb.gui.screens.MaterialScreen;
import dev.dex.atb.logging.DexLogger;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

/**
 * Screen navigation hub. Maps page indices to concrete {@link DexScreen} instances and
 * toggles the whole UI from the Right-Shift keybinding.
 */
public final class DexGui {
    public static final int PAGE_DASHBOARD = 0;
    public static final int PAGE_SCANNER = 1;
    public static final int PAGE_CONTROLLER = 2;
    public static final int PAGE_MATERIAL = 3;
    public static final int PAGE_HUD = 4;
    public static final int PAGE_GENERAL = 5;
    public static final int PAGE_LOG = 6;

    private DexGui() {
    }

    public static void init() {
        DexLogger.debug("DexGui initialised (lazy screen construction).");
    }

    public static void toggle() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen instanceof DexScreen) {
            mc.setScreen(null);
        } else {
            openPage(PAGE_DASHBOARD);
        }
    }

    public static void openPage(int i) {
        Minecraft mc = Minecraft.getInstance();
        Screen s;
        switch (i) {
            case PAGE_SCANNER -> s = new BuildScannerScreen();
            case PAGE_CONTROLLER -> s = new BuildControllerScreen();
            case PAGE_MATERIAL -> s = new MaterialScreen();
            case PAGE_HUD -> s = new HudScreen();
            case PAGE_GENERAL -> s = new GeneralScreen();
            case PAGE_LOG -> s = new LogScreen();
            case PAGE_DASHBOARD -> s = new MainDashboardScreen();
            default -> s = new MainDashboardScreen();
        }
        mc.setScreen(s);
    }

    public static boolean isOpen() {
        return Minecraft.getInstance().screen instanceof DexScreen;
    }
}
