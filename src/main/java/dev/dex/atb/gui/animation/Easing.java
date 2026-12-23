package dev.dex.atb.gui.animation;

/** Standard easing functions for GUI transitions. All operate on t in [0,1]. */
public final class Easing {
    private Easing() {
    }

    public static double clamp01(double t) {
        return Math.max(0.0, Math.min(1.0, t));
    }

    public static double linear(double t) {
        return clamp01(t);
    }

    public static double easeOutCubic(double t) {
        t = clamp01(t);
        return 1.0 - Math.pow(1.0 - t, 3.0);
    }

    public static double easeInOutCubic(double t) {
        t = clamp01(t);
        return t < 0.5 ? 4.0 * t * t * t : 1.0 - Math.pow(-2.0 * t + 2.0, 3.0) / 2.0;
    }

    public static double easeOutBack(double t) {
        t = clamp01(t);
        double c1 = 1.70158, c3 = c1 + 1.0;
        return 1.0 + c3 * Math.pow(t - 1.0, 3.0) + c1 * Math.pow(t - 1.0, 2.0);
    }
}
