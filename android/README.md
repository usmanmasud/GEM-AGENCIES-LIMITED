# GEM Agencies Android app

A small Kotlin app that shows the live website, with native email, share and
offline screens. Website updates appear in the app without a new release.

Needs JDK 21 (set `JAVA_HOME`) and the Android SDK. Run in this folder:

    ./gradlew assembleDebug     # test app: app/build/outputs/apk/debug/app-debug.apk
    ./gradlew bundleRelease     # Google Play file: app/build/outputs/bundle/release/app-release.aab

The website address, email and other text are in `app/src/main/res/values/strings.xml`.

## Release for Google Play

Google Play only accepts a signed release. On Windows, run:

    powershell -ExecutionPolicy Bypass -File create-release.ps1

The first run asks you to choose a password and creates `upload.jks` (the
signing key) and `keystore.properties`. Back up both somewhere private. Git
ignores them; never share or commit them.

Before each new upload, increase `versionCode` in `app/build.gradle.kts`,
then run the same command. Store text and graphics are in `play-store/`.
