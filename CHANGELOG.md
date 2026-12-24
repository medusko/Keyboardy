# Changelog

All notable changes to the **Keyboardy** project (Android & macOS) will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

---

## [android-v1.2.1] - 2026-12-22

### v1.2.1 Release Highlights (`versionName = "1.2.1"`, `versionCode = 17`)
- **R8 DEX Code Optimization & Shrinking:**
  - Enabled R8 minification, obfuscation, and resource shrinking for release builds (`93.25%` obfuscation, `92.75%` optimization, `93.05%` shrinking), reducing uncompressed DEX size from `18.94 MB` to `5.49 MB` and bundling `r8.json` and `proguard.map` metadata for Google Play Console.
- **Android 15+ Edge-to-Edge Migration:**
  - Adopted `enableEdgeToEdge()` via `androidx.activity:activity-ktx:1.12.4` for backward-compatible edge-to-edge rendering across Android 8.0 through Android 16, handling system bar, display cutout, and IME insets across the top bar, scroll content, and AdMob container.
  - Removed deprecated `android:statusBarColor` and `android:navigationBarColor` XML theme parameters, removed deprecated `Window.setStatusBarColor` and `Window.setNavigationBarColor` calls, synchronized navigation bar icon contrast on the IME window, and updated AndroidX, Material (`1.13.0`), and Google Mobile Ads (`24.7.0`) libraries.

---

## [android-v1.2.0] - 2026-12-21

### v1.2.0 Release Highlights (`versionName = "1.2.0"`, `versionCode = 15`)
- **Pure Black Dark OLED Mode:**
  - Added a dedicated **Dark OLED** theme option (`#000000` background, cards, suggestion strip, bottom clearance bar, and pixel-off keyboard tray) paired with `#0D1016` elevated keycaps and crisp `#384152` slate outlines for OLED displays.
  - Added a custom crescent-and-stars vector icon (`ic_oled_mode`) and updated the top app bar theme button to cycle cleanly across Dark Mode, Dark OLED, and Light Mode.
  - Updated live IME style diffing and transparent cutout alpha checkerboards (`#161A22` / `#090B0F`) so switching between Dark Mode and Dark OLED updates all keyboard surfaces immediately.
- **Repository & Release Pipeline Cleanup:**
  - Removed merged pre-release branches and synchronized `production` and `main` release branch automation.

---

## [macos-v1.2.0] - 2026-12-21

### v1.2.0 Release Highlights (`versionName = "1.2.0"`, `Build 11`)
- **Pure Black Dark OLED Mode (1-to-1 Android Parity):**
  - Added **Dark OLED** (`#000000` surfaces with `#384152` crisp outlines and `#0D1016` controls) alongside System (Auto), Dark, and Light modes in Settings and the top-bar quick theme switcher.
  - Tuned transparent PNG/WebP alpha checkerboards for Dark OLED contrast and synchronized automatic white menu bar icon selection.

---

## [android-v1.1.0] - 2026-12-11

### 🚀 v1.1.0 Release Highlights (`versionName = "1.1.0"`, `versionCode = 14`)
- **v1.1.0 Closed Testing & Release Milestone:** Consolidated all `RC1` through `RC3` improvements into `v1.1.0` (`Build 14`) for Google Play Closed Testing and direct signed APK distribution.
- **Primary Keyboard Regular Typing Mode:**
  - Added a `Type` / `Images` mode toggle in the keyboard top bar, synchronized with **"Keyboardy as Primary Keyboard"** in Settings and an optional **"Switch to Regular Typing Mode after inserting image"** toggle.
  - Includes context-aware `Send`, `Search`, `Go`, `Next`, `Done`, and `↵` action keys, sentence auto-capitalization, double-tap Shift for Caps Lock (`⇪`), 1-tap `Paste`, repeating backspace, and **100% offline local word suggestions and contraction fixes** (automatically suppressed on password, PIN, URI, and email fields).
- **Zero-API-Key Hybrid Search & Scalable Grid:**
  - Combines Headless Google Images WebView (`G`) and Instant Web (`⚡`) search for images, memes, stickers, and animated GIFs, with scalable `1x` to `4x` grid column density and full aspect-ratio previews.
