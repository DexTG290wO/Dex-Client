package dev.dex.atb.scanner;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Safe material substitution.
 *
 * <p>Per the spec, automatic substitution is ONLY allowed when block compatibility is
 * verified, and never for functional/stateful blocks based on appearance alone. The
 * verified-substitution table is EMPTY by default, so by default nothing is ever
 * substituted. The user may register verified equivalents (e.g. confirmed interchangeable
 * slabs/stairs of the same material family) via config; until then, {@link #resolve}
 * returns the exact match or null.</p>
 */
public final class SafeSubstitution {
    private static final Map<String, Set<String>> VERIFIED = new HashMap<>();

    private SafeSubstitution() {
    }

    public static synchronized void registerVerified(String original, String substitute) {
        VERIFIED.computeIfAbsent(original, k -> new HashSet<>()).add(substitute);
    }

    /** Returns the available block to use, or null if none is acceptable. */
    public static String resolve(String needed, Set<String> available) {
        if (available == null) return null;
        if (available.contains(needed)) return needed;
        Set<String> subs = VERIFIED.get(needed);
        if (subs != null) {
            for (String s : subs) {
                if (available.contains(s)) return s;
            }
        }
        return null;
    }
}
