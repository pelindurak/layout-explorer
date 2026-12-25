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
