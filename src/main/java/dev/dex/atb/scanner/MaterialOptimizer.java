package dev.dex.atb.scanner;

import java.util.HashMap;
import java.util.Map;

/**
 * Aggregates a schematic into per-block-type totals (stacks of identical blocks),
 * and can merge an inventory count in. Pure logic, unit-tested.
 */
public final class MaterialOptimizer {
    private MaterialOptimizer() {
    }

    public static Map<String, Integer> aggregate(Schematic schematic) {
        Map<String, Integer> totals = new HashMap<>();
        for (Schematic.PlaceableBlock b : schematic.blocks) {
            if (b.isAir()) continue;
            totals.merge(b.name(), 1, Integer::sum);
        }
        return totals;
    }

    /** required - alreadyOwned, dropping non-positive entries. */
    public static Map<String, Integer> netRequirement(Map<String, Integer> required, Map<String, Integer> owned) {
        Map<String, Integer> out = new HashMap<>();
        for (Map.Entry<String, Integer> e : required.entrySet()) {
            int delta = e.getValue() - owned.getOrDefault(e.getKey(), 0);
            if (delta > 0) out.put(e.getKey(), delta);
        }
        return out;
    }
}
