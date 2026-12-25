# Layout Explorer

Pulls an Android screen's layers apart in space so you can point at one and see what is wrong with it. A PICO OS 6 app built with the PICO Spatial SDK (Kotlin). See `BRIEF.md`.

## Status
Early. The app is a selection spike: 20 numbered layers you can pick with the emulator pointer. It does not load real layouts or run any checks yet.

## Build and run
Needs the PICO CLI and emulator (see `PICO-DEV.md`) and `JAVA_HOME` set to a JDK, such as Android Studio's `jbr`. In PowerShell:

    pico-cli emulator start
    .\gradlew assembleDebug testDebugUnitTest
    pico-cli app install app\build\outputs\apk\debug\app-debug.apk
    pico-cli app launch com.example.layoutexplorer

If the home menu covers the scene, close it. Use the panel to change spacing, turn and arrangement, then click a layer.

## Selection test
With the app open and the view not moved since launch:

    python tools/spike_sweep.py out.json 20:45:same 10:0:nested

It depends on where the panel and layers appear on screen, so it is only for this spike.

## Other files
`AI_USAGE.md`, `CREDITS.md`, `HACKATHON.md`, and `docs/spike/` (spike results).
