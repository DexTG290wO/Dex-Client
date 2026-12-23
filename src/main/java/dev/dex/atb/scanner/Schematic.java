package dev.dex.atb.scanner;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Decoded Litematica schematic in world coordinates.
 * A {@link PlaceableBlock} is a single non-air block with its block-state properties.
 */
public class Schematic {
    public int version = 0;
    public int minecraftDataVersion = 0;
    public int[] enclosingSize = {0, 0, 0}; // x, y, z
    public int totalBlocks = 0;
    public final List<PlaceableBlock> blocks = new ArrayList<>();

    public int layerCount() {
        int min = Integer.MAX_VALUE, max = Integer.MIN_VALUE;
        for (PlaceableBlock b : blocks) {
            if (b.isAir()) continue;
            if (b.y < min) min = b.y;
            if (b.y > max) max = b.y;
        }
        return (min == Integer.MAX_VALUE) ? 0 : (max - min + 1);
    }

    public record PlaceableBlock(String name, Map<String, String> properties, int x, int y, int z) {
        public boolean isAir() {
            return name == null || name.equals("minecraft:air") || name.equals("air");
        }
    }
}
