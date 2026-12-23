package dev.dex.atb;

import dev.dex.atb.scanner.LayerPlanner;
import dev.dex.atb.scanner.MaterialOptimizer;
import dev.dex.atb.scanner.MissingMaterialCalculator;
import dev.dex.atb.scanner.SafeSubstitution;
import dev.dex.atb.scanner.Schematic;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ScannerLogicTest {

    private Schematic simpleSchematic() {
        Schematic s = new Schematic();
        s.blocks.add(new Schematic.PlaceableBlock("minecraft:stone", Map.of(), 0, 0, 0));
        s.blocks.add(new Schematic.PlaceableBlock("minecraft:stone", Map.of(), 0, 0, 1));
        s.blocks.add(new Schematic.PlaceableBlock("minecraft:oak_planks", Map.of(), 0, 1, 0));
        s.blocks.add(new Schematic.PlaceableBlock("minecraft:air", Map.of(), 5, 5, 5)); // excluded
        return s;
    }

    @Test
    void aggregatesAndComputesMissing() {
        Schematic s = simpleSchematic();
        Map<String, Integer> required = MaterialOptimizer.aggregate(s);
        assertEquals(2, required.get("minecraft:stone"));
        assertEquals(1, required.get("minecraft:oak_planks"));
        assertTrue(!required.containsKey("minecraft:air"));

        Map<String, Integer> have = Map.of("minecraft:stone", 1);
        Map<String, Integer> missing = MissingMaterialCalculator.compute(required, have);
        assertEquals(1, missing.get("minecraft:stone"));
        assertEquals(1, missing.get("minecraft:oak_planks"));
        assertEquals(2, MissingMaterialCalculator.totalMissing(missing));
    }

    @Test
    void plansLayersBottomToTop() {
        Schematic s = simpleSchematic();
        assertEquals(2, s.layerCount());
        List<LayerPlanner.Layer> layers = LayerPlanner.plan(s, true);
        assertEquals(2, layers.size());
        assertEquals(0, layers.get(0).y());
        assertEquals(1, layers.get(1).y());
        assertEquals(2, layers.get(0).blocks().size()); // two stone at y=0
    }

    @Test
    void substitutionIsConservativeByDefault() {
        // No verified substitutions registered -> never substitutes.
        assertNull(SafeSubstitution.resolve("minecraft:stone", Set.of("minecraft:oak_planks")));
        assertEquals("minecraft:stone",
                SafeSubstitution.resolve("minecraft:stone", Set.of("minecraft:stone")));

        SafeSubstitution.registerVerified("minecraft:redstone", "minecraft:redstone");
        assertEquals("minecraft:redstone",
                SafeSubstitution.resolve("minecraft:redstone", Set.of("minecraft:redstone")));
    }
}
