package dev.dex.atb.controller;

import dev.dex.atb.scanner.LayerPlanner;
import dev.dex.atb.scanner.Schematic;
import net.minecraft.core.BlockPos;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Converts a schematic layer into an ordered queue of placement tasks, deriving a
 * suggested rotation from block-state properties (e.g. "facing"). Pure logic.
 */
public final class PlacementPlanner {
    public record PlacementTask(BlockPos pos, String blockName, Map<String, String> properties, int rotation) {
    }

    private PlacementPlanner() {
    }

    public static List<PlacementTask> planLayer(LayerPlanner.Layer layer) {
        List<PlacementTask> out = new ArrayList<>();
        for (Schematic.PlaceableBlock b : layer.blocks()) {
            out.add(new PlacementTask(
                    new BlockPos(b.x(), b.y(), b.z()),
                    b.name(),
                    b.properties(),
                    rotationFromProps(b.properties())));
        }
        return out;
    }

    /** Maps a "facing" property to a 0..3 rotation index (north/east/south/west). */
    public static int rotationFromProps(Map<String, String> props) {
        String f = props.get("facing");
        if (f == null) return 0;
        return switch (f) {
            case "east" -> 1;
            case "south" -> 2;
            case "west" -> 3;
            default -> 0; // north
        };
    }
}
