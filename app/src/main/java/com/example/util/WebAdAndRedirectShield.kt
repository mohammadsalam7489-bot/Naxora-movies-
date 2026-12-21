package com.example.util

import java.net.URI

data class ExtractedPageLink(
    val label: String,
    val url: String,
    val isDirectStream: Boolean = false
)

/**
 * Blocks popup ads, clickjacking ad networks, APK/betting redirects, and extracts clean
 * Movie / Series Episode & Part links from redirect/hosting pages.
 */
object WebAdAndRedirectShield {

    private val BLOCKED_AD_DOMAINS = setOf(
        "doubleclick.net",
        "googlesyndication.com",
        "googleadservices.com",
        "adservice.google.com",
        "popads.net",
        "popcash.net",
        "propellerads.com",
        "propellerclick.com",
        "adsterra.com",
        "effectivegatecpm.com",
        "highperformanceformat.com",
        "hilltopads.net",
        "exoclick.com",
        "juicyads.com",
        "trafficjunky.com",
        "onclickads.net",
        "onclickalgo.com",
        "monetag.com",
        "acscdn.com",
        "betteradsystem.com",
        "pushwhy.com",
        "realsrv.com",
        "tsyndicate.com",
        "1xbet",
        "melbet",
        "parimatch",
        "mostbet",
        "stake.com",
        "bet365",
        "shorte.st",
        "shrinkme.io",
        "clicksfly.com",
        "earn4link"
    )

    private val TRUSTED_MEDIA_HOST_KEYWORDS = listOf(
        "r2.dev",
        "googleusercontent.com",
        "googlevideo.com",
        "archive.org",
        "transfer.it",
        "filesdl",
        "filmyzilla",
        "linkmake",
        "bollydrive",
        "workers.dev",
        "pixeldrain",
        "hubcloud",
        "gdflix",
        "vcloud",
        "fastdl",
        "dropgalaxy",
        "uploadhub",
        "mediafire",
        "mega.nz",
        "gofile.io",
        "streamtape",
        "dood",
        "dailymotion",
        "dmcdn.net",
        "mxplayer.in",
        "vimeo.com",
        "plex.tv",
        "justwatch.com"
    )

    fun isAdOrMaliciousUrl(url: String): Boolean {
        val clean = url.trim().lowercase()
        if (clean.isBlank()) return false
        if (clean.startsWith("intent://") ||
            clean.startsWith("market://") ||
            clean.startsWith("tg://") ||
            clean.startsWith("whatsapp://")
        ) {
            return true
        }
        val host = extractHost(clean) ?: return false
        if (BLOCKED_AD_DOMAINS.any { blocked -> host == blocked || host.endsWith(".$blocked") || blocked in host }) {
            return true
        }
        // Suspicious ad-tracker query signatures or forced APK push
        if (clean.endsWith(".apk") || ".apk?" in clean) return true
        return false
    }

    /**
     * Checks whether a WebView navigation redirect from `currentPageUrl` to `targetUrl`
     * should be allowed or blocked as an off-site ad hijack.
     */
    fun shouldAllowNavigation(currentPageUrl: String, targetUrl: String, isDirectVideo: Boolean): Boolean {
        val lower = targetUrl.trim().lowercase()
        if (!lower.startsWith("http://") && !lower.startsWith("https://")) return false
        if (isAdOrMaliciousUrl(lower)) return false
        if (isDirectVideo) return true

        val targetHost = extractHost(lower) ?: return false
        val currentHost = extractHost(currentPageUrl.lowercase()) ?: ""

        // Same domain or subdomain is fine (pagination, server hop, countdown redirect)
        if (currentHost.isNotBlank() && (targetHost == currentHost ||
                targetHost.endsWith(".$currentHost") ||
                currentHost.endsWith(".$targetHost") ||
                rootDomain(targetHost) == rootDomain(currentHost))
        ) {
            return true
        }

        // Known cloud / movie mirror hosts are fine
        if (TRUSTED_MEDIA_HOST_KEYWORDS.any { kw -> kw in targetHost }) {
            return true
        }

        // Allow direct cloud/download paths even on rotating CDN subdomains
        if ("/download" in lower || "/cloud/" in lower || "/file/" in lower ||
            "/video" in lower || "episode" in lower || "part" in lower || "server" in lower
        ) {
            return true
        }

        // Otherwise block sudden off-site ad redirect
        return false
    }

    /**
     * Parses HTML anchors (`<a href="...">Label</a>`) to find Episode/Part/Download/Server redirect links
     * while ignoring navigation menus, ads, and social links.
     */
    fun extractCandidateLinksFromHtml(
        html: String,
        baseUrl: String,
        isDirectVideoPredicate: (String) -> Boolean
    ): List<ExtractedPageLink> {
        if (html.isBlank()) return emptyList()
        val found = linkedMapOf<String, ExtractedPageLink>()
        val anchorRegex = Regex(
            """<a\b[^>]*\bhref\s*=\s*["']([^"'#]+)["'][^>]*>(.*?)</a>""",
            setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)
        )

