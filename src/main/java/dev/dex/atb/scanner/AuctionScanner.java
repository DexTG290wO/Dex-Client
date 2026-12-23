package dev.dex.atb.scanner;

import dev.dex.atb.config.ConfigManager;
import dev.dex.atb.logging.DexLogger;
import dev.dex.atb.server.AuctionPriceIndex;
import dev.dex.atb.server.ServerAdapter;

import java.util.Map;

/**
 * DonutSMP auction-house price scanning (Phase 4.A / 6). Sends /ah and records observed
 * listing prices into a price index.
 *
 * [UNTESTED] Real price extraction requires observing the server's /ah response in-game;
 * this class only issues the command (when armed) and stores any prices the user reports.
 * It never invents slot IDs or clicks auction GUI slots.
 */
public final class AuctionScanner {
    private AuctionScanner() {
    }

    public static void scan(Map<String, Integer> missing) {
        if (!ServerAdapter.isArmed()) {
            DexLogger.warn("AuctionScanner: server automation disarmed - skipping.");
            return;
        }
        String ah = ConfigManager.get().server.ahCommand;
        dev.dex.atb.server.ServerAdapter.sendCommand(ah);
        DexLogger.info("Requested /ah for %d missing material types (prices observed in-game).", missing.size());
    }

    /** Called by the user/integration after observing a listing. */
    public static void recordPrice(String item, int price) {
        AuctionPriceIndex.record(item, price);
    }
}
