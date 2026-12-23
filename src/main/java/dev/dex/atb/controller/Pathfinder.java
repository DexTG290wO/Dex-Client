package dev.dex.atb.controller;

import dev.dex.atb.logging.DexLogger;
import dev.dex.atb.util.ClientThreadDispatcher;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Queue;
import java.util.Set;

/**
 * Bounded BFS reachability check from the player to a target block within a radius.
 * [UNTESTED] Requires an active client world. Treats air as passable; this is a coarse
 * walkability heuristic and must be refined after in-game checks. The bounded search runs
 * on the client thread because it reads world state.
 */
public final class Pathfinder {
    private Pathfinder() {
    }

    public static boolean reachable(BlockPos target, int radius) {
        try {
            return ClientThreadDispatcher.call(() -> reachableOnClientThread(target, radius));
        } catch (RuntimeException e) {
            DexLogger.error("Pathfinding dispatch failed", e);
            return false;
        }
    }

    private static boolean reachableOnClientThread(BlockPos target, int radius) {
        Minecraft mc = Minecraft.getInstance();
        Level level = mc.level;
        if (level == null || mc.player == null || target == null || radius < 1) return false;
        BlockPos start = mc.player.blockPosition();
        if (distanceSquared(start, target) > (long) radius * radius) return false;

        Queue<BlockPos> q = new ArrayDeque<>();
        Set<BlockPos> seen = new HashSet<>();
        q.add(start);
        seen.add(start);
        int steps = 0;
        int maxSteps = radius * radius * radius * 4;
        while (!q.isEmpty() && steps++ < maxSteps) {
            BlockPos cur = q.poll();
            if (cur.equals(target)) return true;
            for (int dx = -1; dx <= 1; dx++)
                for (int dy = -1; dy <= 1; dy++)
                    for (int dz = -1; dz <= 1; dz++) {
                        if (dx == 0 && dy == 0 && dz == 0) continue;
                        BlockPos n = cur.add(dx, dy, dz);
                        if (seen.contains(n)) continue;
                        if (distanceSquared(n, start) > (long) radius * radius) continue;
                        if (!level.getBlockState(n).isAir()) continue;
                        seen.add(n);
                        q.add(n);
                    }
        }
        return false;
    }

    private static long distanceSquared(BlockPos a, BlockPos b) {
        long dx = (long) a.getX() - b.getX();
        long dy = (long) a.getY() - b.getY();
        long dz = (long) a.getZ() - b.getZ();
        return dx * dx + dy * dy + dz * dz;
    }
}
