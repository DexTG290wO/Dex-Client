package dev.dex.atb.scanner;

import java.util.HashMap;
import java.util.Map;

/**
 * Computes the materials still missing to build a schematic, given what the player has.
 * Pure logic, unit-tested.
 */
public final class MissingMaterialCalculator {
    private MissingMaterialCalculator() {
    }

    /**
     * @param required  block name -> count needed (e.g. from {@link MaterialOptimizer#aggregate})
     * @param available block name -> count on hand / in storage
     * @return block name -> still needed (only positive deltas)
     */
    public static Map<String, Integer> compute(Map<String, Integer> required, Map<String, Integer> available) {
        Map<String, Integer> missing = new HashMap<>();
        for (Map.Entry<String, Integer> e : required.entrySet()) {
            int need = e.getValue();
            int have = available.getOrDefault(e.getKey(), 0);
            int delta = need - have;
            if (delta > 0) missing.put(e.getKey(), delta);
        }
        return missing;
    }

    /** Total number of individual blocks still missing. */
    public static long totalMissing(Map<String, Integer> missing) {
        long sum = 0;
        for (int v : missing.values()) sum += v;
        return sum;
    }
}
