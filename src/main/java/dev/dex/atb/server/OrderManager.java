package dev.dex.atb.server;

import dev.dex.atb.config.ConfigManager;
import dev.dex.atb.logging.DexLogger;

/** Builds and sends /order commands from the configured template (Phase 6). */
public final class OrderManager {
    private OrderManager() {
    }

    /** Order an exact required quantity of an item. Gated by ServerAdapter. */
    public static void order(String item, int qty) {
        if (qty <= 0) return;
        if (!ServerAdapter.isArmed()) {
            DexLogger.warn("Order not sent - server automation disarmed: %s x%d", item, qty);
            return;
        }
        var s = ConfigManager.get().server;
        if (s.orderTemplate == null || s.orderTemplate.isBlank()) {
            DexLogger.warn("Order blocked - verified order command template is not configured.");
            return;
        }
        String cmd = s.orderTemplate
                .replace("{item}", item)
                .replace("{qty}", Integer.toString(qty));
        // [UNTESTED] Server response ("order placed" / "insufficient funds") must be
        // observed in-game; we cannot parse the DonutSMP GUI/confirmation here.
        if (!ServerAdapter.sendCommand(cmd)) {
            DexLogger.warn("Order command was not sent for %s x%d.", item, qty);
            return;
        }
        DexLogger.info("Order command sent for %s x%d via %s", item, qty, cmd);
    }
}
