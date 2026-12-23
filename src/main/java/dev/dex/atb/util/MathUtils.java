package dev.dex.atb.util;

/**
 * Small, dependency-free math helpers used by the HUD, animations and scanners.
 * Every method here is pure and unit-testable without Minecraft.
 */
public final class MathUtils {
    private MathUtils() {
    }

    public static int clamp(int value, int min, int max) {
        return Math.min(max, Math.max(min, value));
    }

    public static long clamp(long value, long min, long max) {
        return Math.min(max, Math.max(min, value));
    }

    public static double clamp(double value, double min, double max) {
        return Math.min(max, Math.max(min, value));
    }

    /** Linear interpolation. */
    public static double lerp(double a, double b, double t) {
        return a + (b - a) * clamp(t, 0.0, 1.0);
    }

    /** Map x from [inMin,inMax] to [outMin,outMax], clamped to the output range. */
    public static double mapRange(double x, double inMin, double inMax, double outMin, double outMax) {
        if (inMax == inMin) return outMin;
        double t = (x - inMin) / (inMax - inMin);
        return lerp(outMin, outMax, t);
    }

    /** Smoothstep easing on [0,1]. */
    public static double smoothstep(double t) {
        t = clamp(t, 0.0, 1.0);
        return t * t * (3.0 - 2.0 * t);
    }

    /** Convenience: percentage 0..100 from a fraction, rounded. */
    public static double percent(long done, long total) {
        if (total <= 0) return 0.0;
        return clamp((done * 100.0) / total, 0.0, 100.0);
    }
}
