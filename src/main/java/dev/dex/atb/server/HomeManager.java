package dev.dex.atb.server;

import dev.dex.atb.config.ConfigManager;
import dev.dex.atb.logging.DexLogger;
import dev.dex.atb.util.ThreadPools;

/**
 * DonutSMP checkpoint-home workflow. Commands remain gated by {@link ServerAdapter}.
 * Retries are bounded and happen only when the client could not issue a command; a successful
 * send is not treated as proof of a server-side success because chat confirmation is not parsed.
 * [UNTESTED] Actual /sethome and /delhome behavior must be confirmed in-game.
 */
public final class HomeManager {
    private HomeManager() {
    }

    private static String home() {
        return ConfigManager.get().server.checkpointHome;
    }

    /** Step 1 & 6: ensure the checkpoint home exists (create if missing). */
    public static void ensureCheckpoint(Runnable onDone) {
        if (!ServerAdapter.isArmed()) {
            DexLogger.warn("Checkpoint not set - server automation disarmed.");
            runDone(onDone);
            return;
        }
        sendWithRetry("/sethome " + home(), 0, onDone);
    }

    /** Step 4 & 5: delete the checkpoint home with bounded retries. */
    public static void deleteCheckpoint(Runnable onDone) {
        if (!ServerAdapter.isArmed()) {
            runDone(onDone);
            return;
        }
        sendWithRetry("/delhome " + home(), 0, onDone);
    }

    private static void sendWithRetry(String command, int attempt, Runnable onDone) {
        var config = ConfigManager.get().server;
        if (attempt >= config.maxRetries) {
            DexLogger.error("Checkpoint command gave up after %d attempts: %s", config.maxRetries, command);
            runDone(onDone);
            return;
        }

        boolean sent = ServerAdapter.sendCommand(command);
        if (!sent) {
            int nextAttempt = attempt + 1;
            if (nextAttempt >= config.maxRetries) {
                DexLogger.error("Checkpoint command could not be sent after %d attempts: %s",
                        nextAttempt, command);
                runDone(onDone);
                return;
            }
            try {
                ThreadPools.schedule(() -> sendWithRetry(command, nextAttempt, onDone),
                        config.commandCooldownMs);
            } catch (RuntimeException e) {
                DexLogger.error("Could not schedule checkpoint retry", e);
                runDone(onDone);
            }
            return;
        }

        try {
            ThreadPools.schedule(() -> {
                DexLogger.info("Checkpoint command issued (attempt %d): %s; server confirmation not observed",
                        attempt + 1, command);
                runDone(onDone);
            }, config.commandCooldownMs);
        } catch (RuntimeException e) {
            DexLogger.error("Could not schedule checkpoint completion", e);
            runDone(onDone);
        }
    }

    private static void runDone(Runnable onDone) {
        if (onDone != null) onDone.run();
    }
}
