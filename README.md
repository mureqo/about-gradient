# About Gradient

A ColorOS-inspired, systemless redesign for the native About phone/tablet screen on compatible AOSP-derived Settings. The artwork is generated locally, with no ColorOS logo or copied wallpaper. ROM name, Android version, device model, processor, display mode, memory, storage, battery level and available camera metadata come from the running system. No device identity is changed.

## Install

1. Have a compatible, functioning LSPosed framework and Magisk.
2. Download the latest ZIP from [Releases](https://github.com/mureqo/about-gradient/releases).
3. Install the ZIP in Magisk > Modules > Install from storage. Reboot.
4. In LSPosed enable About Gradient and select **Settings (com.android.settings) only**. Restart Settings or reboot.
5. Open Settings > About phone / About tablet.

Magisk can check for future ZIP releases via the module's `updateJson` field. The initial ZIP must be installed manually. LSPosed itself is not included. No root commands execute automatically at boot. No separate launcher icon, Internet permission, permissions grant, device spoofing or Settings.apk replacement.

## Compatibility

This is a beta. Earlier versions were confirmed by the author on Nothing Phone (3a) Pro/A059P with Infinity X 3.10 (Android 16) and Nintendo Switch OLED with LineageOS 22.x (Android 15). The current 0.7 beta has passed 29 local tests and APK signing/ZIP integrity, but the latest visual design still needs live testing. The nominal Android minimum is 9; it is not a claim that every Android 9+ ROM is supported.

Only the AOSP-style `com.android.settings.deviceinfo.aboutphone.MyDeviceInfoFragment` in the Settings process is targeted. Unrecognized layouts or hook failures retain the original Settings. The "Original device information" action restores the native page. To uninstall, disable the LSPosed module, remove the Magisk module and reboot.

Chip names are mapped only from confirmed identifiers; ambiguous base chip variants remain general. Unrecognized chip IDs and missing measurements are reported honestly. RAM is Android-reported usable GiB, storage is the actual Android data partition, not advertised capacity, and camera pixel arrays are API-reported values rather than advertised megapixels.

## Build and source

The original source is under `src/`. `stubs/` contains minimal compile-only API declarations for the Xposed bridge, not included in the APK. Build with JDK 17, Android SDK 34 and Android build tools 34 or later. Run the tests in `tests/`. See [BUILD.md](BUILD.md). The release is signed with a local development signing key that is not included in the repository.

This project is independent of OPPO, ColorOS, Nintendo, Nothing, Magisk and LSPosed. Product names identify the relevant systems. Design review uses [antislop](https://github.com/miqdadbadjuber/anti-slop/) as a reference.
