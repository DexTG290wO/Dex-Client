package dev.dex.atb.controller;

import dev.dex.atb.logging.DexLogger;
import dev.dex.atb.util.ClientThreadDispatcher;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

/**
 * Ensures the required building item is selected in the player's main hand before placing.
 * [UNTESTED] Requires an active client player. Minecraft access is dispatched to the client
 * thread when called in background.
 */
public final class InventoryManager {
    private InventoryManager() {
    }

    /** @return true if the item is now in the main hand (or already was). */
    public static boolean ensureInHand(String blockName) {
        try {
            return ClientThreadDispatcher.call(() -> ensureInHandOnClientThread(blockName));
        } catch (RuntimeException e) {
            DexLogger.error("Inventory selection dispatch failed", e);
            return false;
        }
    }

    private static boolean ensureInHandOnClientThread(String blockName) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) {
            DexLogger.warn("Cannot manage inventory - no player.");
            return false;
        }
        ItemStack held = mc.player.getMainHandItem();
        if (!held.isEmpty() && idOf(held).equals(blockName)) return true;

        Inventory inventory = mc.player.getInventory();
        for (int slot = 0; slot < Inventory.INVENTORY_SIZE; slot++) {
            ItemStack stack = inventory.getItem(slot);
            if (!stack.isEmpty() && idOf(stack).equals(blockName)) {
                inventory.setSelectedSlot(slot);
                return true;
            }
        }
        DexLogger.warn("Required item not in inventory: %s", blockName);
        return false;
    }

    private static String idOf(ItemStack stack) {
        Identifier id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        return id.toString();
    }
}
