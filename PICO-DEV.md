# PICO development notes

Checked 25 December 2026. Versions move quickly, so verify before pinning. "Unverified" means nobody has run it on this project.

## PICO CLI (required knowledge for judging)
Package: https://www.npmjs.com/package/@picoxr/pico-cli (1.0.1 on this date). Needs Node.js 20+ and Git.

    npm install -g @picoxr/pico-cli --registry=https://registry.npmjs.org/
    pico-cli setup --agent-tool claude-code     # or codex, cursor, ...
    pico-cli doctor --format json
    pico-cli project configure --platform spatial --project <abs path>
    pico-cli project configure --platform unity --project <abs path> --agent-tool claude-code
    pico-cli emulator doctor
    pico-cli emulator install
    pico-cli emulator start
    pico-cli device list
    pico-cli app install <apk>
    pico-cli app launch <package>
    pico-cli app logcat --lines 100 --format json
    pico-cli capture screenshot --out shot.png
    pico-cli capture record start   (then: capture record stop)

Run `pico-cli <command> --help` first; arguments may differ. The CLI sends anonymous telemetry by default (`pico-cli telemetry disable` turns it off).

## Plugins and docs
- https://github.com/Pico-Developer/PICO-Intelligent-Plugins (spatial and Unity skills, `pico-dev-knowledge` docs server). `pico-cli setup` installs them.
- https://developer.picoxr.com (official docs).
- Look up SDK APIs in these. Do not write PICO APIs from memory.

## Emulator
- Installs APKs; mouse and keyboard stand in for head, hands, eyes and controllers; simulated passthrough.
- Webcam hand tracking is described at https://developer.picoxr.com/blog/pico-emu-handtrack/ . Unverified: accuracy, speed, and whether it behaves the same for Kotlin and Unity apps.
- Windows minimum: Windows 10/11 64-bit, 16 GB RAM, 32 GB disk, Core i5, GTX 1060-class GPU with 8 GB.
- Spatial mesh and SpatialML samples need a real headset.
- Unverified: microphone and camera access.
- There is no headset for this project. Never claim headset behaviour or performance.

## Verified on this PC (25 December 2026)
pico-cli 1.0.1, emulator 6.3.1, Spatial SDK 6.3.4. Emulator only.

**Setup**
- `pico-cli setup --agent-tool claude-code --region row --yes`, then `pico-cli emulator install --yes`. Without `--yes` the install stops; with it, the emulator licence is accepted.
- Gradle uses `JAVA_HOME` from Android Studio (`jbr`).
- `.claude/skills/` (added by `pico-cli project configure`) has SDK reference notes.

**SDK**
- `MeshResource.createPlane(width, height, cornerRadius)` makes an upright quad facing the user.
- A tappable entity needs `CollisionComponent` and `InteractableComponent`; use `detectSpatialTapGesture` on the `SpatialView`.
- A material releases a texture when you swap it for another. Call `toGlobal()` on textures you will reuse, and `close()` them later, or the app crashes.
- The emulator renders some colours differently from the texture, mostly greens.

**Automated taps**
- Use `pico-cli emulator input tap --source controller --hand right`. An injected `eye_hand` tap lands where the previous tap aimed.
- The log can arrive late: wait for it rather than sleeping a fixed time.
- `pico-cli capture screenshot` showed the Stage content without `--spatial`.
