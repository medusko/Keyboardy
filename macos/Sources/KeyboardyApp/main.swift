import AppKit
import Foundation
import KeyboardyCore

if CommandLine.arguments.contains("--verify") {
    let sampleHtml = """
    <a class="iusc" m="{&quot;murl&quot;:&quot;https://media.tenor.com/parrot.gif&quot;,&quot;turl&quot;:&quot;https://tse1.mm.bing.net/th?id=OIP.123&quot;,&quot;t&quot;:&quot;Party Parrot GIF&quot;}"></a>
    """
    let parsed = SearchParsers.parseBingAsyncImagesHtml(sampleHtml)
    precondition(parsed.count == 1 && parsed[0].isAnimatedGif, "Bing parser verification failed")

    let gifHeader = Data([0x47, 0x49, 0x46, 0x38, 0x39, 0x61, 0x01, 0x00])
    let (mime, ext) = SearchParsers.detectImageMimeTypeAndExtension(gifHeader)
    precondition(mime == "image/gif" && ext == "gif", "GIF magic byte verification failed")

    let sampleTenorHtml = """
    <img src="https://media.tenor.com/1RVeTBOtmi4AAAAM/lil-jon-yeah.gif" alt="Lil Jon Yeah GIF">
    """
    let tenorParsed = SearchParsers.parseTenorSearchHtml(sampleTenorHtml)
    precondition(
        tenorParsed.count == 1 &&
        tenorParsed[0].isAnimatedGif &&
        tenorParsed[0].thumbnailUrl == "https://media.tenor.com/1RVeTBOtmi4AAAAM/lil-jon-yeah.gif" &&
        tenorParsed[0].fullImageUrl == "https://media1.tenor.com/m/1RVeTBOtmi4AAAAC/lil-jon-yeah.gif",
        "Tenor GIF parser verification failed"
    )

    let appImg = StatusBarBadgeRenderer.makeStatusBarImage(style: .keyboardyAppIcon)
    let whiteImg = StatusBarBadgeRenderer.makeStatusBarImage(style: .keyboardyWhiteIcon)
    let blackImg = StatusBarBadgeRenderer.makeStatusBarImage(style: .keyboardyBlackIcon)
    precondition(appImg.size.width > 0 && whiteImg.size.width > 0 && blackImg.size.width > 0, "StatusBar badge render failed")

    precondition(SearchFilter.all.requiresAnimatedGif(for: "happy cat gif") == true, "GIF query detection failed")
    precondition(SearchFilter.gif.requiresAnimatedGif(for: "happy cat") == true, "GIF filter detection failed")
    precondition(SearchFilter.all.requiresAnimatedGif(for: "sunset wallpaper") == false, "Non-GIF query detection failed")

    // Security & Privacy parity verification (HTTPS-only SSRF + AXSecureTextField blocking)
    precondition(SearchParsers.isSafeHttpUrl("https://media.tenor.com/parrot.gif") == true, "Valid HTTPS URL rejected")
    precondition(SearchParsers.isSafeHttpUrl("http://example.com/cleartext.png") == false, "Cleartext HTTP must be rejected")
    precondition(SearchParsers.isSafeHttpUrl("https://0177.0.0.1/secret.png") == false, "Octal loopback must be rejected")
    precondition(SearchParsers.isSafeHttpUrl("https://2130706433/secret.png") == false, "Decimal loopback must be rejected")
    precondition(SearchParsers.isSafeHttpUrl("https://[::ffff:127.0.0.1]/secret.png") == false, "IPv4-mapped loopback must be rejected")
    precondition(SearchParsers.isSafeHttpUrl("https://100.64.0.1/cgnat.png") == false, "CGNAT address must be rejected")
    precondition(SearchParsers.isSafeHttpUrl("https://intranet/secret.png") == false, "Single-label LAN host must be rejected")
    precondition(ImageCommitService.isSensitiveAccessibilityField(role: "AXSecureTextField", subrole: nil) == true, "AXSecureTextField must be blocked")
    precondition(ImageCommitService.isSensitiveAccessibilityField(role: "AXTextField", subrole: nil, placeholder: "Enter password") == true, "Password placeholder must be blocked")
    precondition(ImageCommitService.isSensitiveAccessibilityField(role: "AXTextField", subrole: nil, placeholder: "Message #general") == false, "Normal chat field should be allowed")

    MainActor.assumeIsolated {
        let suite = UserDefaults(suiteName: "com.medusko.keyboardy.verify.\(UUID().uuidString)")!
        let testPrefs = KeyboardyPrefs(defaults: suite)
        testPrefs.applyThemeMode(.dark, syncIcon: true)
        precondition(testPrefs.isDarkMode == true && testPrefs.isOledMode == false && testPrefs.statusBarBadgeStyle == .keyboardyWhiteIcon, "Night mode must select White Icon")
        testPrefs.themeMode = .oled
        precondition(testPrefs.isDarkMode == true && testPrefs.isOledMode == true && testPrefs.statusBarBadgeStyle == .keyboardyWhiteIcon, "Dark OLED mode must enable isOledMode and White Icon")
        testPrefs.applyThemeMode(.light, syncIcon: true)
        precondition(testPrefs.isDarkMode == false && testPrefs.isOledMode == false && testPrefs.statusBarBadgeStyle == .keyboardyBlackIcon, "Light mode must select Black Icon")
        precondition(testPrefs.autoReadSelectedOrChatText == false, "Auto-read must default to false (opt-in privacy parity)")
        precondition(testPrefs.gridColumns == 3, "Default gridColumns must be 3")
        precondition(testPrefs.cycleGridColumns() == 4, "3x must cycle to 4x")
        precondition(testPrefs.cycleGridColumns() == 1, "4x must cycle to 1x")
        precondition(testPrefs.gridTileHeight(for: 1) > testPrefs.gridTileHeight(for: 4), "1x feed tile height must exceed 4x compact")
    }

    precondition(SearchFilter.transparent.displayName == "Transparent", "Transparent filter label parity failed")
    precondition(SearchFilter.transparent.buildEffectiveQuery("tomato png") == "tomato png transparent", "Token-deduped transparent query failed")
    let mixedGifHtml = """
    <a class="iusc" m="{&quot;murl&quot;:&quot;https://example.com/static.jpg&quot;,&quot;turl&quot;:&quot;https://tse1.mm.bing.net/th?id=OIP.1&quot;,&quot;t&quot;:&quot;Static&quot;}"></a>
    <a class="iusc" m="{&quot;murl&quot;:&quot;https://example.com/anim.gif&quot;,&quot;turl&quot;:&quot;https://tse2.mm.bing.net/th?id=OIP.2&quot;,&quot;t&quot;:&quot;Animated&quot;}"></a>
    """
    let gifOnly = SearchParsers.parseBingAsyncImagesHtml(mixedGifHtml, forceGifHint: true)
    precondition(gifOnly.count == 1 && gifOnly[0].fullImageUrl == "https://example.com/anim.gif", "GIF type prioritization parity failed")

    print("✅ Keyboardy macOS verification passed (parsers, magic bytes, GIF filter detection, and Night=White / Light=Black icons)!")
    exit(0)
}

MainActor.assumeIsolated {
    let app = NSApplication.shared
    let delegate = KeyboardyAppDelegate()
    app.delegate = delegate
    app.run()
}
