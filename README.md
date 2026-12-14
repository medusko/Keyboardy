# Keyboardy — Zero-Step Google Image & GIF Keyboard (Android & macOS)

**Keyboardy** lets you search Google Images, Memes, Stickers, and animated GIFs with **zero API keys required** (`G` Headless Google Images + `⚡` Instant Web) and immediately insert them directly into **Slack, Apple/Google Messages, WhatsApp, Discord, Signal, or Telegram**—without saving files or opening a file picker.

---

## 🧪 Google Play Closed Testing (Join the Android Beta: v1.1.0)

> [!IMPORTANT]
> **Android Closed Testing (v1.1.0, Build 14) is active now!** Help Keyboardy unlock full Google Play production access by joining our tester group and trying the app across multiple days.

- **1. Google Group (Join first):** [Medusko App Testers](https://groups.google.com/g/medusko-app-testers)
- **2. Web Opt-In Link:** [Become a Tester on Google Play](https://play.google.com/apps/testing/com.medusko.keyboardy)
- **3. Android Download Link:** [Download Keyboardy on Google Play](https://play.google.com/store/apps/details?id=com.medusko.keyboardy)

### Tester Instructions:
1. Join the **[Medusko App Testers](https://groups.google.com/g/medusko-app-testers)** group using the same Google account signed into Google Play on your Android phone.
2. Open the Web Opt-In link and tap **"Become a tester"**, then install **Keyboardy v1.1.0** from the Android link.
3. Enable **Keyboardy** in system settings, open the app across several days during the 14-day window, and test both **Regular Typing Mode** and **Image & GIF Search**.
4. Leave short written feedback directly on the Play Store listing (**"Write feedback to the developer"**) and **keep Keyboardy installed for at least 14+ days** until production approval completes. Mutual developer testing is always welcome!

---

## 📥 Downloads & Installation

### 🍺 Install via Homebrew (macOS)

The fastest and easiest way to install and keep Keyboardy updated on macOS:

```bash
brew install --cask medusko/tap/keyboardy
```

*Or add the tap first:*
```bash
brew tap medusko/tap
brew install --cask keyboardy
```

---

### 📦 Pre-built Binaries (GitHub Releases)

We publish independent per-platform releases so Android and macOS can evolve at their own pace. All minor improvements and updates are tracked in detail in our [**CHANGELOG.md**](CHANGELOG.md):

- 💻 **[Download Keyboardy for macOS (`Keyboardy-macOS-v1.1.0.dmg` / `.zip`)](https://github.com/medusko/Keyboardy/releases/tag/macos-v1.1.0)** *(Production v1.1.0: scalable 1x to 4x grid density, transparent cutout alpha checkerboard, HTTPS/SSRF and Secure Input privacy hardening, and 1-click HID auto-paste)*
- 📱 **[Download Keyboardy for Android (`Keyboardy-Android-v1.1.0.apk`)](https://github.com/medusko/Keyboardy/releases/tag/android-v1.1.0)** *(Android v1.1.0, Build 14: Regular Typing Mode with 100% offline word suggestions, `Type` / `Images` toggle, scalable 1x to 4x grid columns, System/Dark/Light themes, and tactile haptics)*
- 📋 **[View All Releases & Full Changelog](CHANGELOG.md)**

---

## Key Features

1. **100% Free Hybrid Search Engine (Zero API Keys Required):**
   - **Headless Google Images WebView (`G`):** Runs an invisible `WebView` / `WKWebView` that executes Google Images (`udm=2` / `tbs=itp:animated` for GIFs) and extracts full-resolution image and GIF URLs alongside thumbnails.
   - **Instant Web Image Search (`⚡`):** Fetches 30+ high-res images and Tenor/Giphy GIFs over async HTTP in ~150ms so the grid populates immediately while Google WebView finishes hydrating.
   - **Optional API Key Support:** Includes optional support for **SerpApi** or **Brave Search API** keys in settings if desired.

2. **Two Effortless Search Workflows (Android & macOS):**
   - **Workflow 1 — Zero-Typing / In-Place Search:**
     - **Android:** Type your search words (e.g., `party parrot`) right inside your chat box using Gboard → switch to **Keyboardy** → tap any image/GIF to replace `party parrot` and automatically switch back to Gboard.
     - **macOS:** Highlight text or type in your chat box → press **`⌥ ⇧ Space`** (or your custom shortcut) → click or press `Return` on any result to replace the text and auto-paste the image directly into your active chat app!
   - **Workflow 2 — Direct Picker Search:**
     - **Android:** Switch to Keyboardy anytime and use its collapsible Mini-QWERTY pad.
     - **macOS:** Click the **Keyboardy** icon in your macOS Menu Bar (or press **`⌥ ⇧ Space`**) and filter by `All`, `GIFs`, `Memes`, `Reactions`, or `Stickers`.

3. **Smart Format & Animated GIF Preservation:**
   - Detects real image formats (`image/gif`, `image/png`, `image/webp`, `image/jpeg`) via magic bytes.
   - Preserves animated GIFs byte-for-byte (`image/gif` on Android `CommitContent`; `public.file-url` + `com.compuserve.gif` on macOS `NSPasteboard` so Slack/Discord/Messages never flatten animations).
   - Automatically transcodes static WebP images to PNG for universal compatibility.

4. **macOS Permissions & Insertion Mechanisms:**
   - **Native Drag-and-Drop:** Dragging any image or animated GIF out of the search grid into another app (Messages, Slack, Discord, Chrome, Finder) uses standard macOS pointer event streaming and works out-of-the-box with **zero permissions**.
   - **1-Click Auto-Paste (`⌘V`):** Clicking an image activates your target chat app and synthesizes `⌘V` to paste the image immediately. macOS security strictly requires **Accessibility access** (`AXIsProcessTrusted`) for any application simulating keystrokes into other apps. Keyboardy proactively prompts on first launch and provides an in-app banner with a 1-click shortcut to `System Settings > Privacy & Security > Accessibility`. If Accessibility is not enabled, Keyboardy copies the image to the clipboard and guides you to paste manually with `⌘V`.

---

## 🗺️ Codebase Architecture & 1-to-1 Platform Mapping

Both platforms live in this repository (`app/` for Android and `macos/` for macOS) and share a 1-to-1 architectural mapping:

| Feature Area | Android (`app/src/main/java/com/medusko/keyboardy/...`) | macOS (`macos/Sources/...`) |
| :--- | :--- | :--- |
| **Search & Scrapers** | [`ImageSearchRepository.kt`](app/src/main/java/com/medusko/keyboardy/search/ImageSearchRepository.kt) & [`SearchParsers.kt`](app/src/main/java/com/medusko/keyboardy/search/SearchParsers.kt) | [`ImageSearchRepository.swift`](macos/Sources/KeyboardyCore/ImageSearchRepository.swift) & [`SearchParsers.swift`](macos/Sources/KeyboardyCore/SearchParsers.swift) |
| **Headless Google JS** | [`HeadlessGoogleWebViewSearcher.kt`](app/src/main/java/com/medusko/keyboardy/search/HeadlessGoogleWebViewSearcher.kt) | [`HeadlessGoogleWebViewSearcher.swift`](macos/Sources/KeyboardyCore/HeadlessGoogleWebViewSearcher.swift) |
| **Filters & Models** | [`ImageResult.kt`](app/src/main/java/com/medusko/keyboardy/search/ImageResult.kt) | [`ImageResult.swift`](macos/Sources/KeyboardyCore/ImageResult.swift) |
| **Image Insertion** | [`ImageCommitHelper.kt`](app/src/main/java/com/medusko/keyboardy/ime/ImageCommitHelper.kt) | [`ImageCommitService.swift`](macos/Sources/KeyboardyCore/ImageCommitService.swift) |
| **Settings & Prefs** | [`KeyboardyPrefs.kt`](app/src/main/java/com/medusko/keyboardy/prefs/KeyboardyPrefs.kt) & [`MainActivity.kt`](app/src/main/java/com/medusko/keyboardy/MainActivity.kt) | [`KeyboardyPrefs.swift`](macos/Sources/KeyboardyCore/KeyboardyPrefs.swift) & [`SettingsView.swift`](macos/Sources/KeyboardyApp/SettingsView.swift) |
| **Picker Grid & Theme** | [`KeyboardyImeService.kt`](app/src/main/java/com/medusko/keyboardy/ime/KeyboardyImeService.kt) & [`ThemePalette.kt`](app/src/main/java/com/medusko/keyboardy/theme/ThemePalette.kt) | [`KeyboardyPickerView.swift`](macos/Sources/KeyboardyApp/KeyboardyPickerView.swift) & [`ThemePalette.swift`](macos/Sources/KeyboardyApp/ThemePalette.swift) |

---

## Building From Source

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
Download `Keyboardy-macOS-v1.1.0.dmg` from [GitHub Releases](https://github.com/medusko/Keyboardy/releases), mount the DMG, and drag `Keyboardy.app` to `/Applications`.

#### Option C: Build from Source
```bash
cd macos
./build_app.sh --package
open build/Keyboardy.app
```
This builds `macos/build/Keyboardy.app` along with release installers in `macos/build/`.

### 3. Testing with the Local Test Studio (`test_site/`)

Open the interactive test studio in your default browser:
```bash
open test_site/index.html
```
Click inside the message input box, trigger Keyboardy (`⌥ ⇧ Space` or menu bar icon), and click any image to verify auto-paste, or drag-and-drop directly into the drop zone.

---

## 📬 Contact & Support

- **Website:** [medusko.com](https://medusko.com)
- **Support Contact:** [support@medusko.com](mailto:support@medusko.com)
- **Social:** [@meduskodev on Twitter](https://twitter.com/meduskodev)

