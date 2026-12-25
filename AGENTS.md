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

## Board
Read BOARD.md before you start. Update your task's status and post results or questions there before you stop.

## Coding guidelines
From https://github.com/multica-ai/andrej-karpathy-skills (MIT). Where they differ, the rules above win. Ask your questions on BOARD.md.

**Tradeoff:** These guidelines bias toward caution over speed. For trivial tasks, use judgment.

### 1. Think Before Coding

**Don't assume. Don't hide confusion. Surface tradeoffs.**

Before implementing:
- State your assumptions explicitly. If uncertain, ask.
- If multiple interpretations exist, present them - don't pick silently.
- If a simpler approach exists, say so. Push back when warranted.
- If something is unclear, stop. Name what's confusing. Ask.

### 2. Simplicity First

**Minimum code that solves the problem. Nothing speculative.**

- No features beyond what was asked.
- No abstractions for single-use code.
- No "flexibility" or "configurability" that wasn't requested.
- No error handling for impossible scenarios.
- If you write 200 lines and it could be 50, rewrite it.

Ask yourself: "Would a senior engineer say this is overcomplicated?" If yes, simplify.

### 3. Surgical Changes

**Touch only what you must. Clean up only your own mess.**

When editing existing code:
- Don't "improve" adjacent code, comments, or formatting.
- Don't refactor things that aren't broken.
- Match existing style, even if you'd do it differently.
- If you notice unrelated dead code, mention it - don't delete it.

When your changes create orphans:
- Remove imports/variables/functions that YOUR changes made unused.
- Don't remove pre-existing dead code unless asked.

The test: Every changed line should trace directly to the user's request.

### 4. Goal-Driven Execution

**Define success criteria. Loop until verified.**

Transform tasks into verifiable goals:
- "Add validation" → "Write tests for invalid inputs, then make them pass"
- "Fix the bug" → "Write a test that reproduces it, then make it pass"
- "Refactor X" → "Ensure tests pass before and after"

For multi-step tasks, state a brief plan:
```
1. [Step] → verify: [check]
2. [Step] → verify: [check]
3. [Step] → verify: [check]
```

Strong success criteria let you loop independently. Weak criteria ("make it work") require constant clarification.

---

**These guidelines are working if:** fewer unnecessary changes in diffs, fewer rewrites due to overcomplication, and clarifying questions come before implementation rather than after mistakes.