- **Themes, Layout & Privacy:**
  - Includes System Default, Dark Mode, and Light Mode themes, clean bottom navigation bar clearance, SafeSearch defaults with compile-time distribution flags, strict HTTPS-only networking, streamlined API Key `(i)` info popup, and `What's New in v1.1.0` in the About dialog.

---

## [macos-v1.1.0] - 2026-12-11

### 🚀 Production Release Highlights (`versionName = "1.1.0"`, `Build 10`)
- **Feature & UI Parity with Android `v1.1.0`:** Official macOS Production Release aligned 1-to-1 with Android `v1.1.0`.
- **Scalable `1x` to `4x` Grid Density:** Switch between `1x Feed`, `2x Large`, `3x Grid`, and `4x Compact` from the live Grid chip or Settings with dynamic tile heights.
- **Transparent Cutouts & Alpha Checkerboard:** Unified `Transparent` filter prioritizes PNG and WebP cutouts and renders a theme-aware alpha checkerboard backdrop.
- **HTTPS-Only SSRF & Accessibility Privacy Hardening:** Enforces strict `https://` URLs, blocks octal/hex/decimal/shorthand IPv4 literals, CGNAT, IPv4-mapped IPv6, IPv6 ULA, and single-label LAN hostnames, guards `AXSecureTextField` and `IsSecureEventInputEnabled()` sessions, and scopes the global key monitor strictly to when enabled.
- **Compact API Key `(i)` Info Popup & Source Badge Legend:** Added an interactive `(i)` popup explaining optional Brave/SerpApi CAPTCHA bypass alongside an Android-matched image source badge legend.

---

## [android-v1.0.1-RC3] - 2026-11-28

### 🌟 Release Candidate 3 Highlights
- **Keyboardy as Primary Keyboard (Regular Typing Mode)**:
  - Added a **`Type` ↔ `Images`** mode toggle directly in the keyboard's top bar and a synchronized **"Keyboardy as Primary Keyboard"** setting under **Typing & Search Behavior**.
  - Collapses the tall image grid to normal keyboard height so you can type text directly into any app without switching keyboards.
  - Added an optional **"Switch to Regular Typing Mode after inserting image"** setting so Keyboardy smoothly transitions to text typing right after committing an image or GIF.
  - Includes context-aware `Send` / `Search` / `Go` / `Next` / `Done` / `↵` action keys, sentence auto-capitalization, double-tap Shift for **Caps Lock (`⇪`)**, 1-tap **`Paste`**, surrogate-pair-safe repeating backspace, and **100% offline local word suggestions & contraction fixes** (automatically suppressed on password, PIN, URI, and email fields).
- **Streamlined Settings & API Key Info Popup**:
  - Replaced the inline API key explanation block with a clean **`API Key`** header and right-justified **`(i)`** information popup dialog.
- **Cross-Platform Security & Privacy Parity (macOS)**:
  - Upgraded macOS URL validation to strictly enforce `https://` and block octal/hex/decimal/shorthand IPv4 literals, CGNAT, IPv4-mapped IPv6, IPv6 ULA, and single-label LAN hostnames.
  - Hardened macOS Accessibility auto-read to block `AXSecureTextField`, credential-labeled inputs, and `IsSecureEventInputEnabled()` sessions, and scoped the global inline-trigger key monitor strictly to when enabled.

---

## [android-v1.0.1-RC2] - 2026-11-10

### 🌟 Release Candidate 2 Highlights
- **AdMob SDK & Google Ads Integration**:
  - Integrated official Google Mobile Ads SDK with test banner support.
  - Declared `AD_ID` permission and configured official AdMob application ID.
- **Search Filtering Fixes**:
  - Fixed image type filter so Transparent, Clipart, and Line Art searches strictly enforce transparency parameters.
- **Icon Selector Removal**:
  - Removed app launcher icon selection capability, standardizing on the clean Medusko gold icon.
- **Network & Privacy Hardening**:
  - Enforced strict HTTPS-only network requests across all search parsers and image downloaders.
