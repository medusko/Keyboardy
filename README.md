# Keyboardy

**Keyboardy** is a zero-step image, meme, sticker, and animated GIF search keyboard with offline typing for **Android** and **macOS**, built with the Medusko Dark Obsidian, Pure Black Dark OLED, and Warm Linen design system shared by [Hallstat](https://github.com/medusko/Hallstat), [Lagatron](https://github.com/medusko/Lagatron), and [HotBoi](https://github.com/medusko/HotBoi). Search Google Images and Instant Web with zero API keys required (`G` Headless Google Images + Instant Web) and insert results directly into **Slack, Apple/Google Messages, WhatsApp, Discord, Signal, or Telegram** without saving files or opening a file picker.

## Screenshots

| Settings & Live Test Sandbox (Light) | Search & Mini-QWERTY (Light) | Search Grid (Dark Obsidian) |
| :---: | :---: | :---: |
| <img src="store_assets/screenshots/Screenshot_20261104-231325.png" width="240" alt="Keyboardy Settings and Live Chat Test Sandbox in Warm Linen light mode"> | <img src="store_assets/screenshots/Screenshot_20261104-231351.png" width="240" alt="Keyboardy Memes search with collapsible Mini-QWERTY keyboard in light mode"> | <img src="store_assets/screenshots/Screenshot_20261104-231414.png" width="240" alt="Keyboardy Memes search grid in Dark Obsidian mode"> |

| In-App Search & Word Suggestions | Direct Image Insertion | Recent Searches History |
| :---: | :---: | :---: |
| <img src="store_assets/screenshots/Screenshot_20261107-174511.png" width="240" alt="Keyboardy in-app image search with offline word suggestions"> | <img src="store_assets/screenshots/Screenshot_20261107-174645.png" width="240" alt="Keyboardy full-grid image search results inserted directly into an app"> | <img src="store_assets/screenshots/Screenshot_20261107-174652.png" width="240" alt="Keyboardy recent searches history view"> |

## Google Play Closed Testing (Android Beta: v1.2.1)

> [!IMPORTANT]
> **Android Closed Testing (v1.2.1, Build 17) is active now.** Help Keyboardy unlock full Google Play production access by joining our tester group and trying the app across multiple days.

- **1. Google Group (Join first):** [Medusko App Testers](https://groups.google.com/g/medusko-app-testers)
- **2. Web Opt-In Link:** [Become a Tester on Google Play](https://play.google.com/apps/testing/com.medusko.keyboardy)
- **3. Android Download Link:** [Download Keyboardy on Google Play](https://play.google.com/store/apps/details?id=com.medusko.keyboardy)

### Tester Instructions
1. Join the **[Medusko App Testers](https://groups.google.com/g/medusko-app-testers)** group using the same Google account signed into Google Play on your Android phone.
2. Open the Web Opt-In link and tap **"Become a tester"**, then install **Keyboardy v1.2.1** from the Android link.
3. Enable **Keyboardy** in system settings, open the app across several days during the 14-day window, and test both **Regular Typing Mode** and **Image & GIF Search**.
4. Leave short written feedback directly on the Play Store listing (**"Write feedback to the developer"**) and **keep Keyboardy installed for at least 14+ days** until production approval completes. Mutual developer testing is always welcome.

## Live Links & Downloads

- **Releases:** [github.com/medusko/Keyboardy/releases](https://github.com/medusko/Keyboardy/releases)
- **Changelog:** [CHANGELOG.md](CHANGELOG.md)
- **Privacy Policy:** [medusko.github.io/privacy/#keyboardy](https://medusko.github.io/privacy/#keyboardy)

### Install via Homebrew (macOS)

```bash
brew install --cask medusko/tap/keyboardy
```

*Or add the tap first:*
```bash
brew tap medusko/tap
brew install --cask keyboardy
```

### Pre-built Binaries (GitHub Releases)

We publish independent per-platform releases so Android and macOS can evolve at their own pace. All minor improvements and updates are tracked in detail in [**CHANGELOG.md**](CHANGELOG.md):

- **[Download Keyboardy for macOS (`Keyboardy-macOS-v1.2.0.dmg` / `.zip`)](https://github.com/medusko/Keyboardy/releases/tag/macos-v1.2.0)** *(Production v1.2.0: Pure Black Dark OLED mode, scalable 1x to 4x grid density, transparent cutout alpha checkerboard, HTTPS/SSRF and Secure Input privacy hardening, and 1-click HID auto-paste)*
- **[Download Keyboardy for Android (`Keyboardy-Android-v1.2.1.apk`)](https://github.com/medusko/Keyboardy/releases/tag/android-v1.2.1)** *(Android v1.2.1, Build 17: Android 15+ edge-to-edge display support, R8 DEX code optimization, Pure Black Dark OLED mode, Regular Typing Mode with 100% offline word suggestions, `Type` / `Images` toggle, and scalable 1x to 4x grid columns)*

## Key Features

1. **100% Free Hybrid Search Engine (Zero API Keys Required):**
   - **Headless Google Images WebView (`G`):** Runs an invisible `WebView` / `WKWebView` that executes Google Images (`udm=2` / `tbs=itp:animated` for GIFs) and extracts full-resolution image and GIF URLs alongside thumbnails.
   - **Instant Web Image Search:** Fetches 30+ high-res images and Tenor/Giphy GIFs over async HTTP in ~150 ms so the grid populates immediately while Google WebView finishes hydrating.
   - **Optional API Key Support:** Includes optional support for **SerpApi** or **Brave Search API** keys in settings if desired.

2. **Two Search Workflows (Android & macOS):**
   - **Workflow 1: Zero-Typing / In-Place Search:**
     - **Android:** Type your search words (e.g., `party parrot`) inside your chat box using your default keyboard, switch to **Keyboardy**, and tap any image or GIF to replace `party parrot` and automatically switch back.
     - **macOS:** Highlight text or type in your chat box, press **`Option + Shift + Space`** (or your custom shortcut), and click or press `Return` on any result to replace the text and auto-paste the image directly into your active chat app.
   - **Workflow 2: Direct Picker Search:**
     - **Android:** Switch to Keyboardy anytime and use its collapsible Mini-QWERTY pad with offline word suggestions.
     - **macOS:** Click the **Keyboardy** icon in your macOS Menu Bar (or press **`Option + Shift + Space`**) and filter by `All`, `GIFs`, `Memes`, `Reactions`, or `Stickers`.

3. **Smart Format & Animated GIF Preservation:**
   - Detects real image formats (`image/gif`, `image/png`, `image/webp`, `image/jpeg`) via magic bytes.
   - Preserves animated GIFs byte-for-byte (`image/gif` on Android `CommitContent`; `public.file-url` + `com.compuserve.gif` on macOS `NSPasteboard` so Slack, Discord, and Messages never flatten animations).
   - Automatically transcodes static WebP images to PNG for universal compatibility.

4. **macOS Permissions & Insertion Mechanisms:**
   - **Native Drag-and-Drop:** Dragging any image or animated GIF out of the search grid into another app (Messages, Slack, Discord, Chrome, Finder) uses standard macOS pointer event streaming and works out of the box with **zero permissions**.
   - **1-Click Auto-Paste (`Cmd+V`):** Clicking an image activates your target chat app and synthesizes `Cmd+V` to paste the image immediately. macOS security requires **Accessibility access** (`AXIsProcessTrusted`) for any application simulating keystrokes into other apps. Keyboardy prompts on first launch and provides an in-app banner with a 1-click shortcut to `System Settings > Privacy & Security > Accessibility`. If Accessibility is not enabled, Keyboardy copies the image to the clipboard and guides you to paste manually with `Cmd+V`.

## Codebase Architecture & 1-to-1 Platform Mapping

Both platforms live in this repository (`app/` for Android and `macos/` for macOS) and share a 1-to-1 architectural mapping:

| Feature Area | Android (`app/src/main/java/com/medusko/keyboardy/...`) | macOS (`macos/Sources/...`) |
| :--- | :--- | :--- |
| **Search & Scrapers** | [`ImageSearchRepository.kt`](app/src/main/java/com/medusko/keyboardy/search/ImageSearchRepository.kt) & [`SearchParsers.kt`](app/src/main/java/com/medusko/keyboardy/search/SearchParsers.kt) | [`ImageSearchRepository.swift`](macos/Sources/KeyboardyCore/ImageSearchRepository.swift) & [`SearchParsers.swift`](macos/Sources/KeyboardyCore/SearchParsers.swift) |
| **Headless Google JS** | [`HeadlessGoogleWebViewSearcher.kt`](app/src/main/java/com/medusko/keyboardy/search/HeadlessGoogleWebViewSearcher.kt) | [`HeadlessGoogleWebViewSearcher.swift`](macos/Sources/KeyboardyCore/HeadlessGoogleWebViewSearcher.swift) |
| **Filters & Models** | [`ImageResult.kt`](app/src/main/java/com/medusko/keyboardy/search/ImageResult.kt) | [`ImageResult.swift`](macos/Sources/KeyboardyCore/ImageResult.swift) |
| **Image Insertion** | [`ImageCommitHelper.kt`](app/src/main/java/com/medusko/keyboardy/ime/ImageCommitHelper.kt) | [`ImageCommitService.swift`](macos/Sources/KeyboardyCore/ImageCommitService.swift) |
| **Settings & Prefs** | [`KeyboardyPrefs.kt`](app/src/main/java/com/medusko/keyboardy/prefs/KeyboardyPrefs.kt) & [`MainActivity.kt`](app/src/main/java/com/medusko/keyboardy/MainActivity.kt) | [`KeyboardyPrefs.swift`](macos/Sources/KeyboardyCore/KeyboardyPrefs.swift) & [`SettingsView.swift`](macos/Sources/KeyboardyApp/SettingsView.swift) |
| **Picker Grid & Theme** | [`KeyboardyImeService.kt`](app/src/main/java/com/medusko/keyboardy/ime/KeyboardyImeService.kt) & [`ThemePalette.kt`](app/src/main/java/com/medusko/keyboardy/theme/ThemePalette.kt) | [`KeyboardyPickerView.swift`](macos/Sources/KeyboardyApp/KeyboardyPickerView.swift) & [`ThemePalette.swift`](macos/Sources/KeyboardyApp/ThemePalette.swift) |

## Build & Run

### 1. Android (`app/`)

```bash
export JAVA_HOME="/opt/homebrew/opt/openjdk@21/libexec/openjdk.jdk/Contents/Home"
./gradlew assembleDebug testDebugUnitTest
```
The installable APK is generated at `app/build/outputs/apk/debug/app-debug.apk`:
```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

### 2. macOS (`macos/`)

#### Option A: Homebrew (Recommended)
```bash
brew install --cask medusko/tap/keyboardy
```

#### Option B: Pre-built DMG / ZIP
Download `Keyboardy-macOS-v1.2.0.dmg` from [GitHub Releases](https://github.com/medusko/Keyboardy/releases), mount the DMG, and drag `Keyboardy.app` to `/Applications`.

#### Option C: Build from Source
```bash
cd macos
./build_app.sh --package
open build/Keyboardy.app
```
This builds `macos/build/Keyboardy.app` along with release installers in `macos/build/`.

### 3. Local Test Studio (`test_site/`)

Open the interactive test studio in your default browser:
```bash
open test_site/index.html
```
Click inside the message input box, trigger Keyboardy (`Option + Shift + Space` or menu bar icon), and click any image to verify auto-paste, or drag-and-drop directly into the drop zone.

## Contact

- **Website:** [medusko.com](https://medusko.com)
- **Support:** [support@medusko.com](mailto:support@medusko.com)
- **Privacy:** [privacy@medusko.com](mailto:privacy@medusko.com)
- **Social:** [@meduskodev](https://twitter.com/meduskodev)
