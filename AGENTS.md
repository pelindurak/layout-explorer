# Agent instructions: Layout Explorer

Read BRIEF.md, HACKATHON.md, PICO-DEV.md and fixtures/README.md first.

## Stack
- Kotlin, Jetpack Compose, PICO Spatial SDK and SpatialUI. No Unity.
- Official samples: https://github.com/Pico-Developer/PICO-Spatial-SDK-Samples (start from the Spatial UI sample for windows, Welcome Space for placing and selecting 3D content).
- Create the project with the PICO CLI or plugin, and take SDK, Gradle and Kotlin versions from what it generates.

## Architecture
- `core/`: plain Kotlin, no PICO imports. XML parser, node tree, dp conversion, checks. Unit tested.
- `scene/`: turns the tree into 3D layers (textured quads, depth = tree level).
- `ui/`: Compose windows (findings, node details, onboarding).

## Data format
- Hierarchy: `adb shell uiautomator dump` XML. Each `node` has `class`, `text`, `resource-id`, `content-desc`, `clickable` and `bounds="[x1,y1][x2,y2]"` in pixels.
- Screenshot: `adb exec-out screencap -p`, same resolution.
- Density: `adb shell wm density`. dp = px * 160 / density.

## Build order
1. Toolchain: `pico-cli doctor`, empty Spatial app running on the emulator.
2. Spike: show 20 stacked textured quads and select one with the emulator pointer. Stop and report if this fails.
3. `core/` with tests against the fixture.
4. Explode, select, details.
5. Checks and findings window.
6. Onboarding, sound, visual polish.
7. Second sample and before/after. Then video capture.

## Rules
- Verify every PICO API in the docs or samples before using it.
- Run unit tests after changing `core/`. Check visual changes with an emulator screenshot.
- Small commits. New repository created during the submission period.
- Log which AI tools and models did what in AI_USAGE.md (required for submission).
- List every third-party asset and licence in CREDITS.md.
- Say what you have not tested.
