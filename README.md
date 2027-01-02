# OP About Phone

A ColorOS-inspired, systemless redesign for the native About phone/tablet screen on compatible AOSP-derived Settings. The artwork is generated locally, with no ColorOS logo or copied wallpaper. ROM name, Android version, device model, processor, display mode, memory, storage, battery level and available camera metadata come from the running system. No device identity is changed.

## Install

1. Have a compatible, functioning LSPosed framework and Magisk.
2. Download the latest ZIP from [Releases](https://github.com/mureqo/about-gradient/releases).
3. Install the ZIP in Magisk > Modules > Install from storage. Reboot.
4. In LSPosed enable OP About Phone and select **Settings (com.android.settings) only**. Restart Settings or reboot.
5. Open Settings > About phone / About tablet.
6. Long-press the identity banner for a short fireworks animation. The artwork and text fade out, the particles appear without a title, then the original banner returns. Motion is skipped when system animations are disabled.

Magisk can check for future ZIP releases via the module's `updateJson` field. The initial ZIP must be installed manually. LSPosed itself is not included. No root commands execute automatically at boot. No separate launcher icon, Internet permission, permissions grant, device spoofing or Settings.apk replacement.

## Compatibility

Version 0.9 beta uses the available Settings pane width for the artwork, model, storage and specification rows. The layout stacks details in narrow panes and at larger font sizes. Light and dark themes follow the system. If no ROM name is reported, the banner shows Android and its release.

The author tested earlier builds on Nothing Phone (3a) Pro/A059P with Infinity X 3.10 (Android 16) and Nintendo Switch OLED with LineageOS 22.x (Android 15). The 0.9 screen still needs device testing. Android 9 is the minimum SDK. Compatibility depends on the Settings implementation.

Only the AOSP-style `com.android.settings.deviceinfo.aboutphone.MyDeviceInfoFragment` in the Settings process is targeted. Unrecognized layouts or hook failures retain the original Settings. The "Original device information" action restores the native page. To uninstall, disable the LSPosed module, remove the Magisk module and reboot.

Chip names use confirmed identifiers. Ambiguous variants keep a general name. RAM is Android-reported usable memory in GiB. Storage shows used and total space on the Android data partition in decimal GB. Camera values describe the largest pixel array Android reports per lens direction. Battery charge is shown only when Android reports a battery and a valid percentage.

## Build and source

The original source is under `src/`. `stubs/` contains minimal compile-only API declarations for the Xposed bridge, not included in the APK. Build with JDK 17, Android SDK 34 and Android build tools 34 or later. Run the tests in `tests/`. See [BUILD.md](BUILD.md). The release is signed with a local development signing key that is not included in the repository.

This project is independent of OPPO, ColorOS, Nintendo, Nothing, Magisk and LSPosed. Product names identify the relevant systems. Design review uses [antislop](https://github.com/miqdadbadjuber/anti-slop/) as a reference.