- **Lagatron-Aligned Theme Switcher Settings**:
  - Added dedicated **Theme Mode** card matching Lagatron's design with three options:
    - **System Default** (default): Follows Android system-wide dark or light mode setting.
    - **Dark Mode**: Deep navy backgrounds with warm gold/amber accents.
    - **Light Mode**: High-contrast clean surfaces with preserved status bar icons.
  - Updated top-bar quick toggle icon to reflect current mode: **Sun icon in Light Mode**, **Moon icon in Dark Mode**.
- **Lagatron-Aligned Status Pill**:
  - Matched IME status indicator to Lagatron's exact design & proportions: 26dp pill height, text **`ACTIVE`** in bold 11.5sp with 0.03 letter spacing, 7dp circular dot, 6dp spacing, 10dp horizontal padding, and `#00C853` green with 15% opacity background and 1dp border.
- **Bottom Navigation Clearance & Standard Mode Spacing**:
  - Fixed standard-height mode clearance so the system navigation bar (gesture line, back arrow, and keyboard switcher globe) sits cleanly in the bottom tray below the keys without overlapping the `Space` or `Search` buttons.
  - In Image Selection view (when typing pad is lowered/hidden), the bottom spacer dynamically contracts to 8dp so image results fill the screen all the way down.
- **Custom Medusko Vector App Icon**:
  - Designed a brand new vector line-art app launcher icon matching Medusko's obsidian & warm gold aesthetic (`#0D111A` / `#FFA726` / `#F59E0B`).
  - Features an isometric keyboard chassis with glowing keycaps, holographic projection rays, a hovering photo frame with twin mountain peaks and a radiant rising sun, and the signature pill "RC2" badge matching Lagatron.
- **Keyboard Selection Text Streamlining**:
  - Simplified system Input Method name from `Keyboardy (Image & GIF Search)` to **`Keyboardy`**.
  - Updated subtype summary text from `Google Image & GIF Search` to clean **`Image & GIF Search`** (removed third-party brand naming).
- **Theme-Aware Vector Icons**:
  - Replaced emojis in text selection context action bar (Paste, Copy, Cut, Select All) with Material vector drawables (`ic_paste`, `ic_copy`, `ic_cut`, `ic_select_all`) that dynamically tint in dark and light modes.
  - Replaced emojis in word suggestion bar with vector icons (`ic_check` for spell corrections, `ic_sparkle` for default suggestions).
  - Added dedicated vector icons for grid columns (`ic_grid`) and fullscreen toggle (`ic_fullscreen`).
  - Retained the lightning/thunderbolt (`⚡`) engine indicator.
- **Top-Right Close Button in About Dialog**:
  - Added an interactive `X` icon button in the top-right corner of the About Keyboardy dialog header matching the dialog theme and providing single-tap dismissal.

---

## [android-v1.0.1-RC1.1] - 2026-11-04

### 🌟 Release Candidate 1.1 Highlights
- **Unfiltered Mode Terminology & Play Store Compliance**:
  - Replaced SafeSearch and explicit content labels with clean **"Unfiltered Mode"** toggle across UI and settings.
  - Integrated compile-time `BuildConfig` flags (`SHOW_ADS`, `ENABLE_NSFW`) supporting dual distribution flavors (Ad-supported Google Play vs. free & open-source GitHub builds).
  - Dynamically hides the Unfiltered Mode configuration toggle if disabled at compile time for 100% compliance with Google Play Store policies.
- **Resource & Support Quick Links**:
  - Enhanced About Keyboardy dialog with dedicated **Links & Resources** grid:
    - *Full Changelog ↗*, *All Releases ↗*, *Source Code ↗*, and *Sponsor / Support ☕ ↗* linking directly to GitHub Sponsors.
- **Build & Artifact Modernization**:
  - Incremented version to **v1.0.1-RC1.1 (Build 9)**.
  - Automated Release & Wireless ADB mass update workflow.

---

## [macos-v1.0.1-RC1.1] - 2026-11-04

### 🌟 Release Candidate 1.1 Highlights
- **Unfiltered Mode Terminology**:
  - Renamed SafeSearch setting to **"Unfiltered Mode (SafeSearch Off)"** with descriptive help text.
- **Community & Sponsorship Links**:
  - Added dedicated **Sponsor ☕** resource action button in the macOS About view.
- **Homebrew Cask Compatibility**:
  - Packaged universal binary `.dmg` ready for installation via Homebrew Tap (`brew install --cask keyboardy`).
