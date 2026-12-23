package dev.dex.atb.server;

import dev.dex.atb.config.ConfigManager;
import dev.dex.atb.logging.DexLogger;
import dev.dex.atb.state.BuildState;

/**
 * Enforces the DonutSMP purchasing rules (Phase 6):
 *  - max budget 500,000, exact required quantities, cheapest valid listing preferred,
 *  - max listing threshold 1,000,000,
 *  - explicit confirmation before EVERY purchase,
 *  - stop immediately when the budget is insufficient.
 *
 * A per-session remaining budget is tracked here (not persisted to config).
 */
public final class PurchaseManager {
    private static int sessionRemaining = -1;

    private PurchaseManager() {
    }

    /** Call when a build/session starts to (re)initialise the budget. */
    public static void resetSession() {
        sessionRemaining = ConfigManager.get().material.maxBudget;
        DexLogger.info("Purchase session budget reset to %d", sessionRemaining);
    }

    public static int remaining() {
        if (sessionRemaining < 0) sessionRemaining = ConfigManager.get().material.maxBudget;
        return sessionRemaining;
    }

    /**
     * Attempt to buy one listing.
     * @param userConfirmed must be true for every purchase (per-action confirmation).
     * @return true if the buy command was issued.
     */
    public static boolean tryPurchase(String item, int price, int qty, boolean userConfirmed) {
        var m = ConfigManager.get().material;

        if (item == null || item.isBlank() || qty <= 0 || price < 0) {
            DexLogger.warn("Purchase blocked - invalid item, quantity, or price.");
            return false;
        }
        if (!ServerAdapter.isArmed()) {
            DexLogger.warn("Purchase blocked - server automation disarmed.");
            return false;
        }
        if (price > m.maxListingThreshold) {
            DexLogger.warn("Purchase skipped - price %d exceeds threshold %d (%s).", price, m.maxListingThreshold, item);
            return false;
        }
        // Per-action confirmation is a hard safety invariant, even if a hand-edited
        // config tries to disable MaterialConfig.requireConfirmation.
        if (!userConfirmed) {
            DexLogger.info("Purchase of %s x%d @ %d requires explicit confirmation - skipped.", item, qty, price);
            BuildState.get().orderStatus = "Awaiting confirmation";
            return false;
        }
        if (price > remaining()) {
            DexLogger.warn("STOP - price %d exceeds remaining budget %d.", price, remaining());
            BuildState.get().orderStatus = "Budget exhausted";
            if (m.stopOnInsufficientBudget) {
                BuildState.get().status = BuildState.Status.WAITING_MATERIALS;
            }
            return false;
        }

        // Do not invent DonutSMP's buy syntax. A blank template disables execution;
        // the user must supply the exact command observed/confirmed for the server.
        String template = ConfigManager.get().server.buyTemplate;
        if (template == null || template.isBlank()) {
            DexLogger.warn("Purchase blocked - verified buy command template is not configured.");
            BuildState.get().orderStatus = "Buy syntax required";
            return false;
        }
        String command = template
                .replace("{item}", item)
                .replace("{qty}", Integer.toString(qty))
                .replace("{price}", Integer.toString(price));
        if (!ServerAdapter.sendCommand(command)) {
            BuildState.get().orderStatus = "Command not sent";
            return false;
        }

        // This records that the command was issued, not that the server confirmed a sale.
        sessionRemaining -= price;
        BuildState.get().orderStatus = "Buy command sent: " + item + " x" + qty;
        DexLogger.info("Buy command sent for %s x%d @ %d. Remaining budget %d; server confirmation not observed.",
                item, qty, price, remaining());
        return true;
    }
}
