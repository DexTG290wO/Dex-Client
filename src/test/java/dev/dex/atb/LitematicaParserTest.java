package dev.dex.atb;

import dev.dex.atb.nbt.Nbt;
import dev.dex.atb.scanner.LitematicaParser;
import dev.dex.atb.scanner.Schematic;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.GZIPInputStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Round-trip tests for the dependency-free NBT and Litematica readers. */
class LitematicaParserTest {
    private static final String[] PALETTE_NAMES = {
            "minecraft:air",
            "minecraft:stone",
            "minecraft:oak_planks",
            "minecraft:cobblestone",
            "minecraft:glass"
    };

    @Test
    void parsesBlocksAndPositions() throws IOException {
        byte[] data = buildSchematic(new int[]{1, 2}, 3);
        // Sanity check that the fixture is actually GZIP-compressed NBT.
        try (GZIPInputStream gz = new GZIPInputStream(new ByteArrayInputStream(data))) {
            assertTrue(gz.read() >= 0);
        }

        Schematic s = LitematicaParser.parse(data);
        assertEquals(2, s.blocks.size(), "stone + oak_planks, air excluded");
        assertEquals(2, s.enclosingSize[0]);
        assertEquals(1, s.enclosingSize[1]);

        Map<String, Integer> byName = new HashMap<>();
        for (Schematic.PlaceableBlock b : s.blocks) byName.merge(b.name(), 1, Integer::sum);
        assertEquals(Integer.valueOf(1), byName.get("minecraft:stone"));
        assertEquals(Integer.valueOf(1), byName.get("minecraft:oak_planks"));

        List<Schematic.PlaceableBlock> sorted = s.blocks.stream()
                .sorted(java.util.Comparator.comparingInt(Schematic.PlaceableBlock::x)).toList();
        assertEquals(0, sorted.get(0).x());
        assertEquals(1, sorted.get(1).x());
    }

    @Test
    void unpacksEntriesAcrossLongBoundary() throws IOException {
        // Five palette entries require 3 bits each. Entry 21 starts at bit 63,
        // so its three bits straddle the end of long[0] and the start of long[1].
        int[] indices = new int[22];
        for (int i = 0; i < indices.length; i++) indices[i] = 1 + (i % 4);

        Schematic s = LitematicaParser.parse(buildSchematic(indices, 5));

        assertEquals(indices.length, s.blocks.size());
        for (int i = 0; i < indices.length; i++) {
            assertEquals(PALETTE_NAMES[indices[i]], s.blocks.get(i).name(), "block " + i);
            assertEquals(i, s.blocks.get(i).x(), "x position " + i);
        }
    }

    @Test
    void usesLitematicaCellOrderAndMinimumTwoBits() throws IOException {
        // Size 2x2x2, palette size 2 => two bits/entry. Linear cell 2 is
        // x=0, z=1, y=0 in Litematica order (x + z*sx + y*sx*sz).
        int[] indices = new int[8];
        indices[2] = 1;
        Schematic s = LitematicaParser.parse(buildSchematic(
                indices, 2, new int[]{2, 2, 2}, new int[]{0, 0, 0}));

        assertEquals(1, s.blocks.size());
        assertEquals(0, s.blocks.get(0).x());
        assertEquals(0, s.blocks.get(0).y());
        assertEquals(1, s.blocks.get(0).z());
    }

    @Test
    void normalizesNegativeSizeToMinimumCorner() throws IOException {
        // Position.x=5 and Size.x=-2 cover x=4..5; local cell zero is x=4.
        int[] indices = {1, 0};
        Schematic s = LitematicaParser.parse(buildSchematic(
                indices, 2, new int[]{-2, 1, 1}, new int[]{5, 0, 0}));

        assertEquals(1, s.blocks.size());
        assertEquals(4, s.blocks.get(0).x());
        assertEquals(0, s.blocks.get(0).y());
        assertEquals(0, s.blocks.get(0).z());
    }

    @Test
    void rejectsNonCompoundRoot() {
        // A root tag of type BYTE (1), with no body needed: readRoot must reject it
        // before attempting to read a compound body.
        byte[] malformedRoot = {Nbt.BYTE};
        assertThrows(IOException.class,
                () -> Nbt.readRoot(new ByteArrayInputStream(malformedRoot)));
    }

    private byte[] buildSchematic(int[] indices, int paletteSize) throws IOException {
        return buildSchematic(indices, paletteSize,
                new int[]{indices.length, 1, 1}, new int[]{0, 0, 0});
    }

    private byte[] buildSchematic(int[] indices, int paletteSize, int[] size, int[] position)
            throws IOException {
        Nbt.Compound root = new Nbt.Compound();
        root.put("Version", new Nbt.IntT(6));
        root.put("MinecraftDataVersion", new Nbt.IntT(3955));

        Nbt.Compound meta = new Nbt.Compound();
        meta.put("EnclosingSize", new Nbt.IntArrayT(new int[]{
                Math.abs(size[0]), Math.abs(size[1]), Math.abs(size[2])
        }));
        meta.put("TotalBlocks", new Nbt.IntT(indices.length));
        root.put("Metadata", meta);

        Nbt.Compound region = new Nbt.Compound();
        region.put("Size", new Nbt.IntArrayT(size));
        region.put("Position", new Nbt.IntArrayT(position));

        Nbt.ListT palette = new Nbt.ListT();
        palette.elemType = Nbt.COMPOUND;
        for (int i = 0; i < paletteSize; i++) {
            Nbt.Compound entry = new Nbt.Compound();
            entry.put("Name", new Nbt.StringT(PALETTE_NAMES[i]));
            palette.value.add(entry);
        }
        region.put("BlockStatePalette", palette);
        region.put("BlockStates", new Nbt.LongArrayT(pack(indices, bitsFor(paletteSize))));

        Nbt.Compound regions = new Nbt.Compound();
        regions.put("r", region);
        root.put("Regions", regions);
        return Nbt.writeGzip(root);
    }

    private static int bitsFor(int paletteSize) {
        return Math.max(2, 32 - Integer.numberOfLeadingZeros(paletteSize - 1));
    }

    /** Packs LSB-first palette indices, including entries straddling a long boundary. */
    private static long[] pack(int[] indices, int bits) {
        long[] states = new long[(indices.length * bits + 63) / 64];
        long mask = (1L << bits) - 1;
        for (int i = 0; i < indices.length; i++) {
            int bitIndex = i * bits;
            int word = bitIndex / 64;
            int offset = bitIndex % 64;
            long value = indices[i] & mask;
            states[word] |= value << offset;
            if (offset + bits > 64) {
                states[word + 1] |= value >>> (64 - offset);
            }
        }
        return states;
    }
}
