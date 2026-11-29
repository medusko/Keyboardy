import Darwin
import Foundation

public enum SearchParsers {

    private static let bingMAttrRegex: NSRegularExpression = {
        try! NSRegularExpression(pattern: #"m="(\{[^"]+\})""#, options: [])
    }()

    private static let googleScriptPairRegex: NSRegularExpression = {
        try! NSRegularExpression(
            pattern: #"\["(https://encrypted-tbn0\.gstatic\.com/images\?q=tbn:[^"]+)",\d+,\d+\]\s*,\s*\["(https?://[^"]+)",\d+,\d+\]"#,
            options: []
        )
    }()

    private static let googleThumbOnlyRegex: NSRegularExpression = {
        try! NSRegularExpression(
            pattern: #"https://encrypted-tbn0\.gstatic\.com/images\?q=tbn:[A-Za-z0-9_\-:]+"#,
            options: []
        )
    }()

    private static let tenorImgTagRegex: NSRegularExpression = {
        try! NSRegularExpression(
            pattern: #"<img[^>]+src="(https://media[0-9]*\.tenor\.com/[^"]+\.gif)"[^>]*alt="([^"]*)""#,
            options: [.caseInsensitive]
        )
    }()

    private static let tenorUrlIdRegex: NSRegularExpression = {
        try! NSRegularExpression(
            pattern: #"https://media[0-9]*\.tenor\.com/(?:m/)?([A-Za-z0-9_\-]{11})AAAA[A-Za-z]/([^\s"<>]+?\.gif)"#,
            options: []
        )
    }()

    /// Converts any Tenor GIF URL into its fast ~100KB animated preview URL (`AAAAM`) and full HD URL (`AAAAC`).
    public static func normalizeTenorGifUrls(_ url: String) -> (animatedThumb: String, fullGif: String)? {
        let ns = url as NSString
        let range = NSRange(location: 0, length: ns.length)
        guard let m = tenorUrlIdRegex.firstMatch(in: url, options: [], range: range),
              m.numberOfRanges >= 3 else {
            return nil
        }
        let tenorId = ns.substring(with: m.range(at: 1))
        let slug = ns.substring(with: m.range(at: 2))
        let thumb = "https://media.tenor.com/\(tenorId)AAAAM/\(slug)"
        let full = "https://media1.tenor.com/m/\(tenorId)AAAAC/\(slug)"
        return (thumb, full)
    }

    /// Parses Tenor search HTML (`https://tenor.com/search/<slug>-gifs`) into fast-loading animated GIF results.
    /// Every returned item has `thumbnailUrl` set to Tenor's ~100KB animated `AAAAM` GIF so it animates in ~60ms!
    public static func parseTenorSearchHtml(_ html: String) -> [ImageResult] {
        var results: [ImageResult] = []
        var seenTenorIds = Set<String>()
        let nsHtml = html as NSString
        let fullRange = NSRange(location: 0, length: nsHtml.length)

        // 1. First match <img> tags with alt text
        let imgMatches = tenorImgTagRegex.matches(in: html, options: [], range: fullRange)
        for match in imgMatches {
            guard match.numberOfRanges >= 3 else { continue }
            let rawUrl = nsHtml.substring(with: match.range(at: 1))
            if rawUrl.contains("/assets/") || rawUrl.contains("tenor-logo") { continue }
            let rawAlt = unescapeHtmlEntities(nsHtml.substring(with: match.range(at: 2)))
                .trimmingCharacters(in: .whitespacesAndNewlines)
            let title = rawAlt.isEmpty ? "Tenor GIF" : rawAlt

            if let pair = normalizeTenorGifUrls(rawUrl) {
                if seenTenorIds.insert(pair.animatedThumb).inserted {
                    results.append(
                        ImageResult(
                            id: "tenor_\(results.count)_\(pair.animatedThumb.hashValue)",
                            title: title,
                            thumbnailUrl: pair.animatedThumb,
                            fullImageUrl: pair.fullGif,
                            isAnimatedGif: true,
                            sourceLabel: "GIF"
                        )
                    )
                }
            } else if isSafeHttpUrl(rawUrl), seenTenorIds.insert(rawUrl).inserted {
                results.append(
                    ImageResult(
                        id: "tenor_\(results.count)_\(rawUrl.hashValue)",
                        title: title,
                        thumbnailUrl: rawUrl,
                        fullImageUrl: rawUrl,
                        isAnimatedGif: true,
                        sourceLabel: "GIF"
                    )
                )
            }
        }

        // 2. Also scan any remaining Tenor GIF URLs in script/preload blocks
        let urlMatches = tenorUrlIdRegex.matches(in: html, options: [], range: fullRange)
        for match in urlMatches {
            guard match.numberOfRanges >= 3 else { continue }
            let tenorId = nsHtml.substring(with: match.range(at: 1))
            let slug = nsHtml.substring(with: match.range(at: 2))
            let thumb = "https://media.tenor.com/\(tenorId)AAAAM/\(slug)"
            let full = "https://media1.tenor.com/m/\(tenorId)AAAAC/\(slug)"
            if seenTenorIds.insert(thumb).inserted {
                let readableSlug = slug
                    .replacingOccurrences(of: ".gif", with: "")
                    .replacingOccurrences(of: "-", with: " ")
                results.append(
                    ImageResult(
                        id: "tenor_\(results.count)_\(thumb.hashValue)",
                        title: readableSlug.isEmpty ? "Tenor GIF" : readableSlug,
                        thumbnailUrl: thumb,
                        fullImageUrl: full,
                        isAnimatedGif: true,
                        sourceLabel: "GIF"
                    )
                )
            }
        }

        return results
    }

    private static func extractUrlExtension(_ url: String) -> String {
        let clean = url.split(separator: "?", maxSplits: 1).first.map(String.init) ?? url
        let noHash = clean.split(separator: "#", maxSplits: 1).first.map(String.init) ?? clean
        let lastSegment = noHash.split(separator: "/").last.map(String.init) ?? noHash
        guard let dotIdx = lastSegment.lastIndex(of: ".") else { return "" }
        return String(lastSegment[lastSegment.index(after: dotIdx)...]).lowercased()
    }

    public static func filterAndPrioritizeByType(
        _ items: [ImageResult],
        forceGifHint: Bool = false,
        forceTransparentHint: Bool = false
    ) -> [ImageResult] {
        guard !items.isEmpty else { return [] }
        if forceTransparentHint {
            let opaqueExts: Set<String> = ["jpg", "jpeg", "jpe", "bmp"]
            let tagged = items.map { item in
                item.isTransparent ? item : ImageResult(
                    id: item.id,
                    title: item.title,
                    thumbnailUrl: item.thumbnailUrl,
                    fullImageUrl: item.fullImageUrl,
                    isAnimatedGif: item.isAnimatedGif,
                    sourceLabel: item.sourceLabel,
                    isTransparent: true
                )
            }
            let nonOpaque = tagged.filter { !opaqueExts.contains(extractUrlExtension($0.fullImageUrl)) }
            let candidates = nonOpaque.isEmpty ? tagged : nonOpaque
            return candidates.sorted { a, b in
                func rank(_ item: ImageResult) -> Int {
                    let ext = extractUrlExtension(item.fullImageUrl)
                    switch ext {
                    case "png": return 0
                    case "webp": return 1
                    case "gif": return 2
                    default: return opaqueExts.contains(ext) ? 4 : 3
                    }
                }
                return rank(a) < rank(b)
            }
        }

        if forceGifHint {
            let staticNonGifExts: Set<String> = ["jpg", "jpeg", "jpe", "png", "bmp", "ico"]
            let genuineGifs = items.filter { item in
                let ext = extractUrlExtension(item.fullImageUrl)
                let lower = item.fullImageUrl.lowercased()
                return ext == "gif" || lower.contains("tenor.com") || (!staticNonGifExts.contains(ext) && item.isAnimatedGif)
            }
            let candidates = genuineGifs.isEmpty ? items : genuineGifs
            return candidates.sorted { a, b in
                func rank(_ item: ImageResult) -> Int {
                    let ext = extractUrlExtension(item.fullImageUrl)
                    let lower = item.fullImageUrl.lowercased()
                    if lower.contains("tenor.com") { return 0 }
                    if ext == "gif" || lower.contains(".gif") { return 1 }
                    if !staticNonGifExts.contains(ext) { return 2 }
                    return 3
                }
                return rank(a) < rank(b)
            }
        }
        return items
    }

    /// Parses the HTML fragment returned by https://www.bing.com/images/async?q=...
    /// Each image card embeds a JSON object inside m="{...}" with:
    ///  - murl: Direct full-resolution image or animated GIF URL
    ///  - turl: Fast thumbnail URL
    ///  - t: Title description
    public static func parseBingAsyncImagesHtml(_ html: String, forceGifHint: Bool = false, forceTransparentHint: Bool = false) -> [ImageResult] {
        var results: [ImageResult] = []
        var seenUrls = Set<String>()
        let nsHtml = html as NSString
        let matches = bingMAttrRegex.matches(in: html, options: [], range: NSRange(location: 0, length: nsHtml.length))

        for match in matches {
            guard match.numberOfRanges >= 2 else { continue }
            let escapedJson = nsHtml.substring(with: match.range(at: 1))
            let unescaped = unescapeHtmlEntities(escapedJson)
            guard let data = unescaped.data(using: .utf8),
                  let obj = try? JSONSerialization.jsonObject(with: data) as? [String: Any] else {
                continue
            }

            let fullUrl = (obj["murl"] as? String ?? "").trimmingCharacters(in: .whitespacesAndNewlines)
            let thumbUrl = (obj["turl"] as? String ?? "").trimmingCharacters(in: .whitespacesAndNewlines)
            let rawTitle = (obj["t"] as? String ?? "Image").trimmingCharacters(in: .whitespacesAndNewlines)
            let title = rawTitle.isEmpty ? "Image" : rawTitle

            if isSafeHttpUrl(fullUrl), seenUrls.insert(fullUrl).inserted {
                let lowerFull = fullUrl.lowercased()
                let isKnownStaticExt = lowerFull.hasSuffix(".jpg") ||
                    lowerFull.hasSuffix(".jpeg") ||
                    lowerFull.hasSuffix(".png") ||
                    lowerFull.contains(".jpg?") ||
                    lowerFull.contains(".jpeg?") ||
                    lowerFull.contains(".png?")

                let isGif = !isKnownStaticExt && (
                    lowerFull.contains(".gif") ||
                    (forceGifHint && !lowerFull.contains("pexels.com"))
                )

                // If this Bing result is a Tenor GIF, use Tenor's fast ~100KB animated AAAAM thumbnail so it animates immediately!
                let effectiveThumb: String
                if let tenorPair = normalizeTenorGifUrls(fullUrl) {
                    effectiveThumb = tenorPair.animatedThumb
                } else {
                    effectiveThumb = (!thumbUrl.isEmpty && isSafeHttpUrl(thumbUrl)) ? thumbUrl : fullUrl
                }

                results.append(
                    ImageResult(
                        id: "inst_\(results.count)_\(fullUrl.hashValue)",
                        title: title,
                        thumbnailUrl: effectiveThumb,
                        fullImageUrl: fullUrl,
                        isAnimatedGif: isGif,
                        sourceLabel: "⚡",
                        isTransparent: forceTransparentHint
                    )
                )
            }
        }
        return filterAndPrioritizeByType(results, forceGifHint: forceGifHint, forceTransparentHint: forceTransparentHint)
    }

    /// Parses JSON array returned by HeadlessGoogleWebViewSearcher.evaluateJavaScript().
    /// Expected format: [{"thumb":"https://...","full":"https://...","title":"...","isGif":true}, ...]
    public static func parseGoogleWebViewJson(_ rawEvaluateJsResult: String, forceGifHint: Bool = false, forceTransparentHint: Bool = false) -> [ImageResult] {
        var results: [ImageResult] = []
        var seen = Set<String>()
        let trimmed = rawEvaluateJsResult.trimmingCharacters(in: .whitespacesAndNewlines)
        if trimmed.isEmpty || trimmed == "null" { return [] }

        let jsonArrayStr: String
        if trimmed.hasPrefix("\"") && trimmed.hasSuffix("\"") {
            let wrapper = "{\"v\":\(trimmed)}"
            if let data = wrapper.data(using: .utf8),
               let obj = try? JSONSerialization.jsonObject(with: data) as? [String: Any],
               let inner = obj["v"] as? String {
                jsonArrayStr = inner
            } else {
                jsonArrayStr = trimmed
            }
        } else {
            jsonArrayStr = trimmed
        }

        guard let arrData = jsonArrayStr.data(using: .utf8),
              let arr = try? JSONSerialization.jsonObject(with: arrData) as? [[String: Any]] else {
            return []
        }

        for (i, item) in arr.enumerated() {
            let fullUrl = (item["full"] as? String ?? "").trimmingCharacters(in: .whitespacesAndNewlines)
            let thumbUrl = (item["thumb"] as? String ?? "").trimmingCharacters(in: .whitespacesAndNewlines)
            let rawTitle = (item["title"] as? String ?? "Google Image").trimmingCharacters(in: .whitespacesAndNewlines)
            let title = rawTitle.isEmpty ? "Google Image" : rawTitle
            let primaryUrl = fullUrl.isEmpty ? thumbUrl : fullUrl

            guard isSafeHttpUrl(primaryUrl), seen.insert(primaryUrl).inserted else { continue }

            let itemIsGif = (item["isGif"] as? Bool) ?? false
            let lowerPrimary = primaryUrl.lowercased()
            let isKnownStaticExt = lowerPrimary.hasSuffix(".jpg") ||
                lowerPrimary.hasSuffix(".jpeg") ||
                lowerPrimary.hasSuffix(".png") ||
                lowerPrimary.contains(".jpg?") ||
                lowerPrimary.contains(".jpeg?") ||
                lowerPrimary.contains(".png?")
            let isGif = !isKnownStaticExt && (
                itemIsGif ||
                lowerPrimary.contains(".gif") ||
                forceGifHint
            )

            let effectiveThumb: String
            if let tenorPair = normalizeTenorGifUrls(primaryUrl) {
                effectiveThumb = tenorPair.animatedThumb
            } else {
                effectiveThumb = (!thumbUrl.isEmpty && isSafeHttpUrl(thumbUrl)) ? thumbUrl : primaryUrl
            }
            let srcLabel = (item["source"] as? String) ?? "G"

            results.append(
                ImageResult(
                    id: "gweb_\(i)_\(primaryUrl.hashValue)",
                    title: title,
                    thumbnailUrl: effectiveThumb,
                    fullImageUrl: primaryUrl,
                    isAnimatedGif: isGif,
                    sourceLabel: srcLabel,
                    isTransparent: forceTransparentHint
                )
            )
        }
        return filterAndPrioritizeByType(results, forceGifHint: forceGifHint, forceTransparentHint: forceTransparentHint)
    }

    /// Parses raw Google Images HTML/script blocks if fetched directly.
    public static func parseGoogleImagesHtml(_ html: String, forceGifHint: Bool = false) -> [ImageResult] {
        var results: [ImageResult] = []
        var seen = Set<String>()
        let nsHtml = html as NSString
        let fullRange = NSRange(location: 0, length: nsHtml.length)

        let pairMatches = googleScriptPairRegex.matches(in: html, options: [], range: fullRange)
        for match in pairMatches {
            guard match.numberOfRanges >= 3 else { continue }
            let thumb = decodeUnicodeEscapes(nsHtml.substring(with: match.range(at: 1)))
            let full = decodeUnicodeEscapes(nsHtml.substring(with: match.range(at: 2)))
            if isSafeHttpUrl(full), !full.contains("gstatic.com"), seen.insert(full).inserted {
                let isGif = forceGifHint || full.lowercased().contains(".gif")
                results.append(
                    ImageResult(
                        id: "ghtml_\(results.count)_\(full.hashValue)",
                        title: "Google Image",
                        thumbnailUrl: isSafeHttpUrl(thumb) ? thumb : full,
                        fullImageUrl: full,
                        isAnimatedGif: isGif,
                        sourceLabel: "G"
                    )
                )
            }
        }

        if results.isEmpty {
            let thumbMatches = googleThumbOnlyRegex.matches(in: html, options: [], range: fullRange)
            for match in thumbMatches {
                let thumb = decodeUnicodeEscapes(nsHtml.substring(with: match.range))
                if isSafeHttpUrl(thumb), seen.insert(thumb).inserted {
                    results.append(
                        ImageResult(
                            id: "gthumb_\(results.count)_\(thumb.hashValue)",
                            title: "Google Image",
                            thumbnailUrl: thumb,
                            fullImageUrl: thumb,
                            isAnimatedGif: false,
                            sourceLabel: "G"
                        )
                    )
                }
            }
        }
        return results
    }

    /// Parses optional SerpApi (engine=google_images) JSON response.
    public static func parseSerpApiImagesJson(
        _ jsonStr: String,
        forceGifHint: Bool = false,
        forceTransparentHint: Bool = false
    ) -> [ImageResult] {
        guard let data = jsonStr.data(using: .utf8),
              let root = try? JSONSerialization.jsonObject(with: data) as? [String: Any],
              let arr = root["images_results"] as? [[String: Any]] else {
            return []
        }

        let staticNonGifExts: Set<String> = ["jpg", "jpeg", "jpe", "png", "bmp", "ico"]
        var results: [ImageResult] = []
        for (i, obj) in arr.enumerated() {
            let full = (obj["original"] as? String ?? "").trimmingCharacters(in: .whitespacesAndNewlines)
            let thumb = (obj["thumbnail"] as? String ?? "").trimmingCharacters(in: .whitespacesAndNewlines)
            let rawTitle = (obj["title"] as? String ?? "Google Image").trimmingCharacters(in: .whitespacesAndNewlines)
            let title = rawTitle.isEmpty ? "Google Image" : rawTitle
            let primary = full.isEmpty ? thumb : full
            guard isSafeHttpUrl(primary) else { continue }
            let ext = extractUrlExtension(primary)
            let isGif = !staticNonGifExts.contains(ext) && (forceGifHint || primary.lowercased().contains(".gif"))
            results.append(
                ImageResult(
                    id: "serp_\(i)_\(primary.hashValue)",
                    title: title,
                    thumbnailUrl: (!thumb.isEmpty && isSafeHttpUrl(thumb)) ? thumb : primary,
                    fullImageUrl: primary,
                    isAnimatedGif: isGif,
                    sourceLabel: "G",
                    isTransparent: forceTransparentHint
                )
            )
        }
        return filterAndPrioritizeByType(results, forceGifHint: forceGifHint, forceTransparentHint: forceTransparentHint)
    }

    /// Parses optional Brave Search Images API JSON response.
    public static func parseBraveImagesJson(
        _ jsonStr: String,
        forceGifHint: Bool = false,
        forceTransparentHint: Bool = false
    ) -> [ImageResult] {
        guard let data = jsonStr.data(using: .utf8),
              let root = try? JSONSerialization.jsonObject(with: data) as? [String: Any],
              let arr = root["results"] as? [[String: Any]] else {
            return []
        }

        let staticNonGifExts: Set<String> = ["jpg", "jpeg", "jpe", "png", "bmp", "ico"]
        var results: [ImageResult] = []
        for (i, obj) in arr.enumerated() {
            let props = obj["properties"] as? [String: Any]
            let thumbObj = obj["thumbnail"] as? [String: Any]
            let full = (props?["url"] as? String ?? "").trimmingCharacters(in: .whitespacesAndNewlines)
            let thumb = (thumbObj?["src"] as? String ?? "").trimmingCharacters(in: .whitespacesAndNewlines)
            let rawTitle = (obj["title"] as? String ?? "Brave Image").trimmingCharacters(in: .whitespacesAndNewlines)
            let title = rawTitle.isEmpty ? "Brave Image" : rawTitle
            let primary = full.isEmpty ? thumb : full
            guard isSafeHttpUrl(primary) else { continue }
            let ext = extractUrlExtension(primary)
            let isGif = !staticNonGifExts.contains(ext) && (forceGifHint || primary.lowercased().contains(".gif"))
            results.append(
                ImageResult(
                    id: "brave_\(i)_\(primary.hashValue)",
                    title: title,
                    thumbnailUrl: (!thumb.isEmpty && isSafeHttpUrl(thumb)) ? thumb : primary,
                    fullImageUrl: primary,
                    isAnimatedGif: isGif,
                    sourceLabel: "B",
                    isTransparent: forceTransparentHint
                )
            )
        }
        return filterAndPrioritizeByType(results, forceGifHint: forceGifHint, forceTransparentHint: forceTransparentHint)
    }

    /// Validates that a URL uses HTTPS, carries no embedded credentials, and does not target
    /// loopback, link-local, CGNAT, multicast, or private/internal network addresses.
    public static func isSafeHttpUrl(_ urlStr: String) -> Bool {
        let trimmed = urlStr.trimmingCharacters(in: .whitespacesAndNewlines)
        guard !trimmed.isEmpty,
              let components = URLComponents(string: trimmed),
              let scheme = components.scheme?.lowercased(),
              scheme == "https",
              components.user == nil,
              components.password == nil,
              let rawHost = components.host,
              !rawHost.isEmpty else {
            return false
        }
        return !isBlockedHostname(rawHost)
    }

    /// Returns true if `rawHost` is localhost, an internal/reserved hostname, a single-label
    /// hostname, or any literal IPv4/IPv6 address (including decimal/octal/hex/shorthand/mapped forms)
    /// that is not a publicly routable address. Performs zero DNS network calls.
    public static func isBlockedHostname(_ rawHost: String) -> Bool {
        var host = rawHost.trimmingCharacters(in: .whitespacesAndNewlines).lowercased()
        if host.hasPrefix("[") { host.removeFirst() }
        if host.hasSuffix("]") { host.removeLast() }
        while host.hasSuffix(".") { host.removeLast() }

        if host.isEmpty || host.contains("%") {
            return true
        }

        if host == "localhost" ||
            host.hasSuffix(".localhost") ||
            host == "localhost.localdomain" ||
            host == "ip6-localhost" ||
            host == "ip6-loopback" ||
            host == "local" ||
            host.hasSuffix(".local") ||
            host.hasSuffix(".internal") ||
            host.hasSuffix(".arpa") {
            return true
        }

        if let ipv4Bytes = parseIpv4Literal(host) {
            return !isPublicIpv4Bytes(ipv4Bytes[0], ipv4Bytes[1], ipv4Bytes[2], ipv4Bytes[3])
        }

        if let ipv6Bytes = parseIpv6Literal(host) {
            return !isPublicIpv6Bytes(ipv6Bytes)
        }

        // Single-label hostnames without dots (e.g. https://router/ or https://nas/) are LAN-only.
        if !host.contains(".") {
            return true
        }

        return false
    }

    private static func isPublicIpv4Bytes(_ b0: UInt8, _ b1: UInt8, _ b2: UInt8, _ b3: UInt8) -> Bool {
        _ = b3
        if b0 == 0 { return false } // 0.0.0.0/8 ("this" network)
        if b0 == 10 { return false } // 10.0.0.0/8 (RFC 1918)
        if b0 == 100 && (64...127).contains(b1) { return false } // 100.64.0.0/10 (RFC 6598 CGNAT)
        if b0 == 127 { return false } // 127.0.0.0/8 (loopback)
        if b0 == 169 && b1 == 254 { return false } // 169.254.0.0/16 (link-local / metadata)
        if b0 == 172 && (16...31).contains(b1) { return false } // 172.16.0.0/12 (RFC 1918)
        if b0 == 192 && b1 == 0 && b2 == 0 { return false } // 192.0.0.0/24 (IETF protocol)
        if b0 == 192 && b1 == 168 { return false } // 192.168.0.0/16 (RFC 1918)
        if b0 == 198 && (18...19).contains(b1) { return false } // 198.18.0.0/15 (benchmarking)
        if b0 >= 224 { return false } // 224.0.0.0/4 multicast + 240.0.0.0/4 reserved/broadcast
        return true
    }

    private static func isPublicIpv6Bytes(_ bytes: [UInt8]) -> Bool {
        guard bytes.count == 16 else { return false }
        let b0 = bytes[0]
        let b1 = bytes[1]

        // ::/128 (unspecified) or ::1/128 (loopback)
        if bytes[0..<15].allSatisfy({ $0 == 0 }) && (bytes[15] == 0 || bytes[15] == 1) {
            return false
        }

        // fc00::/7 (Unique Local Addresses: fc00:: through fdff::)
        if (b0 & 0xFE) == 0xFC { return false }

        // fe80::/10 (link-local) and fec0::/10 (deprecated site-local)
        if b0 == 0xFE && ((b1 & 0xC0) == 0x80 || (b1 & 0xC0) == 0xC0) { return false }

        // ff00::/8 (multicast)
        if b0 == 0xFF { return false }

        // IPv4-mapped (::ffff:0:0/96) and IPv4-compatible (::/96)
        if bytes[0..<10].allSatisfy({ $0 == 0 }) {
            if (bytes[10] == 0xFF && bytes[11] == 0xFF) || (bytes[10] == 0 && bytes[11] == 0) {
                return isPublicIpv4Bytes(bytes[12], bytes[13], bytes[14], bytes[15])
            }
        }

        // IPv4-translated (::ffff:0:0:0/96)
        if bytes[0..<8].allSatisfy({ $0 == 0 }) &&
            bytes[8] == 0xFF && bytes[9] == 0xFF &&
            bytes[10] == 0 && bytes[11] == 0 {
            return isPublicIpv4Bytes(bytes[12], bytes[13], bytes[14], bytes[15])
        }

        // NAT64 (64:ff9b::/96 and local-use 64:ff9b:1::/48)
        if b0 == 0x00 && b1 == 0x64 && bytes[2] == 0xFF && bytes[3] == 0x9B {
            if bytes[4..<12].allSatisfy({ $0 == 0 }) {
                return isPublicIpv4Bytes(bytes[12], bytes[13], bytes[14], bytes[15])
            }
            if bytes[4] == 0 && bytes[5] == 1 {
                return false
            }
        }

        // 6to4 (2002::/16) embeds IPv4 in bytes 2..5
        if b0 == 0x20 && b1 == 0x02 {
            return isPublicIpv4Bytes(bytes[2], bytes[3], bytes[4], bytes[5])
        }

        return true
    }

    private static func parseIpv4Literal(_ host: String) -> [UInt8]? {
        guard !host.isEmpty else { return nil }
        let parts = host.split(separator: ".", omittingEmptySubsequences: false)
        guard !parts.isEmpty, parts.count <= 4, parts.allSatisfy({ !$0.isEmpty }) else {
            return nil
        }

        var nums: [UInt64] = []
        nums.reserveCapacity(parts.count)
        for part in parts {
            guard let parsed = parseIpv4Part(String(part)) else { return nil }
            nums.append(parsed)
        }

        let value: UInt64
        switch parts.count {
        case 1:
            guard nums[0] <= 0xFFFF_FFFF else { return nil }
            value = nums[0]
        case 2:
            guard nums[0] <= 0xFF, nums[1] <= 0xFF_FFFF else { return nil }
            value = (nums[0] << 24) | nums[1]
        case 3:
            guard nums[0] <= 0xFF, nums[1] <= 0xFF, nums[2] <= 0xFFFF else { return nil }
            value = (nums[0] << 24) | (nums[1] << 16) | nums[2]
        case 4:
            guard nums.allSatisfy({ $0 <= 0xFF }) else { return nil }
            value = (nums[0] << 24) | (nums[1] << 16) | (nums[2] << 8) | nums[3]
        default:
            return nil
        }

        return [
            UInt8((value >> 24) & 0xFF),
            UInt8((value >> 16) & 0xFF),
            UInt8((value >> 8) & 0xFF),
            UInt8(value & 0xFF)
        ]
    }

    private static func parseIpv4Part(_ part: String) -> UInt64? {
        guard !part.isEmpty else { return nil }
        if part.hasPrefix("0x") || part.hasPrefix("0X") {
            let hex = String(part.dropFirst(2))
            guard !hex.isEmpty, hex.allSatisfy({ ("0"..."9").contains($0) || ("a"..."f").contains($0) || ("A"..."F").contains($0) }) else {
                return nil
            }
            return UInt64(hex, radix: 16)
        }
        if part.count > 1 && part.hasPrefix("0") {
            guard part.allSatisfy({ ("0"..."7").contains($0) }) else { return nil }
            return UInt64(part, radix: 8)
        }
        guard part.allSatisfy({ ("0"..."9").contains($0) }) else { return nil }
        return UInt64(part, radix: 10)
    }

    private static func parseIpv6Literal(_ host: String) -> [UInt8]? {
        guard host.contains(":"),
              host.allSatisfy({ ("0"..."9").contains($0) || ("a"..."f").contains($0) || $0 == ":" || $0 == "." }) else {
            return nil
        }
        var addr = in6_addr()
        let result = host.withCString { cStr in
            inet_pton(AF_INET6, cStr, &addr)
        }
        guard result == 1 else { return nil }
        return withUnsafeBytes(of: &addr) { Array($0) }
    }

    /// Performs an HTTP(S) request after validating URL safety (including across redirects),
    /// enforcing `Content-Length <= maxBytes`, and bounding streamed response bytes to `maxBytes`.
    public static func fetchBoundedData(for req: URLRequest, maxBytes: Int) async -> Data? {
        guard maxBytes > 0,
              let initialUrl = req.url?.absoluteString,
              isSafeHttpUrl(initialUrl) else {
            return nil
        }

        let taskBox = LockedTaskBox()
        return await withTaskCancellationHandler {
            await withCheckedContinuation { continuation in
                let delegate = BoundedDataDelegate(maxBytes: maxBytes, continuation: continuation)
                let task = URLSession.shared.dataTask(with: req)
                task.delegate = delegate
                taskBox.setAndStart(task)
            }
        } onCancel: {
            taskBox.cancel()
        }
    }

    /// Inspects magic bytes of downloaded image data to return the accurate (mimeType, fileExtension).
    public static func detectImageMimeTypeAndExtension(_ data: Data) -> (mimeType: String, ext: String) {
        let bytes = [UInt8](data.prefix(16))
        if bytes.count >= 6 {
            // GIF87a or GIF89a
            if bytes[0] == UInt8(ascii: "G") &&
               bytes[1] == UInt8(ascii: "I") &&
               bytes[2] == UInt8(ascii: "F") &&
               bytes[3] == UInt8(ascii: "8") {
                return ("image/gif", "gif")
            }
        }
        if bytes.count >= 8 {
            // PNG: 89 50 4E 47 0D 0A 1A 0A
            if bytes[0] == 0x89 &&
               bytes[1] == 0x50 &&
               bytes[2] == 0x4E &&
               bytes[3] == 0x47 {
                return ("image/png", "png")
            }
        }
        if bytes.count >= 12 {
            // RIFF....WEBP
            if bytes[0] == UInt8(ascii: "R") &&
               bytes[1] == UInt8(ascii: "I") &&
               bytes[2] == UInt8(ascii: "F") &&
               bytes[3] == UInt8(ascii: "F") &&
               bytes[8] == UInt8(ascii: "W") &&
               bytes[9] == UInt8(ascii: "E") &&
               bytes[10] == UInt8(ascii: "B") &&
               bytes[11] == UInt8(ascii: "P") {
                return ("image/webp", "webp")
            }
        }
        return ("image/jpeg", "jpg")
    }

    public static func unescapeHtmlEntities(_ input: String) -> String {
        return input
            .replacingOccurrences(of: "&quot;", with: "\"")
            .replacingOccurrences(of: "&amp;", with: "&")
            .replacingOccurrences(of: "&#39;", with: "'")
            .replacingOccurrences(of: "&lt;", with: "<")
            .replacingOccurrences(of: "&gt;", with: ">")
    }

    public static func decodeUnicodeEscapes(_ input: String) -> String {
        return input
            .replacingOccurrences(of: "\\u003d", with: "=")
            .replacingOccurrences(of: "\\u0026", with: "&")
            .replacingOccurrences(of: "\\/", with: "/")
    }
}

private final class LockedTaskBox: @unchecked Sendable {
    private let lock = NSLock()
    private var task: URLSessionDataTask?
    private var isCancelled = false

