# Layout Explorer: project brief

Track: Native Spatial SDK (Kotlin). Platform: PICO OS 6, tested on the PICO Emulator.

## One line
Load an Android screen, pull its layers apart in space, and point at any one to see what is wrong with it.

## Who and when
An Android developer or designer checking a screen before release: something overlaps, is nested too deeply, is too small to tap, or is hard to read.

## Problem and why space
A flat view hides what sits on top of what. In depth, nesting and overlap are visible at once and you can lean around them.
3D layer views already exist on desktop (Android Layout Inspector, Edge 3D View), so "3D layers" alone is not new. The entry has to win on walk-around scale plus automatic design checks. Judges will ask "why a headset?"; every feature should help answer it.

## The one path to build and film
1. Open the app. A bundled sample screen floats in front of you.
2. Pull it apart with an explode control.
3. Flagged layers stand out.
4. Point and pinch a flagged layer: its bounds, size in dp and contrast appear, with a plain explanation.
5. Step through the findings list until all are reviewed.

## Must have
- Load one bundled sample: screenshot PNG plus view hierarchy XML.
- One 3D layer per node, spaced by tree depth.
- Explode control (0 to fully separated).
- Select a layer: class, text, resource id, bounds, size in dp.
- Checks: tap target under 48 x 48 dp (clickable nodes); text contrast below 4.5:1 (3:1 for large text), labelled as an estimate.
- Findings panel as a separate window; selecting a finding highlights the layer.
- Short in-app onboarding (three steps, skippable).

## Should have
- A second sample: the same screen after fixes, with a before/after switch.
- Overlapping clickable targets check.
- Sound and hover feedback on selection.

## Stretch
- Import a developer's own screen: a PC script takes `adb` output and pushes the two files to the app.

## Not doing
- Editing layouts, reading other apps live from inside the headset, accounts, cloud, AI chat.

## Done when
- The one path works five times in a row on the emulator with mouse input.
- Both checks give the expected results on the sample (see fixtures/README.md).
- A new user finishes the path without outside help.
- Frame rate stays smooth with 200 layers (measure with `pico-cli perf`).

## Risks
| Risk | Response |
| --- | --- |
| Thin, close layers are hard to select | Minimum spacing, hover highlight, select from the list too |
| Compose screens expose few nodes in the dump | Ship XML View samples first; state the limit |
| Parent crops also show their children | Draw parents as outlines or mask child areas; test early |
| Contrast from pixels is approximate | Label it "estimated" and show the two colours used |

## Demo video (under 3 minutes)
The problem in one sentence, then the one path, then the before/after. Use real emulator capture. Add a person on camera and a simple diagram of screen to layers. Avoid generic AI-style narration and graphics.
