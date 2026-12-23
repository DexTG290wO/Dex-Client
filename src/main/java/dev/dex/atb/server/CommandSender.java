package dev.dex.atb.server;

import dev.dex.atb.logging.DexLogger;
import dev.dex.atb.util.ClientThreadDispatcher;
import net.minecraft.client.Minecraft;

/**
 * Sends a chat command exactly as the player could type it. No packet crafting,
 * no spoofing, no protocol manipulation - just the normal command channel.
 * Minecraft access is dispatched to the client thread when called in background.
 */
public final class CommandSender {
    private CommandSender() {
    }

    /** Package-private: external callers must use {@link ServerAdapter#sendCommand(String)}. */
    static boolean send(String command) {
        if (command == null || command.isBlank()) {
            DexLogger.warn("Command not sent - empty command.");
            return false;
        }
        String cmd = stripSlash(command);
        try {
            return ClientThreadDispatcher.call(() -> sendOnClientThread(cmd));
        } catch (RuntimeException e) {
            DexLogger.error("Command dispatch failed: /" + cmd, e);
            return false;
        }
    }

    private static boolean sendOnClientThread(String cmd) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.getConnection() == null) {
            DexLogger.warn("Command not sent - player not in a world: /%s", cmd);
            return false;
        }
        mc.getConnection().sendCommand(cmd);
        DexLogger.info("Command sent: /%s", cmd);
        return true;
    }

    private static String stripSlash(String c) {
        return c.startsWith("/") ? c.substring(1) : c;
    }
}
