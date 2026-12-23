package dev.dex.atb.scanner;

import dev.dex.atb.scanner.Schematic.PlaceableBlock;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Groups schematic blocks into Y layers and orders them bottom-to-top (or top-to-bottom).
 * One full layer is completed before the next begins (Phase 5 rule).
 * Pure logic, unit-tested.
 */
public final class LayerPlanner {
    public record Layer(int y, List<PlaceableBlock> blocks) {
    }

    private LayerPlanner() {
    }

    public static List<Layer> plan(Schematic schematic, boolean bottomToTop) {
        Map<Integer, List<PlaceableBlock>> byY = new TreeMap<>();
        for (PlaceableBlock b : schematic.blocks) {
            if (b.isAir()) continue;
            byY.computeIfAbsent(b.y(), k -> new ArrayList<>()).add(b);
        }
        List<Layer> layers = new ArrayList<>();
        for (Map.Entry<Integer, List<PlaceableBlock>> e : byY.entrySet()) {
            layers.add(new Layer(e.getKey(), e.getValue()));
        }
        if (!bottomToTop) Collections.reverse(layers);
        return layers;
    }
}