- **Build & Artifact Modernization**:
  - Incremented version to **v1.0.1-RC1.1 (Build 9)**.

---

## [macos-v1.0.1-RC1] - 2026-11-04

### Added & Enhanced
- **Refined macOS-Native "About Keyboardy" Experience:**
  - Redesigned the About view to seamlessly reflect the macOS app design system:
    - High-resolution Retina App Icon hero badge with squircle rounding, subtle drop shadow, and border.
    - Live system status indicators displaying 1-Click Auto-Paste accessibility readiness, active global hotkey (`⌘⌥K`), and universal binary architecture (Apple Silicon & Intel).
    - Zero-Step workflow feature pillars featuring native SF Symbols: 1-Click Auto-Paste (`bolt.fill`), Native Drag & Drop (`hand.draw.fill`), Looping Tenor GIFs (`play.circle.fill`), and Zero Telemetry (`lock.shield.fill`).
    - Dedicated Release Notes & What's New section detailing recent beta improvements.
    - Interactive macOS quick-action link buttons: *Full Changelog*, *All Releases*, *Source Code*, *macOS Accessibility Settings*, and *Launch Test Studio*.
- **Integrated Release Candidate & What's New:**
  - Relocated release notes, improvement logs, and external links from the main settings scrollview into the dedicated About view, keeping Settings uncluttered and focused on configuration.
- **Release Candidate 1 Milestone:**
  - Transitioned versioning from `beta#` to **Release Candidate 1 (`v1.0.1-RC1`, Build 8)**.

---

## [android-v1.0.1-RC1] - 2026-11-04

### Added & Enhanced
- **Release Candidate 1 (RC1) Milestone:**
  - Transitioned versioning to **Release Candidate 1 (`v1.0.1-RC1`, Build 8)**.
- **Enhanced About Keyboardy Dialog:**
  - Added recent improvements and What's New release details inside the About dialog.
  - Added direct link to the Full Changelog.
  - Dynamically displays active Release Candidate build info.

---

## [android-v1.06] - 2026-11-04

### Changed
- **Integrated Blue Boundary Bar Directly on Top of Keyboard:**
  - Removed all floating layers, separate outer containers, and gaps.
  - Attached the 3dp accent blue boundary bar directly across the top edge of the keyboard view (`MATCH_PARENT` width), cleanly and solidly defining the top border of Keyboardy.

---

## [android-v1.05] - 2026-11-04

### Changed & Fixed
- **Full-Width Rounded Blue Boundary Line Across the Top:**
  - Removed the drawer-style pill bar and restored the prominent blue line running across the entire top of the keyboard (`MATCH_PARENT` with 12dp horizontal margin).
  - Rounded off both ends/edges of the blue line for a smooth, modern aesthetic.
- **True Transparent Background Behind Top Boundary:**
  - Positioned the blue boundary line in a transparent container (`ime_top_boundary`) with transparent IME window backing, so the underlying host app is clearly visible behind and above the blue line.
- **Curved Keyboard Body Sheet:**
  - Wrapped keyboard controls into `keyboard_body_sheet` with 16dp rounded top corners in standard mode, cleanly demarcating the keyboard from the host application.

---

## [android-v1.04] - 2026-11-04

### Changed & Fixed
- **Auto-Lower Keyboard on Settings Transition:**
  - Configured the top bar's Settings button (`⚙️`) to immediately dismiss and lower the IME window (`requestHideSelf(0)`), ensuring the settings screen and sandbox are unobstructed when switching to settings.
- **Removed Slider-Style Gray Line:**
  - Eliminated the gray slider handle bar at the top of the keyboard to streamline the interface and remove visual clutter.
- **Modern Rounded Blue Bar & Transparent Curved Sheet:**
  - In standard (non-full screen) mode, the blue boundary indicator is now a sleek, centered rounded capsule (56dp wide x 4dp height with 3dp corner radius) with transparent padding.
  - Set the IME dialog window to transparent and shaped the keyboard's top with 18dp rounded corners, creating a modern floating bottom-sheet aesthetic that blends smoothly with the active host app.

---

## [android-v1.03] - 2026-11-04

