package dev.dex.atb;

import dev.dex.atb.config.ConfigManager;
import dev.dex.atb.gui.DexGui;
import dev.dex.atb.hud.HudRenderer;
import dev.dex.atb.keybinding.Keybindings;
import dev.dex.atb.logging.DexLogger;
import dev.dex.atb.util.ClientThreadDispatcher;
import dev.dex.atb.util.ThreadPools;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;

/**
 * Dex ATB client entry point. Wires up logging, config, thread pools, keybindings,
 * the GUI manager and the HUD renderer, then tears down pools cleanly on shutdown.
 */
public class DexAtbClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        DexLogger.init();
        ConfigManager.load();
        ThreadPools.init();
        ClientThreadDispatcher.register();
        Keybindings.register();
        DexGui.init();
        HudRenderer.register();

        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> {
            ThreadPools.shutdown();
            ClientThreadDispatcher.shutdown();
            DexLogger.info("Dex ATB client stopping - thread pools and dispatcher shut down.");
        });

        DexLogger.info("%s v%s initialised.", DexAtb.MOD_NAME, "0.1.0");
    }
}