        anchorRegex.findAll(html).forEach { match ->
            val rawHref = match.groupValues[1].trim().replace("&amp;", "&")
            if (rawHref.isBlank() ||
                rawHref.startsWith("javascript:", ignoreCase = true) ||
                rawHref.startsWith("mailto:", ignoreCase = true)
            ) {
                return@forEach
            }
            val resolved = runCatching { URI(baseUrl).resolve(rawHref).toString() }.getOrNull() ?: return@forEach
            if (!resolved.startsWith("http", ignoreCase = true)) return@forEach
            if (isAdOrMaliciousUrl(resolved)) return@forEach

            val rawLabel = match.groupValues[2]
                .replace(Regex("<[^>]+>"), " ")
                .replace(Regex("\\s+"), " ")
                .trim()
            val lowerUrl = resolved.lowercase()
            val lowerLbl = rawLabel.lowercase()

            // Skip generic site chrome links
            if (lowerLbl in setOf("home", "login", "register", "dmca", "privacy", "contact", "terms", "disclaimer", "telegram", "join")) {
                return@forEach
            }

            val isDirect = isDirectVideoPredicate(resolved)
            val isEpisodeOrPart = Regex("""\b(ep(?:isode)?\s*\d+|part\s*\d+|s\d+e\d+|e\d+)\b""", RegexOption.IGNORE_CASE)
                .containsMatchIn("$rawLabel $lowerUrl")
            val isServerOrDownload = isDirect ||
                "download" in lowerLbl || "server" in lowerLbl || "watch" in lowerLbl ||
                "stream" in lowerLbl || "play" in lowerLbl || "fast" in lowerLbl ||
                "1080p" in lowerLbl || "720p" in lowerLbl || "480p" in lowerLbl || "4k" in lowerLbl ||
                "/server/" in lowerUrl || "/cloud/" in lowerUrl || "/t/" in lowerUrl ||
                TRUSTED_MEDIA_HOST_KEYWORDS.any { it in (extractHost(lowerUrl).orEmpty()) }

            if (isEpisodeOrPart || isServerOrDownload) {
                val cleanLabel = rawLabel.ifBlank {
                    resolved.substringAfterLast('/').substringBefore('?').take(28)
                }.take(38)
                val existing = found[resolved]
                if (existing == null || (!existing.isDirectStream && isDirect)) {
                    found[resolved] = ExtractedPageLink(
                        label = cleanLabel,
                        url = resolved,
                        isDirectStream = isDirect
                    )
                }
            }
        }

        return found.values
            .sortedWith(
                compareByDescending<ExtractedPageLink> { it.isDirectStream }
                    .thenByDescending {
                        Regex("""\b(ep|episode|part|s\d+e\d+)\b""", RegexOption.IGNORE_CASE).containsMatchIn(it.label)
                    }
            )
            .take(18)
    }

    /**
     * JavaScript injected in WebView after page load to strip invisible clickjack overlays,
     * disable popup `window.open` ad hijacks, and surface Episode/Download links safely.
     */
    const val ANTI_AD_AND_DOM_CLEANUP_JS: String = """
        (function() {
          try {
            window.open = function() { return null; };
            var selectors = [
              'ins.adsbygoogle', '[id*="ad-"]', '[class*="popup"]', '[class*="overlay-ad"]',
              'iframe[src*="ad"]', 'iframe[src*="pop"]', 'a[href*="doubleclick"]',
              'a[href*="popads"]', 'a[href*="adsterra"]', 'a[href*="1xbet"]'
            ];
            selectors.forEach(function(sel) {
              document.querySelectorAll(sel).forEach(function(el) { el.remove(); });
            });
            // Remove invisible full-screen transparent clickjacking divs/anchors
            document.querySelectorAll('div, a').forEach(function(el) {
              var st = window.getComputedStyle(el);
              if ((st.position === 'fixed' || st.position === 'absolute') &&
                  parseInt(st.zIndex || '0', 10) > 999 &&
                  parseFloat(st.opacity || '1') < 0.15) {
                el.remove();
              }
            });
            // Strip target="_blank" so links stay inside our shielded viewer
            document.querySelectorAll('a[target="_blank"]').forEach(function(a) {
              a.removeAttribute('target');
            });
          } catch(e) {}
        })();
    """

    private fun extractHost(url: String): String? = runCatching {
        URI(url).host?.lowercase()?.removePrefix("www.")
    }.getOrNull()

    private fun rootDomain(host: String): String {
        val parts = host.split('.').filter { it.isNotBlank() }
        return if (parts.size >= 2) "${parts[parts.size - 2]}.${parts.last()}" else host
    }
}