### Added
- **Direct Keyboard Settings Access (Gear Button):**
  - Added a dedicated Settings button (gear icon `⚙️`) directly in the keyboard's top navigation bar to the right of the Search History button. Tapping it seamlessly opens Keyboardy's full settings and chat sandbox activity.
- **Transparent App Icon Exterior:**
  - Converted the Android launcher and app icon (`ic_app_option_1.png`) to a 32-bit RGBA format with transparent exterior corners and smooth anti-aliased edges, completely eliminating the white exterior background box on Android launchers and app switchers.
- **Top Boundary Line & Host App Touch-Return Indicator:**
  - Added a vibrant divider line (`ime_top_line`) and centered pill grab bar (`ime_top_handle`) across the very top edge of the keyboard view. Clearly demarcates where Keyboardy ends so users know where to scroll or tap back into their active host app.
- **Full Screen Mode Setting & Live Height Switcher:**
  - Added a "Full Screen Mode" checkbox in Keyboardy Settings (`MainActivity`) and an on-the-fly height toggle chip (`⛶ Height: Standard` / `⛶ Height: Full`) directly in the keyboard's filter bar.
  - Standard mode maintains ~74% height to keep host app conversation and input fields visible above, while Full Screen mode expands to ~96% screen height for immersive image and GIF browsing.

---

## [android-v1.02] - 2026-11-04

### Added
- **Tactile Physical Haptic Feedback:**
  - Integrated Android hardware `Vibrator` / `VibratorManager` with `VibrationEffect.createPredefined(VibrationEffect.EFFECT_CLICK)` on key touch, guaranteeing crisp tactile physical vibration across Pixel and Android devices regardless of system-wide touch feedback settings.
- **Dynamic Thumbnail Scaling & Grid Column Setting (Break 3x Grid):**
  - Added real-time Grid Scale switcher chip (`⊞ 3x Grid`) directly in the keyboard IME filter bar. Tapping it cycles dynamically between `1x Feed (Full Width)` $\rightarrow$ `2x Large` $\rightarrow$ `3x Grid` $\rightarrow$ `4x Compact` with live layout updates.
  - Added dedicated "Thumbnail Scale & Columns (Break 3x Grid)" settings section in `MainActivity` allowing users to configure default grid density and break free from the 3-column constraint.
  - Dynamically calculates thumbnail heights (up to 210dp for 1x feed) so full images can be viewed with high detail.
- **Full Aspect-Ratio Uncropped Preview Loading:**
  - Updated thumbnail loader to prefer original full-resolution URLs and clean uncropped Tenor/Bing streams (`normalizeTenorGifUrls` + stripped Bing `&c=7` square crop flags).
  - Prevents Google/Bing CDN server-side square crops, allowing wide and tall images/GIFs to zoom out completely to their authentic proportions.

---

## [macos-v1.0.1-beta.6] - 2026-11-04

### Fixed
- **Resolved Duplicate Image Insertion on Single Click (Double Paste Fix):**
  - **Root Cause:** In `ImageCommitService.synthesizePasteKeystroke`, keystrokes were being dispatched to **both** the system HID event tap (`.cghidEventTap`) and directly into the target process's Mach event queue via `postToPid(pid)`. Because the target application was already frontmost, macOS delivered the `⌘V` keystroke twice in the exact same millisecond (`10:25:42`), causing chat inputs and web browsers to paste two identical copies of the image.
  - **Fix:** Switched exclusively to system HID event tap dispatch (`.cghidEventTap`), matching the behavior of standard macOS accessibility utilities (Raycast, Alfred, 1Password). Keystrokes are cleanly routed once to the active frontmost window.
  - Also removed dual `postToPid` dispatch from `synthesizeSelectAllAndDelete`.
- **Added Selection In-Flight Guard:**
  - Added `guard loadingItemId == nil else { return }` in `KeyboardyViewModel.selectImageResult` and increased debounce to 400ms to guarantee rapid duplicate clicks cannot spawn overlapping commit tasks.
- **Enhanced Test Studio Diagnostics (`test_site/index.html`):**
  - Added timestamp tracking on `Keydown: ⌘V` and pasteboard events to detect and visually flag rapid duplicate pastes within 150ms.

---

## [macos-v1.0.1-beta.5] - 2026-11-04

