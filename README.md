# Scriptly for Android

An Android-first, Scriptable-inspired JavaScript automation and home-screen widget app. This repository is a working starter architecture, not a claim of full 1:1 Scriptable parity. Android exposes different APIs and launcher widgets have platform restrictions.

## Architecture

- **UI:** Kotlin + Jetpack Compose, iOS-inspired grouped surfaces and light/dark palettes.
- **Application architecture:** MVVM with domain, data, engine, widget, and UI packages.
- **JavaScript:** QuickJS (`app.cash.quickjs:quickjs-android:0.9.2`) in a fresh runtime per execution.
- **Widgets:** Jetpack Glance AppWidget, backed by Android App Widgets / RemoteViews.
- **Background refresh:** WorkManager, respecting Android's minimum periodic interval and battery policies.
- **Storage:** app-private `.js` files. Scripts can be imported, exported as ZIP, and shared as text.
- **Build:** Android Gradle Plugin 8.7.3, Kotlin 2.0.21, Gradle 8.9, JDK 17, compile/target SDK 35.

## Repository structure

```text
Scriptly/
├── .github/workflows/android.yml
├── app/
│   ├── build.gradle.kts
│   ├── proguard-rules.pro
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── assets/
│       │   ├── runtime/scriptable.js
│       │   └── examples/{ClockWidget,HelloWidget}.js
│       ├── kotlin/app/scriptly/
│       │   ├── ScriptlyApp.kt
│       │   ├── domain/Script.kt
│       │   ├── data/FileScriptRepository.kt
│       │   ├── engine/{NativeBridge,AndroidBridge,ScriptRunner}.kt
│       │   ├── widget/{ScriptWidget,ScriptWidgetReceiver,WidgetConfigActivity,WidgetModel,WidgetUpdater}.kt
│       │   └── ui/
│       │       ├── MainActivity.kt
│       │       ├── editor/Syntax.kt
│       │       ├── screens/{ScriptListScreen,EditorScreen,ViewModels}.kt
│       │       └── theme/Theme.kt
│       └── res/{values,values-night,xml}/
├── docs/API.md
├── build.gradle.kts
├── gradle.properties
├── settings.gradle.kts
└── README.md
```

## Build locally

Requirements: Android Studio with JDK 17 and Android SDK Platform 35 / Build Tools 35.0.0.

1. Clone the repository.
2. Open the project root (the folder containing `settings.gradle.kts`) in Android Studio.
3. Allow Gradle sync to finish.
4. Run the `app` configuration or execute `gradle assembleDebug` from the project root.
5. The APK is written to `app/build/outputs/apk/debug/app-debug.apk` (debug application ID has the `.debug` suffix).

A Gradle wrapper is not included in this starter archive. GitHub Actions provisions Gradle 8.9 directly, so the repository can build without committing wrapper binaries.

## Build on GitHub Actions from a phone

1. Create a GitHub repository.
2. Upload the **contents** of this folder to the repository root. `settings.gradle.kts` must be at the root, not inside an extra nested folder.
3. Open the **Actions** tab.
4. Run **Android CI** with `Run workflow`, or push a commit.
5. When the run is green, open its summary and download `Scriptly-debug-APK` from **Artifacts**.

## Create your first widget

1. Install the debug APK.
2. Open Scriptly. The app seeds `ClockWidget.js` and `HelloWidget.js` on first launch.
3. Open `ClockWidget`, press **Run**, and inspect the console output.
4. Long-press the Android home screen, choose Widgets, and add **Scriptly**.
5. Select `ClockWidget` in the configuration screen.

The widget is rendered by Glance. Android launchers control final sizing, refresh timing, and interaction behavior. WorkManager periodic work has a system-enforced minimum interval of 15 minutes; it is not a precise alarm.

## Add a script

Create a `.js` file in the in-app editor, or import one from device storage. A widget script should construct a `ListWidget` and call `Script.setWidget(widget)`. See `app/src/main/assets/examples/ClockWidget.js`.

## Security and permissions

Scripts execute locally in QuickJS. File access is restricted to Scriptly's app-private data directory. Network, calendar, and location access are mediated by the native bridge and Android permissions. Do not run scripts from untrusted sources: a JavaScript engine is not a security sandbox for native bridge capabilities. Keep the bridge API narrow and add explicit permission checks before exposing new system services.

## Current implementation status

Implemented starter features: script list/editor, syntax coloring, basic completion suggestions, autosave, script import/export, QuickJS execution, console output, widget JSON model, Glance widget provider/configuration, periodic refresh, HTTP requests, device info, clipboard, notifications, coarse last-known location, calendar event reads, private files, URL opening, and script modules.

Not yet implemented: full Scriptable API parity, contacts, reminders, photo picker/library, embedded WebView API, image/drawing widgets, interactive widget controls, a full debugger/breakpoints, cloud gallery/sharing, precise trigger scheduling, and comprehensive runtime permission UX. See `docs/API.md`.

## Next milestones

1. Add runtime permission request flows and typed permission-denied results.
2. Replace file-only metadata with Room while keeping `.js` source files exportable.
3. Add a real editor component with line numbers, bracket matching, search/replace, and diagnostics.
4. Add image/date/URL widget nodes and click actions supported by Glance.
5. Add script schedules and deep links with user-visible controls.
6. Add tests for repository, API serialization, widget model parsing, and CI lint.


## Phase 2 API additions

The runtime now includes a small `DateFormatter` helper. Three additional examples are included: `CalendarWidget.js`, `NetworkWidget.js`, and `MathModule.js`. See [docs/API.md](docs/API.md) for the exact implemented surface and current limitations.

## Important compatibility note

Scriptly is an extensible Android scripting/widget foundation, not yet a 1:1 Scriptable replacement. Android permissions, launcher widget refresh limits, and Glance's supported UI primitives constrain parity. The API document distinguishes implemented methods from planned features.

## Version 0.3.0 interface update

The app now has an Apple-inspired visual system: grouped neutral surfaces, system-blue accents, rounded cards, a three-tab bottom navigation, searchable script library, a redesigned editor header, dedicated widget guidance, and a persistent light/dark appearance setting. A custom Scriptly launcher icon is included.

The widget tab explains Android's home-screen installation flow and links directly to scripts for editing. The actual widget is still rendered through Android Glance and supports the node types documented in `docs/API.md`; it is not the full iOS Scriptable widget renderer.