    func setAndStart(_ newTask: URLSessionDataTask) {
        let shouldCancel = lock.withLock { () -> Bool in
            self.task = newTask
            return isCancelled
        }
        if shouldCancel {
            newTask.cancel()
        } else {
            newTask.resume()
        }
    }

    func cancel() {
        let existing = lock.withLock { () -> URLSessionDataTask? in
            isCancelled = true
            return task
        }
        existing?.cancel()
    }
}

private final class BoundedDataDelegate: NSObject, URLSessionDataDelegate, @unchecked Sendable {
    private let maxBytes: Int
    private let lock = NSLock()
    private var buffer = Data()
    private var exceededOrInvalid = false
    private var continuation: CheckedContinuation<Data?, Never>?

    init(maxBytes: Int, continuation: CheckedContinuation<Data?, Never>) {
        self.maxBytes = maxBytes
        self.continuation = continuation
    }

    func urlSession(
        _ session: URLSession,
        task: URLSessionTask,
        willPerformHTTPRedirection response: HTTPURLResponse,
        newRequest request: URLRequest,
        completionHandler: @escaping (URLRequest?) -> Void
    ) {
        guard let nextUrl = request.url?.absoluteString,
              SearchParsers.isSafeHttpUrl(nextUrl) else {
            lock.withLock { exceededOrInvalid = true }
            task.cancel()
            completionHandler(nil)
            return
        }
        completionHandler(request)
    }