### Fixed
- **Completely Eliminated Unprompted System Alert Dialogs:**
  - Removed `promptIfNeeded: true` calls from `applicationDidFinishLaunching` that caused macOS to popup the *"Keyboardy would like to control this Mac..."* dialog unprompted on startup.
  - Replaced modal permission requests with direct, non-intrusive System Settings navigation (`openAndRefreshAccessibilityPermission()`), allowing users to view or toggle settings without modal alerts blocking their screen.
- **Resolved Stale macOS TCC Permission Desynchronization:**
  - Explained and addressed the macOS bug where the GUI switch under *Device Control and Data Access* displays as **ON (blue)**, but the system's underlying TCC database rejects the binary due to cached hashes from previous builds.
  - Reset stale development TCC database entries via `tccutil reset Accessibility com.medusko.keyboardy.macos`.
  - Added in-app guidance advising users to toggle the switch **OFF and back ON** (or remove with `-` and re-add) to immediately flush the macOS TCC cache without requiring a system restart.

---

## [macos-v1.0.1-beta.4] - 2026-11-04

### Fixed
- **Eliminated Repetitive System Permission Popups on Every Click:**
  - **Root Cause:** In earlier builds, if `isAccessibilityTrusted()` returned false, `downloadAndInsertImage` was actively calling `requestAccessibilityPermission()` on *every single image click*, triggering the macOS modal dialog (*"Keyboardy would like to control this Mac..."*) and opening System Settings while aborting the paste action.
  - **Fix:** Removed the blocking permission check and modal prompt from the insertion path. Keyboardy now seamlessly copies to the clipboard, activates the target app, and executes `⌘V` paste without interruption. Permission prompts are restricted to explicit user actions (clicking "Grant" in Settings).
- **Persistent TCC Code Signing Identity:**
  - Code-signed the bundle with an explicit designated requirement (`designated => identifier "com.medusko.keyboardy.macos"`). macOS Privacy & Security (TCC) now anchors permission to the bundle ID rather than ephemeral binary hashes (`cdhash`), keeping permission persistent across rebuilds and updates.
- **Clarified System Settings Toggle Guidance:**
  - Added visual in-app banner guidance reminding users to toggle the switch next to Keyboardy to the **ON (blue)** position in `System Settings > Privacy & Security > Accessibility`.

---

## [macos-v1.0.1-beta.3] - 2026-11-03

### Fixed
- **Image Click Selection Execution (`onSelect`):**
  - **Root Cause:** When clicking on an image tile, `AspectFitImageContainerView` intercepted the `mouseDown` and `mouseUp` events before SwiftUI's outer `Button` could fire. Because `AnimatedRemoteImageView` was constructed without passing `onSelect`, `AspectFitImageContainerView.mouseUp` called `nil`, discarding the user's click completely.
  - **Fix:** Wired `onSelect: { viewModel.selectedIndex = index; viewModel.selectImageResult(item) }` directly into `AnimatedRemoteImageView`, ensuring clicking on any image result immediately triggers download and insertion.
  - Added a 350ms debounce guard on `selectImageResult` to ensure rapid double-clicks never create duplicate insertion tasks.
- **Hardware-Accurate ⌘V Keypress Simulation:**
  - Re-engineered synthetic keystrokes into a complete, authentic hardware event sequence: `Command` key-down (`.maskCommand`), 15ms delay, `V` key-down, 35ms key hold, `V` key-up, 15ms delay, and `Command` key-up.
  - Posted events to both the system HID event tap (`.cghidEventTap`) and directly to the target application's PID (`postToPid`), ensuring Chrome, Safari, Electron apps (Slack, Discord), and native macOS text fields capture the paste command every single time.
- **Universal Multi-Format Pasteboard Payloads:**
  - Expanded `NSPasteboard` payload writing to populate `public.file-url`, legacy `NSFilenamesPboardType`, `image/gif`, `com.compuserve.gif`, `image/png`, and `public.tiff` so web browsers and desktop chat apps can read image files and raw bytes seamlessly.

### Added
- **Interactive Insertion Test Studio (`test_site/index.html`):**
  - Created a local test studio with a focused chat input, drag-and-drop zone, live event inspector logging pasteboard MIME types and keystrokes, and real-time animated GIF rendering.

