package dev.dex.atb.scanner;

import dev.dex.atb.logging.DexLogger;
import dev.dex.atb.util.ClientThreadDispatcher;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

import java.util.HashMap;
import java.util.Map;

/**
 * Counts the player's current inventory by item registry id.
 * [UNTESTED] Requires an active client player. Minecraft access is dispatched to the client
 * thread when this method is called from a background scanner.
 */
public final class InventoryScanner {
    private InventoryScanner() {
    }

    public static Map<String, Integer> countInventory() {
        try {
            return ClientThreadDispatcher.call(InventoryScanner::countInventoryOnClientThread);
        } catch (RuntimeException e) {
            DexLogger.error("Inventory scan dispatch failed", e);
            return new HashMap<>();
        }
    }

    private static Map<String, Integer> countInventoryOnClientThread() {
        Map<String, Integer> counts = new HashMap<>();
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) {
            DexLogger.warn("InventoryScanner: no player.");
            return counts;
        }
        var inventory = mc.player.getInventory();
        // Container slots include the main inventory, armor and off-hand without relying on
        // mapping-specific list field names.
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            ItemStack stack = inventory.getItem(slot);
            if (stack.isEmpty()) continue;
            Identifier id = BuiltInRegistries.ITEM.getKey(stack.getItem());
            counts.merge(id.toString(), stack.getCount(), Integer::sum);
        }
        return counts;
    }
}
