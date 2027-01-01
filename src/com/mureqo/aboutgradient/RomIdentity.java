package com.mureqo.aboutgradient;

import java.util.Locale;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Only firmware properties and recognizable display strings establish a ROM name. */
public final class RomIdentity {
    private static final Pattern VERSION = Pattern.compile(
        "(?i)(?:^|[^0-9])v?(\\d{1,2}(?:\\.\\d{1,4}){0,3})(?=$|[^0-9])");
    private static final Pattern INFINITY = Pattern.compile(
        "(?i)infinity[-_ ]?x[-_ ]v?(\\d+(?:\\.\\d+)+)");
    private static final Pattern GENERIC = Pattern.compile(
        "^(.+?)\\s+([vV]?\\d+(?:\\.\\d+){0,3})$");

    public static final class Info {
        public final String name;
        public final String version;

        private Info(String name, String version) {
            this.name = name;
            this.version = version;
        }

        public String fullName() {
            return version.isEmpty() ? name : name + " " + version;
        }
    }

    private RomIdentity() {}

    public static String clean(String s) {
        if (s == null) return "";
        s = s.replaceAll("\\p{Cntrl}", " ").trim().replaceAll("\\s+", " ");
        String lower = s.toLowerCase(Locale.ROOT);
        if (lower.equals("unknown") || lower.equals("null") || lower.equals("n/a")
            || lower.startsWith("getprop:") || lower.contains("permission denied")) return "";
        return s.length() > 140 ? s.substring(0, 140) : s;
    }

    private static String version(String value) {
        Matcher m = VERSION.matcher(value);
        return m.find() ? m.group(1) : "";
    }

    private static String first(Function<String, String> prop, String... keys) {
        for (String key : keys) {
            String value = clean(prop.apply(key));
            if (!value.isEmpty()) return value;
        }
        return "";
    }

    private static Info reported(String value) {
        Matcher m = GENERIC.matcher(value);
        return m.matches() ? new Info(m.group(1), m.group(2)) : new Info(value, "");
    }

    public static Info detect(Function<String, String> prop, String display) {
        String v = first(prop, "ro.infinity.version");
        if (!v.isEmpty()) return new Info("Infinity X", version(v));
        v = first(prop, "ro.infinity.build.version");
        if (!v.isEmpty()) {
            Matcher m = INFINITY.matcher(v);
            return new Info("Infinity X", m.find() ? m.group(1) : "");
        }
        v = first(prop, "ro.crdroid.version");
        if (!v.isEmpty()) return new Info("crDroid", version(v));
        v = first(prop, "ro.evolution.version", "org.evolution.version", "ro.evolution.build.version");
        if (!v.isEmpty()) return new Info("Evolution X", version(v));
        v = first(prop, "ro.axion.version", "ro.axion.build.version");
        if (!v.isEmpty()) return new Info("AxionOS", version(v));
        v = first(prop, "ro.grapheneos.version");
        if (!v.isEmpty()) return new Info("GrapheneOS", v);
        v = first(prop, "ro.calyxos.version");
        if (!v.isEmpty()) return new Info("CalyxOS", v);
        v = first(prop, "ro.arrow.version");
        if (!v.isEmpty()) return new Info("ArrowOS", v);
        v = first(prop, "org.pixelexperience.version");
        if (!v.isEmpty()) return new Info("Pixel Experience", v);
        v = first(prop, "ro.rising.version");
        if (!v.isEmpty()) return new Info("RisingOS", v);
        v = first(prop, "ro.lineage.version", "ro.lineage.display.version");
        if (!v.isEmpty()) return new Info("LineageOS", version(v));
        v = first(prop, "ro.mi.os.version.name");
        if (!v.isEmpty()) {
            String n = version(v);
            return new Info("HyperOS", n.isEmpty() ? v : n);
        }
        v = first(prop, "ro.mi.os.version.incremental");
        if (v.startsWith("OS")) return new Info("HyperOS", version(v));
        v = first(prop, "ro.oxygen.version");
        if (!v.isEmpty()) return new Info("OxygenOS", v);
        v = first(prop, "ro.build.version.oplusrom", "ro.build.version.opporom");
        if (!v.isEmpty()) return new Info("ColorOS", version(v));
        v = first(prop, "ro.nothing.version", "ro.nothing.os.version");
        if (!v.isEmpty()) return new Info("Nothing OS", version(v));
        v = first(prop, "ro.miui.ui.version.name");
        if (!v.isEmpty()) return new Info("MIUI", v);
        v = first(prop, "ro.modversion", "ro.rom.version");
        if (!v.isEmpty()) return reported(v);
        v = clean(display);
        if (v.matches("(?i).*(infinity|lineage|crdroid|evolution|axion|hyperos|coloros|nothing os).*"))
            return reported(v);
        return new Info("Android", "");
    }

    /** The Android release alone cannot identify a custom ROM. */
    public static String resolve(Function<String, String> prop, String display, String android) {
        return detect(prop, display).fullName();
    }
}