---

## [macos-v1.0.1-beta.2] - 2026-11-03

### Added
- **Proactive macOS Accessibility Permission Onboarding:**
  - Added initial launch permission detection: if Accessibility is not yet granted, Keyboardy automatically displays the system permission prompt.
  - Added an in-app actionable Accessibility warning banner directly under the search bar when Auto-Paste mode is active without permissions, featuring a 1-click **"Grant"** button that directly opens `System Settings > Privacy & Security > Accessibility`.
  - Added `NSAccessibilityUsageDescription` and `NSAppleEventsUsageDescription` to `Info.plist` explaining why Keyboardy needs Accessibility access (synthesizing `⌘V` to paste into active chat apps).
- **Graceful Clipboard Fallback with Guidance:**
  - When clicking an image without Accessibility permissions, Keyboardy copies the image/GIF to the clipboard and provides actionable feedback instructing the user to grant permission in System Settings for 1-step auto-paste.

### Fixed
- **1-Click Auto-Paste vs. Drag-and-Drop Conflict:**
  - **Root Cause:** Drag-and-drop uses macOS pointer event streams (`NSItemProvider`) which require zero special permissions. Keystroke synthesis (`⌘V` into external apps), however, strictly requires macOS Accessibility trust (`AXIsProcessTrusted() == true`). Without it, macOS silently drops the synthetic keystrokes. Additionally, custom mouse handling in `AspectFitImageContainerView` (`mouseDown`, `mouseDragged`, `mouseUp`) intercepted pointer events inside SwiftUI's grid, preventing clicks from firing reliably.
  - **Fix:** Decoupled image rendering from gesture handling: `AspectFitImageContainerView` now operates purely as a high-performance layer-backed frame animator, while grid tiles are standard SwiftUI `Button` elements with native `.onDrag` handlers.
- **Keystroke Registration Reliability:**
  - Switched `CGEventSource` to `.combinedSessionState` and added a 25ms key-down hold delay before posting key-up, ensuring Slack, Discord, Chrome, and Messages process the `⌘V` keystroke every time.

---

## [android-v1.01] - 2026-11-03

### Added
- **Word Suggestion & Real-Time Spell Check Bar:**
  - Added a responsive suggestion strip positioned directly above the typing pad (`container_mini_qwerty`).
  - Integrated `SpellAndSuggestionEngine` providing:
    - 0ms instant local typo corrections for frequent typing mistakes (e.g., `reciept` -> `receipt`, `dancin` -> `dancing`, `exicted` -> `excited`, `definately` -> `definitely`, `teh` -> `the`, `haply` -> `happily`, `congrats` -> `congratulations`, etc.).
    - Levenshtein distance fuzzy spell-checking (edit distance 1–2) for arbitrary misspelled words.
    - Curated GIF, reaction, emotion, and meme vocabulary.
    - Real-time prefix-matching autocomplete.
    - Fast async online completions via Google Suggest (~40ms) for internet slang, trending memes, and multi-word queries.
    - Default trending search chips (`excited`, `dancing`, `happy`, `crying`, `facepalm`, `mind blown`, `applause`, etc.) when the search bar is empty.
  - One-tap chip replacement: Tapping any chip immediately replaces the misspelled/partial word in the search box, positions the cursor, and triggers the search.

### Fixed
- **Typing Lag & Dropped Keystrokes:**
  - Replaced standard view click listeners (`setOnClickListener`) on keyboard keys with instantaneous `MotionEvent.ACTION_DOWN` touch handlers. Every character is registered on contact with immediate haptic and visual pressed feedback, completely resolving dropped keystrokes during rapid two-thumb typing and accidental touch-slop cancellations.
  - Implemented a 550ms search debounce delay during typing so background search computations and network queries never compete with the user's keystrokes.
  - Added `stopActiveLoading()` in `HeadlessGoogleWebViewSearcher` and cancellation hooks: in-flight WebView script execution and HTTP requests are immediately aborted on key-down to keep the Android UI thread 100% responsive.
  - Suppressed automatic web searches for 1-character queries, preventing heavy background DOM hydration for incomplete terms.
  - Optimized Shift state toggle: shifts letter case dynamically in-place on existing TextViews rather than tearing down and reconstructing the 35+ view hierarchy.
