package dev.dex.atb.logging;

import java.time.Instant;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Thread-safe ring buffer of recent log entries, surfaced by the GUI "Activity Log"
 * screen and the HUD error/warning notifications.
 */
public final class ActivityLog {
    private static final int CAPACITY = 500;
    private static final CopyOnWriteArrayList<Entry> entries = new CopyOnWriteArrayList<>();
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("HH:mm:ss");

    private ActivityLog() {
    }

    public static synchronized void init() {
        entries.clear();
    }

    public static void push(DexLogger.Level level, String message, Throwable t) {
        Entry e = new Entry(Instant.now(), level, message, t == null ? null : t.toString());
        while (entries.size() >= CAPACITY) {
            entries.remove(0);
        }
        entries.add(e);
    }

    public static List<Entry> recent(int max) {
        int from = Math.max(0, entries.size() - max);
        return new ArrayList<>(entries.subList(from, entries.size()));
    }

    public static List<Entry> all() {
        return new ArrayList<>(entries);
    }

    public static List<Entry> errors() {
        List<Entry> out = new ArrayList<>();
        for (Entry e : entries) {
            if (e.level == DexLogger.Level.ERROR || e.level == DexLogger.Level.WARN) out.add(e);
        }
        return out;
    }

    public static final class Entry {
        public final Instant time;
        public final DexLogger.Level level;
        public final String message;
        public final String throwable;

        Entry(Instant time, DexLogger.Level level, String message, String throwable) {
            this.time = time;
            this.level = level;
            this.message = message;
            this.throwable = throwable;
        }

        public String formatted() {
            return "[" + FMT.format(time) + "][" + level.name() + "] " + message
                    + (throwable != null ? " -> " + throwable : "");
        }
    }
}
