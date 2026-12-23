package dev.dex.atb.server;

import dev.dex.atb.config.ConfigManager;
import dev.dex.atb.logging.DexLogger;

/**
 * Compliance gate for all DonutSMP automation.
 *
 * No command leaves the client unless {@link #isArmed()} is true, which requires BOTH
 * the module to be enabled AND the user to have confirmed the server's rules permit
 * this automation (ServerConfig.rulesConfirmed). There is deliberately no code path
 * that bypasses this check. No anti-cheat evasion, packet spoofing, or exploit behaviour
 * exists anywhere in this module.
 */
public final class ServerAdapter {
    private ServerAdapter() {
    }

    public static boolean isArmed() {
        var s = ConfigManager.get().server;
        return s.enabled && s.rulesConfirmed;
    }

    public static boolean sendCommand(String command) {
        if (command == null || command.isBlank()) {
            DexLogger.warn("Server automation ignored an empty command.");
            return false;
        }
        if (!isArmed()) {
            DexLogger.warn("Server automation DISARMED - ignored command: %s", command);
            return false;
        }
        return CommandSender.send(command);
    }
}
