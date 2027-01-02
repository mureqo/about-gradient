package com.mureqo.aboutgradient;

public final class CelebrationTiming {
    private CelebrationTiming() {}
    public static final long DURATION_MS = 1500;
    private static final float OUT = .16f, IN = .76f;

    public static float opacity(float progress) {
        if (progress <= 0f || progress >= 1f) return 1f;
        if (progress < OUT) return 1f - smooth(progress / OUT);
        if (progress <= IN) return 0f;
        return smooth((progress - IN) / (1f - IN));
    }

    public static float particleTime(float progress) {
        if (progress < OUT || progress >= IN) return -1f;
        return (progress - OUT) / (IN - OUT);
    }

    static float smooth(float x) { return x * x * (3f - 2f * x); }
}
