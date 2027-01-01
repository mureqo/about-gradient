# Building

Requirements: Java 17, Android SDK 34 (android.jar), Android build tools (d8, aapt2, zipalign, apksigner). This release is built without downloading additional dependencies. The Xposed APIs are compile-only declarations; the actual framework supplies them when installed.

1. Compile stubs separately with javac --release 8 into a temporary stubclasses directory.
2. Compile src with android.jar and stubclasses on the compile classpath only.
3. Compile tests against the app classes, stubclasses and android.jar. Run RomTest, ViewportTest, ChipTest, CardTest and com.mureqo.aboutgradient.ScopeTest with the same classpath plus the test classes. ScopeTest only calls the pure target predicate. These checks do not run the Android UI.
4. Create an app classes JAR containing only com/mureqo/aboutgradient classes. D8 it with android.jar as library and the stubclasses JAR as classpath, min API 28. Do not pack the Xposed stubs.
5. Use aapt2 link with module AndroidManifest.xml and assets/xposed_init; insert classes.dex, zipalign, and sign with your own private development key. Verify apksigner and zipalign.
6. Make a ZIP containing module/module.prop at the root, module/customize.sh at the root, README.txt, and the signed APK at system/app/AboutGradient/AboutGradient.apk. Never include your signing key or auth data. Match versionCode in manifest, module.prop and update.json.

The official release's signing key is not published. A different signing certificate requires removing an existing installation before installing that build.
