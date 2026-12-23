package dev.dex.atb.logging;

import dev.dex.atb.util.ThreadPools;

/**
 * Lightweight structured logger.
 *
 * Routes every message to System.out/err AND to the in-memory {@link ActivityLog}
 * ring buffer so the GUI "Activity Log" screen can show it live. Uses no external
 * logging framework so it works even before Fabric's logging is fully wired.
 */
public final class DexLogger {
    private static final String TAG = "[DexATB]";

    private DexLogger() {
    }

    public static void init() {
        ActivityLog.init();
        ThreadPools.init();
        info("Logger initialised.");
    }

    public static void debug(String msg, Object... args) {
        log(Level.DEBUG, format(msg, args), null);
    }

    public static void info(String msg, Object... args) {
        log(Level.INFO, format(msg, args), null);
    }

    public static void warn(String msg, Object... args) {
        log(Level.WARN, format(msg, args), null);
    }

    public static void error(String msg, Object... args) {
        log(Level.ERROR, format(msg, args), null);
    }

    public static void error(String msg, Throwable t) {
        log(Level.ERROR, msg, t);
    }

    private static void log(Level level, String message, Throwable t) {
        String line = TAG + " [" + level.name() + "] " + message;
        switch (level) {
            case DEBUG -> System.out.println(line);
            case INFO -> System.out.println(line);
            case WARN -> System.err.println(line);
            case ERROR -> System.err.println(line);
        }
        if (t != null) {
            t.printStackTrace(System.err);
        }
        ActivityLog.push(level, message, t);
    }

    private static String format(String msg, Object... args) {
        if (args == null || args.length == 0) return msg;
        try {
            return String.format(msg, args);
        } catch (RuntimeException e) {
            return msg + " " + java.util.Arrays.toString(args);
        }
    }

    public enum Level {
        DEBUG, INFO, WARN, ERROR
    }
}