    func urlSession(
        _ session: URLSession,
        dataTask: URLSessionDataTask,
        didReceive response: URLResponse,
        completionHandler: @escaping (URLSession.ResponseDisposition) -> Void
    ) {
        guard let http = response as? HTTPURLResponse,
              (200...299).contains(http.statusCode),
              let finalUrl = http.url?.absoluteString,
              SearchParsers.isSafeHttpUrl(finalUrl) else {
            lock.withLock { exceededOrInvalid = true }
            completionHandler(.cancel)
            return
        }
        if http.expectedContentLength > Int64(maxBytes) {
            lock.withLock { exceededOrInvalid = true }
            completionHandler(.cancel)
            return
        }
        if http.expectedContentLength > 0 {
            lock.withLock {
                buffer.reserveCapacity(min(Int(http.expectedContentLength), maxBytes))
            }
        }
        completionHandler(.allow)
    }

    func urlSession(_ session: URLSession, dataTask: URLSessionDataTask, didReceive data: Data) {
        let shouldCancel = lock.withLock { () -> Bool in
            if exceededOrInvalid || buffer.count + data.count > maxBytes {
                exceededOrInvalid = true
                buffer.removeAll(keepingCapacity: false)
                return true
            }
            buffer.append(data)
            return false
        }
        if shouldCancel {
            dataTask.cancel()
        }
    }

    func urlSession(_ session: URLSession, task: URLSessionTask, didCompleteWithError error: Error?) {
        let (cont, result) = lock.withLock { () -> (CheckedContinuation<Data?, Never>?, Data?) in
            let c = continuation
            continuation = nil
            if error != nil || exceededOrInvalid {
                return (c, nil)
            }
            return (c, buffer)
        }
        cont?.resume(returning: result)
    }
}
