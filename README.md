# Harvest Moon Android

Starter Android project for a native ARM64 application shell.

## Current status
- Kotlin Android activity scaffold
- ARM64 ABI filter (`arm64-v8a`)
- GitHub Actions debug APK workflow
- No PS2 emulator core is included yet

## Build
GitHub Actions runs `gradle assembleDebug` on pushes to `main` and on manual dispatch.
Download the APK from the workflow run's Artifacts section.

## Important
This project does not yet emulate PlayStation 2 or run BIN/CUE images. A compatible PS2 emulator core, legally obtained BIOS, and game image are separate requirements. Do not commit BIOS or game files to this repository.
