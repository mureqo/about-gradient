package com.mureqo.aboutgradient;

public final class ScopeTest {
    public static void main(String[] args) {
        String settings = "com.android.settings";
        String about = settings + ".deviceinfo.aboutphone.MyDeviceInfoFragment";
        if (!AboutHook.target(settings, settings, about)
            || AboutHook.target(settings, settings + ":remote", about)
            || AboutHook.target("com.example", "com.example", about)
            || AboutHook.target(settings, settings, about + "Extra")
            || AboutHook.target(settings, settings, settings + ".Settings")
            || AboutHook.target(null, null, null)) {
            throw new AssertionError("Unexpected Settings hook scope");
        }
        System.out.println("PASS: 6 exact Settings target cases");
    }
}