- **Image & Animated GIF Preview Scaling (Aspect-Fit / Zero Cropping):**
  - Updated grid preview thumbnail scale from `centerCrop` to `fitCenter` with 2dp inner padding inside `item_image_result.xml` and `ImageGridAdapter.kt`.
  - Wide horizontal GIFs and tall vertical images zoom out to fit entirely within the 3-column tile bounds with zero pixel cutoff on left, right, top, or bottom.

---

## [macos-v1.0.1-beta.1] - 2026-11-03

### Added
- **Fast Tenor GIF Integration:** Integrated streaming animated GIF extraction from Tenor (`https://tenor.com/search/<slug>-gifs`). Uses lightweight `AAAAM` animated GIF streams (~100 KB) so preview tiles animate in the search grid within ~60–100ms.
- **Native macOS Drag-and-Drop (`NSDraggingSource`):** Users can now either click any image/GIF to auto-paste, or click and drag any tile out of Keyboardy and drop it directly into Messages, Slack, Discord, Chrome, Safari, Notes, or Finder.
- **In-App Beta Version & Improvements Tracker:** Added a dedicated "BETA VERSION & WHAT'S NEW" section in Settings displaying current build details (`v1.0.1-beta.1 Build 2`), recent highlights, and direct links to the changelog and release page.
- **Single-Source Version Tracking:** Added `macos/VERSION` and `KeyboardyVersion` in `KeyboardyCore` to ensure every beta release has an explicit, traceable sub-version number across packaging, bundle plists, and UI tooltips.

### Fixed
- **GIF Playback & Continuous Looping:** Fixed AppKit layer freezing inside SwiftUI hosting views by implementing `override var wantsUpdateLayer: Bool { true }` + `override func updateLayer()` driven by a `RunLoop.main` (`.common` mode) timer. Multi-frame GIFs now loop indefinitely.
- **Search Result Accuracy & 45+ Image Results:** Replaced non-persistent WebViews with persistent `WKWebsiteDataStore` and anti-poisoning query token validation. Prevents Google `/sorry/index` CAPTCHA redirects and Bing anti-bot fallback, restoring 45+ accurate images per search.
- **1-Step Direct Auto-Paste (⌘V):** Fixed issue where clicking an image copied to clipboard but did not auto-insert. Now tracks both app activation and deactivation, yields focus to the active chat app, waits for window focus to settle, and synthesizes ⌘V reliably with AppleScript System Events fallback.
- **Dark/Light Mode Icon Synchronization:** Night/Dark Mode now cleanly selects the White Icon (`.keyboardyWhiteIcon`), and Light Mode selects the Black Icon (`.keyboardyBlackIcon`), with zero border and transparent alpha masking.
- **Text Selection & Native Edit Shortcuts:** Added macOS main menu `Edit` submenu and local key event forwarding for `⌘A` (Select All), `⌘C` (Copy), `⌘V` (Paste), `⌘X` (Cut), and `⌘Z` (Undo) in the search field.
- **Stale Cached Results on New Search:** Bound the search field directly to view model actions, immediately clearing stale results and cancelling in-flight tasks whenever the query changes.

---

## [macos-v1.0.0] - 2026-11-03

### Added
- Initial native macOS Swift/SwiftUI menu bar & floating HUD implementation.
- Dual search engines: Headless Google Images WebView (`G`) and Instant Web (`⚡`).
- Global configurable hotkey (`⌥ ⇧ Space` default, with custom recorder).
- Zero-Typing Mode (Auto-reads highlighted text or active chat field via macOS Accessibility API).
- Search history tracking up to 25 recent searches.
- Usage quota & counter dashboard.
- Packaged release bundle with DMG and ZIP artifacts.

---

## [android-v1.0.0] - 2026-11-03

### Added
- Initial native Android Kotlin IME implementation (`Keyboardy`).
- Dual search engines (Headless Google WebView + Instant Web).
- Workflow 1: In-Place Zero-Typing Search & 1-step insertion.
- Workflow 2: Direct Search with Mini-QWERTY pad.
- Magic-byte image format detection and raw animated GIF byte preservation.
