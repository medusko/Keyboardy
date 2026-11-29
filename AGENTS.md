# Keyboardy Workspace Rules (Release, Artifacts & Versioning)

## 1. Android App Bundle (`.aab`) Output Location
- **Always** place signed release `.aab` files exclusively in:
  `/Users/lappy/Github/Medusko Assets /Medusko-AAB-Releases/Keyboardy-v<VERSION>-release.aab`
- **Never** leave or copy `.aab` files into the `/Users/lappy/Github/Medusko/Keyboardy/` repository root. If a temporary `.aab` is ever created in the project root, move it to `/Users/lappy/Github/Medusko Assets /Medusko-AAB-Releases/` and remove it from `/Users/lappy/Github/Medusko/Keyboardy/`.
- **GitHub Releases**: Only attach signed `.apk` builds (`Keyboardy-Android-v<VERSION>.apk`) for Android GitHub Releases (never attach `.aab` bundles to public GitHub Releases, matching HotBoi).

## 2. Branching & Semantic Versioning (`MAJOR.MINOR.PATCH` — Matching HotBoi)
- Active production release branch: `production` (initialized at `1.1.0`).
- Follow strict 3-part Semantic Versioning (`MAJOR.MINOR.PATCH`):
  - **Small updates / minor bug fixes (`#.#.X`, e.g., `1.1.0` -> `1.1.1`)**: Increment the 3rd segment (`PATCH`, starting each minor series at `.0`).
  - **Bigger bug fixes or new features (`#.X.0`, e.g., `1.1.x` -> `1.2.0`)**: Increment the 2nd segment (`MINOR`) and reset patch to `0`.
  - **Major app updates (`X.0.0`, e.g., `1.x.x` -> `2.0.0`)**: Increment the 1st segment (`MAJOR`) and reset minor and patch to `0`.
- Always increment `versionCode` monotonically in `app/build.gradle.kts` whenever cutting a new Google Play `.aab` release.
