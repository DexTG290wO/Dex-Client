package dev.dex.atb.server;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Observed auction-house prices per item, used by the purchasing logic to prefer the
 * cheapest valid listing (Phase 6). Populated from in-game observations reported by the
 * user/integration - the mod never scrapes the auction GUI itself.
 */
public final class AuctionPriceIndex {
    private static final Map<String, Integer> BEST = new ConcurrentHashMap<>();

    private AuctionPriceIndex() {
    }

    public static void record(String item, int price) {
        if (price <= 0) return;
        BEST.merge(item, price, Math::min);
    }

    /** Best observed price, or Integer.MAX_VALUE if unknown. */
    public static int bestPrice(String item) {
        return BEST.getOrDefault(item, Integer.MAX_VALUE);
    }

    public static boolean has(String item) {
        return BEST.containsKey(item);
    }
}
