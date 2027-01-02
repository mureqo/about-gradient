import com.mureqo.aboutgradient.CelebrationTiming;

public final class CelebrationTest {
    private static int cases;
    private static void test(boolean ok, String id) {
        if (!ok) throw new AssertionError(id);
        cases++;
    }

    public static void main(String[] args) {
        test(CelebrationTiming.opacity(0f) == 1f, "visible at start");
        test(CelebrationTiming.opacity(.08f) > 0f && CelebrationTiming.opacity(.08f) < 1f, "fade out");
        test(CelebrationTiming.opacity(.16f) == 0f, "hidden during burst");
        test(CelebrationTiming.opacity(.5f) == 0f, "no title during burst");
        test(CelebrationTiming.opacity(.76f) == 0f, "fade begins after burst");
        test(CelebrationTiming.opacity(.88f) > 0f && CelebrationTiming.opacity(.88f) < 1f, "fade in");
        test(CelebrationTiming.opacity(1f) == 1f, "visible at end");
        test(CelebrationTiming.particleTime(.15f) < 0f, "no particles before fade");
        test(CelebrationTiming.particleTime(.16f) == 0f, "burst starts");
        test(CelebrationTiming.particleTime(.5f) > 0f && CelebrationTiming.particleTime(.5f) < 1f, "burst progress");
        test(CelebrationTiming.particleTime(.76f) < 0f, "particles finish before reveal");
        test(CelebrationTiming.DURATION_MS == 1500, "bounded duration");
        for (int i = 0; i <= 100; i++) {
            float p = i / 100f, a = CelebrationTiming.opacity(p);
            if (a < 0f || a > 1f) throw new AssertionError("alpha bounds");
        }
        System.out.println("PASS: " + cases + " celebration cases");
    }
}
