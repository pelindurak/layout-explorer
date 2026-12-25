# Layout Explorer

An early prototype for PICO OS 6, built with the PICO Spatial SDK (Kotlin). It shows 20 numbered layers stacked in space. Select one with the pointer to highlight it and see its number, and change the layers' spacing, angle and arrangement.

## Status
A selection test. It does not load real layouts or run any checks yet. The planned app is described in `BRIEF.md`.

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
