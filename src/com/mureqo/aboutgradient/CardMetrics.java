package com.mureqo.aboutgradient;

/** All widths come from the Settings pane, including in two-pane tablet mode. */
public final class CardMetrics {
    private CardMetrics() {}

    public static int bodyWidth(int panePx, float density) {
        return Math.max(0, Math.min(panePx, Math.round(620 * density)));
    }

    public static int bannerHeight(int widthPx, float density, int textHeightPx) {
        int base = Math.min(Math.round(354 * density), Math.round(widthPx * .84f));
        return Math.max(textHeightPx, base);
    }

    public static boolean stack(int widthPx, float density, float fontScale, boolean tiles) {
        return widthPx < (tiles ? 264 : 292) * density * Math.max(1f, fontScale);
    }

    public static double usedFraction(long total, long free) {
        if (total <= 0 || free < 0 || free > total) return -1;
        return (total - free) / (double) total;
    }
}
