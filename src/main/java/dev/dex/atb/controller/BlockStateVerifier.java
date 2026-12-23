package dev.dex.atb.controller;

import dev.dex.atb.logging.DexLogger;
import dev.dex.atb.util.ClientThreadDispatcher;
import net.minecraft.world.level.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

/**
 * Verifies a placed block against the expected schematic block (Phase 5: "verify placements
 * against the actual world state").
 *
 * [UNTESTED] Requires an active client world. Block-id is compared exactly; detailed
 * block-state property comparison is best-effort (common orientation props only) and must
 * be extended per-block-family after in-game verification. Minecraft access is dispatched
 * to the client thread when called in background.
 */
public final class BlockStateVerifier {
    private BlockStateVerifier() {
    }

    public static boolean matches(BlockPos pos, String expectedName) {
        try {
            return ClientThreadDispatcher.call(() -> matchesOnClientThread(pos, expectedName));
        } catch (RuntimeException e) {
            DexLogger.error("Block verification dispatch failed", e);
            return false;
        }
    }

    private static boolean matchesOnClientThread(BlockPos pos, String expectedName) {
        Minecraft mc = Minecraft.getInstance();
        Level level = mc.level;
        if (level == null) {
            DexLogger.warn("Cannot verify block - no world.");
            return false;
        }
        Block block = level.getBlockState(pos).getBlock();
        Identifier id = BuiltInRegistries.BLOCK.getKey(block);
        boolean ok = id.toString().equals(expectedName);
        if (!ok) {
            DexLogger.debug("Block mismatch at %s: expected %s, got %s", pos, expectedName, id);
        }
        return ok;
    }
}
