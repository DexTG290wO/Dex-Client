package dev.dex.atb.scanner;

import dev.dex.atb.logging.DexLogger;
import dev.dex.atb.nbt.Nbt;
import dev.dex.atb.scanner.Schematic.PlaceableBlock;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Reads Litematica {@code .litematic} files (GZIP + NBT) into a {@link Schematic}.
 *
 * <p>The format uses a {@code Regions} compound (with {@code Sub Regions} accepted as a legacy
 * fallback). Each region has signed {@code Position}/{@code Size}, a {@code BlockStatePalette},
 * and a packed {@code BlockStates} long array. Entries use at least two bits, are LSB-first, and
 * may straddle two longs. The cell index is {@code x + z * sizeX + y * sizeX * sizeZ}.</p>
 *
 * <p>Signed sizes are normalized to the minimum corner, matching Litematica's placement logic.
 * This class is pure logic (no Minecraft dependency) and is covered by unit tests.</p>
 */
public final class LitematicaParser {
    private LitematicaParser() {
    }

    public static Schematic parse(Path file) throws IOException {
        try (InputStream in = Files.newInputStream(file)) {
            return parse(in);
        }
    }

    public static Schematic parse(byte[] data) throws IOException {
        return parse(new java.io.ByteArrayInputStream(data));
    }

    public static Schematic parse(InputStream in) throws IOException {
        Nbt.Compound root = Nbt.readGzip(in);
        Schematic s = new Schematic();
        s.version = root.getInt("Version");
        s.minecraftDataVersion = root.getInt("MinecraftDataVersion");

        Nbt.Compound meta = root.getCompound("Metadata");
        if (meta != null) {
            int[] enc = meta.getIntArray("EnclosingSize");
            if (enc.length == 3) s.enclosingSize = enc;
            s.totalBlocks = meta.getInt("TotalBlocks");
        }

        Nbt.Compound regions = root.getCompound("Regions");
        if (regions == null) regions = root.getCompound("Sub Regions"); // legacy fallback
        if (regions != null) {
            for (Map.Entry<String, Nbt.Tag> e : regions.value.entrySet()) {
                if (e.getValue() instanceof Nbt.Compound region) {
                    decodeRegion(s, region);
                }
            }
        }
        DexLogger.info("Parsed schematic: %d blocks across %dx%dx%d.", s.blocks.size(),
                s.enclosingSize[0], s.enclosingSize[1], s.enclosingSize[2]);
        return s;
    }

    private static void decodeRegion(Schematic s, Nbt.Compound region) throws IOException {
        int[] size = region.getIntArray("Size");
        int[] pos = region.getIntArray("Position");
        if (size.length != 3 || pos.length != 3) {
            throw new IOException("Litematica region requires Position and Size int arrays");
        }

        // Litematica treats a negative size as extending towards negative coordinates. The
        // container always starts at the minimum corner, not necessarily at Position.
        int[] origin = new int[3];
        int[] dimensions = new int[3];
        for (int axis = 0; axis < 3; axis++) {
            if (size[axis] == 0) throw new IOException("Litematica region has a zero dimension");
            long end = pos[axis] + (size[axis] >= 0 ? size[axis] - 1L : size[axis] + 1L);
            long min = Math.min(pos[axis], end);
            long max = Math.max(pos[axis], end);
            if (min < Integer.MIN_VALUE || max > Integer.MAX_VALUE) {
                throw new IOException("Litematica region exceeds integer coordinates");
            }
            origin[axis] = (int) min;
            long length = max - min + 1L;
            if (length <= 0 || length > Integer.MAX_VALUE) {
                throw new IOException("Invalid Litematica region dimension");
            }
            dimensions[axis] = (int) length;
        }

        long volume = (long) dimensions[0] * dimensions[1] * dimensions[2];
        if (volume <= 0 || volume > Integer.MAX_VALUE) {
            throw new IOException("Litematica region is too large");
        }
        int sx = dimensions[0], sy = dimensions[1], sz = dimensions[2];
        int total = (int) volume;

        // Palette: Litematica reserves air as palette id 0 and uses at least two bits/entry.
        List<PlaceableBlock> palette = new ArrayList<>();
        Nbt.ListT palList = region.getList("BlockStatePalette");
        if (palList != null) {
            for (Nbt.Tag t : palList.value) {
                if (t instanceof Nbt.Compound c) {
                    String name = c.getString("Name");
                    Map<String, String> props = new LinkedHashMap<>();
                    Nbt.Compound propsC = c.getCompound("Properties");
                    if (propsC != null) {
                        for (Map.Entry<String, Nbt.Tag> pe : propsC.value.entrySet()) {
                            if (pe.getValue() instanceof Nbt.StringT st) props.put(pe.getKey(), st.value);
                        }
                    }
                    palette.add(new PlaceableBlock(name, props, 0, 0, 0));
                }
            }
        }
        if (palette.isEmpty()) throw new IOException("Litematica region has an empty palette");

        long[] states = region.getLongArray("BlockStates");
        int bits = Math.max(2, 32 - Integer.numberOfLeadingZeros(palette.size() - 1));
        long requiredWords = ((long) total * bits + 63L) / 64L;
        if (states.length < requiredWords) {
            throw new IOException("Litematica BlockStates array is shorter than the region volume");
        }
        long mask = (1L << bits) - 1L;

        for (int i = 0; i < total; i++) {
            long bitIndex = (long) i * bits;
            int word = (int) (bitIndex / 64L);
            int off = (int) (bitIndex % 64L);
            long val;
            if (off + bits <= 64) {
                val = (states[word] >>> off) & mask;
            } else {
                int low = 64 - off;
                long a = states[word] >>> off;
                long b = (word + 1 < states.length)
                        ? states[word + 1] & ((1L << (bits - low)) - 1L)
                        : 0L;
                val = (a | (b << low)) & mask;
            }

            if (val < 0 || val >= palette.size()) {
                throw new IOException("Litematica palette index out of bounds at cell " + i);
            }
            PlaceableBlock pb = palette.get((int) val);
            if (pb.isAir()) continue;

            // x is fastest, then z, then y: x + z*sx + y*sx*sz.
            int lx = i % sx;
            int lz = (i / sx) % sz;
            int ly = i / (sx * sz);
            s.blocks.add(new PlaceableBlock(pb.name(), pb.properties(),
                    origin[0] + lx, origin[1] + ly, origin[2] + lz));
        }
    }
}
