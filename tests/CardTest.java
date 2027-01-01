import com.mureqo.aboutgradient.CardMetrics;
import com.mureqo.aboutgradient.RomIdentity;

public final class CardTest {
    private static int cases;
    private static void test(boolean ok, String id) {
        if (!ok) throw new AssertionError(id);
        cases++;
    }

    private static void identity(String key, String raw, String name, String version) {
        RomIdentity.Info info = RomIdentity.detect(k -> key.equals(k) ? raw : null, "BP1A.250505.005");
        test(name.equals(info.name) && version.equals(info.version), key + " " + info.fullName());
    }

    public static void main(String[] args) {
        identity("ro.infinity.version", "3.10", "Infinity X", "3.10");
        identity("ro.lineage.version", "22.2-20261227-NIGHTLY-nx", "LineageOS", "22.2");
        identity("ro.mi.os.version.incremental", "OS3.0.309.0.WOPMIXM", "HyperOS", "3.0.309.0");
        identity("ro.modversion", "KnownROM 8", "KnownROM", "8");
        identity("ro.grapheneos.version", "20261201", "GrapheneOS", "20261201");
        identity("ro.build.version.oplusrom", "permission denied", "Android", "");
        identity("org.evolution.version", "10.1", "Evolution X", "10.1");
        identity("ro.lineage.version", "20261227", "LineageOS", "");
        identity("ro.rom.version", "Unknown", "Android", "");
        test(CardMetrics.bodyWidth(355, 1) == 355, "tablet split pane");
        test(CardMetrics.bodyWidth(1280, 1) == 620, "tablet cap");
        test(CardMetrics.bodyWidth(1000, 3) == 1000, "phone physical pixels");
        test(CardMetrics.bannerHeight(332, 1, 150) == 279, "360dp phone");
        test(CardMetrics.bannerHeight(592, 1, 120) == 354, "tablet height cap");
        test(CardMetrics.bannerHeight(290, 1, 380) == 380, "enlarged multiline title");
        test(!CardMetrics.stack(292, 1, 1, true), "320dp phone tiles");
        test(CardMetrics.stack(242, 1, 1, true), "small pane");
        test(CardMetrics.stack(730, 2, 1.5f, false), "large font specs");
        test(!CardMetrics.stack(1184, 2, 1.5f, true), "wide tablet tiles");
        test(CardMetrics.usedFraction(100, 25) == .75, "used bytes");
        test(CardMetrics.usedFraction(100, 0) == 1, "full");
        test(CardMetrics.usedFraction(100, 100) == 0, "empty");
        test(CardMetrics.usedFraction(0, 0) < 0, "no capacity");
        test(CardMetrics.usedFraction(100, -1) < 0, "unknown free");
        test(CardMetrics.usedFraction(100, 101) < 0, "invalid capacity");
        System.out.println("PASS: " + cases + " banner, split pane and storage cases");
    }
}
