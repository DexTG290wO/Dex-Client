package dev.dex.atb.scanner;

import dev.dex.atb.logging.DexLogger;
import dev.dex.atb.scanner.Schematic.PlaceableBlock;
import dev.dex.atb.util.ClientThreadDispatcher;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;

/**
 * Compares the actual world against the loaded schematic relative to a build origin.
 * [UNTESTED] Requires an active client world. The origin (where the schematic's (0,0,0)
 * maps in the world) must be supplied; a persistent origin will be added to config in a
 * later pass. Minecraft access is dispatched to the client thread when called in background.
 */
public final class WorldScanner {
    private WorldScanner() {
    }

    public static List<PlaceableBlock> findMismatches(BlockPos origin) {
        try {
            return ClientThreadDispatcher.call(() -> findMismatchesOnClientThread(origin));
        } catch (RuntimeException e) {
            DexLogger.error("World scan dispatch failed", e);
            return new ArrayList<>();
        }
    }

    private static List<PlaceableBlock> findMismatchesOnClientThread(BlockPos origin) {
        List<PlaceableBlock> mismatches = new ArrayList<>();
        if (origin == null) return mismatches;
        Minecraft mc = Minecraft.getInstance();
        Level level = mc.level;
        Schematic schematic = BuildScanner.getInstance().getSchematic();
        if (level == null || schematic == null) return mismatches;

        for (PlaceableBlock b : schematic.blocks) {
            BlockPos wp = origin.add(b.x(), b.y(), b.z());
            Identifier id = BuiltInRegistries.BLOCK.getKey(level.getBlockState(wp).getBlock());
            if (!id.toString().equals(b.name())) {
                mismatches.add(b);
            }
        }
        DexLogger.info("World scan: %d mismatches vs schematic at origin %s", mismatches.size(), origin);
        return mismatches;
    }
}
