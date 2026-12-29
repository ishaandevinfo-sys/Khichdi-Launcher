package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import com.example.model.AppEntry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.ConcurrentHashMap

enum class OnlineIconSource(val label: String) {
    POPULAR_CDN("Popular CDN"),
    FDROID_FOSS("F-Droid FOSS")
}

data class OnlineDarkIconEntry(
    val packageName: String,
    val bitmap: Bitmap,
    val source: OnlineIconSource
)

data class OnlineDarkIconStatus(
    val isSyncing: Boolean = false,
    val fetchedCount: Int = 0,
    val popularCount: Int = 0,
    val fdroidCount: Int = 0,
    val lastSyncedAtMillis: Long = 0L,
    val errorNote: String? = null
)

data class OnlineDarkShowcaseItem(
    val id: String,
    val packageName: String,
    val label: String,
    val source: OnlineIconSource,
    val bitmap: Bitmap? = null,
    val isLoading: Boolean = false
)

/**
 * Real network-backed repository that fetches high-resolution PNG app icons from:
 *  1) Curated open CDNs (`homarr-labs/dashboard-icons` & `selfhst/icons` via jsDelivr)
 *     preferring `-light.png` glyphs crafted for dark adaptive icon plates, falling back to `.png`.
 *  2) Live F-Droid open-source repository API (`https://f-droid.org/api/v1/packages/{pkg}`)
 *     + high-DPI official F-Droid icon endpoint (`https://f-droid.org/repo/icons-640/{pkg}.{ver}.png`)
 *     for curated & dynamically discovered open-source F-Droid packages.
 *
 * All fetched icons are cached to disk inside `context.cacheDir/online_adaptive_dark_icons`
 * so subsequent launcher starts render instantaneously offline or online.
 */
class OnlineDarkIconRepository(context: Context) {

    private val cacheDir = File(context.cacheDir, "online_adaptive_dark_icons").apply {
        if (!exists()) mkdirs()
    }
    private val memoryCache = ConcurrentHashMap<String, OnlineDarkIconEntry>()
    private val failedPackages = ConcurrentHashMap.newKeySet<String>()
    private val networkSemaphore = Semaphore(6)

    companion object {
        private const val CONNECT_TIMEOUT_MS = 6_000
        private const val READ_TIMEOUT_MS = 8_000
        private const val MAX_ICON_BYTES = 1_500_000
        private const val TARGET_ICON_PX = 192
        private const val CACHE_TTL_MS = 7L * 24L * 60L * 60L * 1000L

        private const val DASHBOARD_ICONS_BASE = "https://cdn.jsdelivr.net/gh/homarr-labs/dashboard-icons/png/"
        private const val SELFHST_ICONS_BASE = "https://cdn.jsdelivr.net/gh/selfhst/icons/png/"
        private const val FDROID_API_BASE = "https://f-droid.org/api/v1/packages/"
        private const val FDROID_ICON_BASE = "https://f-droid.org/repo/icons-640/"

        private val SAFE_PACKAGE_REGEX = Regex("^[a-zA-Z0-9._-]+$")
        private val SAFE_SLUG_REGEX = Regex("^[a-z0-9-]+$")

        /**
         * Popular Android apps mapped to dashboard-icons / selfhst slugs.
         */
        private val POPULAR_APP_SLUGS: Map<String, List<String>> = mapOf(
            // Messaging & Social
            "com.whatsapp" to listOf("whatsapp"),
            "com.whatsapp.w4b" to listOf("whatsapp"),
            "com.instagram.android" to listOf("instagram"),
            "org.telegram.messenger" to listOf("telegram"),
            "org.telegram.messenger.web" to listOf("telegram"),
            "org.thunderdog.challegram" to listOf("telegram"),
            "com.discord" to listOf("discord"),
            "com.reddit.frontpage" to listOf("reddit"),
            "com.twitter.android" to listOf("x", "twitter"),
            "com.facebook.katana" to listOf("facebook"),
            "com.facebook.orca" to listOf("messenger", "facebook-messenger"),
            "com.snapchat.android" to listOf("snapchat"),
            "com.pinterest" to listOf("pinterest"),
            "com.linkedin.android" to listOf("linkedin"),
            "org.thoughtcrime.securesms" to listOf("signal"),
            "com.zhiliaoapp.musically" to listOf("tiktok"),
            "com.ss.android.ugc.trill" to listOf("tiktok"),
            "com.Slack" to listOf("slack"),
            "com.microsoft.teams" to listOf("microsoft-teams"),
            "us.zoom.videomeetings" to listOf("zoom"),
            "com.skype.raider" to listOf("skype"),
            "com.viber.voip" to listOf("viber"),
            "com.bsky.app" to listOf("bluesky"),
            "xyz.blueskyweb.app" to listOf("bluesky"),
            "org.joinmastodon.android" to listOf("mastodon"),

            // Google Suite
            "com.google.android.youtube" to listOf("youtube"),
            "com.google.android.apps.youtube.music" to listOf("youtube-music"),
            "com.android.chrome" to listOf("google-chrome", "chrome"),
            "com.chrome.beta" to listOf("google-chrome", "chrome"),
            "com.google.android.gm" to listOf("gmail"),
            "com.google.android.apps.maps" to listOf("google-maps"),
            "com.google.android.apps.docs" to listOf("google-drive"),
            "com.google.android.apps.docs.editors.docs" to listOf("google-docs"),
            "com.google.android.apps.docs.editors.sheets" to listOf("google-sheets"),
            "com.google.android.apps.photos" to listOf("google-photos"),
            "com.google.android.calendar" to listOf("google-calendar"),
            "com.google.android.keep" to listOf("google-keep"),
            "com.google.android.apps.translate" to listOf("google-translate"),
            "com.google.android.apps.authenticator2" to listOf("google-authenticator"),
            "com.google.android.apps.meetings" to listOf("google-meet"),
            "com.google.android.apps.tachyon" to listOf("google-meet"),
            "com.google.android.apps.chromecast.app" to listOf("google-home"),
            "com.google.android.apps.walletnfcrel" to listOf("google-wallet"),
            "com.google.android.apps.bard" to listOf("google-gemini", "gemini"),
            "com.google.android.googlequicksearchbox" to listOf("google"),
            "com.android.vending" to listOf("google-play"),

            // Media & Streaming
            "com.spotify.music" to listOf("spotify"),
            "com.spotify.lite" to listOf("spotify"),
            "com.netflix.mediaclient" to listOf("netflix"),
            "com.amazon.avod.thirdpartyclient" to listOf("amazon-prime-video", "prime-video"),
            "com.disney.disneyplus" to listOf("disney-plus"),
            "tv.twitch.android.app" to listOf("twitch"),
            "com.soundcloud.android" to listOf("soundcloud"),
            "com.shazam.android" to listOf("shazam"),
            "com.plexapp.android" to listOf("plex"),
            "com.audible.application" to listOf("audible"),
            "com.apple.android.music" to listOf("apple-music"),

            // Browsers
            "org.mozilla.firefox" to listOf("firefox"),
            "org.mozilla.firefox_beta" to listOf("firefox"),
            "com.brave.browser" to listOf("brave"),
            "com.opera.browser" to listOf("opera"),
            "com.opera.gx" to listOf("opera-gx", "opera"),
            "com.duckduckgo.mobile.android" to listOf("duckduckgo"),
            "com.vivaldi.browser" to listOf("vivaldi"),
            "com.microsoft.emmx" to listOf("microsoft-edge"),

            // Dev, Productivity & Cloud
            "com.github.android" to listOf("github"),
            "com.openai.chatgpt" to listOf("chatgpt", "openai"),
            "com.anthropic.claude" to listOf("claude"),
            "com.notion.id" to listOf("notion"),
            "md.obsidian" to listOf("obsidian"),
            "com.microsoft.office.outlook" to listOf("microsoft-outlook", "outlook"),
            "com.microsoft.skydrive" to listOf("onedrive", "microsoft-onedrive"),
            "com.dropbox.android" to listOf("dropbox"),
            "com.evernote" to listOf("evernote"),
            "com.todoist" to listOf("todoist"),
            "com.trello" to listOf("trello"),
            "com.canva.editor" to listOf("canva"),
            "com.figma.mirror" to listOf("figma"),
            "com.adobe.reader" to listOf("adobe-acrobat", "adobe"),
            "ch.protonmail.android" to listOf("proton-mail", "protonmail"),
            "ch.protonvpn.android" to listOf("proton-vpn", "protonvpn"),
            "proton.android.pass" to listOf("proton-pass"),
            "com.nordvpn.android" to listOf("nordvpn"),
            "com.tailscale.ipn" to listOf("tailscale"),

            // Shopping, Finance, Travel, Learning & Games
            "com.amazon.mShop.android.shopping" to listOf("amazon"),
            "com.paypal.android.p2pmobile" to listOf("paypal"),
            "com.ubercab" to listOf("uber"),
            "com.airbnb.android" to listOf("airbnb"),
            "com.duolingo" to listOf("duolingo"),
            "com.valvesoftware.android.steam.community" to listOf("steam"),
            "com.epicgames.portal" to listOf("epic-games"),
            "com.mojang.minecraftpe" to listOf("minecraft"),
            "com.roblox.client" to listOf("roblox")
        )

        /**
         * Popular Open-Source F-Droid apps mapped to optional CDN slugs AND eligible for
         * live official F-Droid icon API resolution (`f-droid.org/api/v1/packages/{pkg}`).
         */
        private val FDROID_APP_SLUGS: Map<String, List<String>> = mapOf(
            "org.fdroid.fdroid" to listOf("f-droid", "fdroid"),
            "org.fdroid.basic" to listOf("f-droid", "fdroid"),
            "com.looker.droidify" to listOf("droid-ify", "f-droid"),
            "com.machiav3lli.fdroid" to listOf("neo-store", "f-droid"),
            "dev.imranr.obtainium" to listOf("obtainium"),
            "com.aurora.store" to listOf("aurora-store"),
            "org.schabi.newpipe" to listOf("newpipe"),
            "com.termux" to listOf("termux"),
            "com.x8bit.bitwarden" to listOf("bitwarden"),
            "com.kunzisoft.keepass.free" to listOf("keepassdx", "keepassxc"),
            "keepass2android.keepass2android" to listOf("keepassxc"),
            "com.beemdevelopment.aegis" to listOf("aegis"),
            "de.danoeh.antennapod" to listOf("antennapod"),
            "app.organicmaps" to listOf("organic-maps"),
            "net.osmand.plus" to listOf("osmand"),
            "net.osmand" to listOf("osmand"),
            "org.videolan.vlc" to listOf("vlc"),
            "org.jellyfin.mobile" to listOf("jellyfin"),
            "io.homeassistant.companion.android" to listOf("home-assistant"),
            "com.nextcloud.client" to listOf("nextcloud"),
            "com.nutomic.syncthingandroid" to listOf("syncthing"),
            "com.github.catfriend1.syncthingandroid" to listOf("syncthing"),
            "org.kde.kdeconnect_tp" to listOf("kde-connect"),
            "im.vector.app" to listOf("element"),
            "io.element.android.x" to listOf("element"),
            "com.ichi2.anki" to listOf("anki"),
            "net.mullvad.mullvadvpn" to listOf("mullvad-vpn", "mullvad"),
            "com.wireguard.android" to listOf("wireguard"),
            "org.torproject.torbrowser" to listOf("tor-browser", "tor"),
            "org.mozilla.fennec_fdroid" to listOf("firefox"),
            "com.fsck.k9" to listOf("k-9-mail", "thunderbird"),
            "net.thunderbird.android" to listOf("thunderbird"),
            "de.tutao.tutanota" to listOf("tuta", "tutanota"),
            "org.standardnotes" to listOf("standard-notes"),
            "net.cozic.joplin" to listOf("joplin"),
            "org.localsend.localsend_app" to listOf("localsend"),
            "org.wikipedia" to listOf("wikipedia"),
            "org.lichess.mobileapp" to listOf("lichess"),
            "org.adaway" to listOf("adaway"),
            "eu.faircode.netguard" to listOf("netguard"),
            "org.briarproject.briar.android" to listOf("briar"),
            "app.mihon" to listOf("mihon", "tachiyomi"),
            "eu.kanade.tachiyomi" to listOf("tachiyomi"),
            "app.lawnchair" to listOf("lawnchair"),
            "org.breezyweather" to listOf("breezy-weather"),
            "com.nononsenseapps.feeder" to listOf("feeder"),
            "com.junkfood.seal" to listOf("seal"),
            "org.koreader.launcher" to listOf("koreader"),
            "org.fossify.gallery" to listOf("fossify-gallery", "fossify"),
            "org.fossify.calendar" to listOf("fossify-calendar", "fossify"),
            "org.fossify.contacts" to listOf("fossify-contacts", "fossify"),
            "org.fossify.clock" to listOf("fossify-clock", "fossify"),
            "org.fossify.messages" to listOf("fossify-messages", "fossify"),
            "org.fossify.phone" to listOf("fossify-phone", "fossify"),
            "org.fossify.filemanager" to listOf("fossify-file-manager", "fossify"),
            "org.fossify.notes" to listOf("fossify-notes", "fossify"),
            "org.fossify.musicplayer" to listOf("fossify-music-player", "fossify"),
            "de.westnordost.streetcomplete" to listOf("streetcomplete")
        )

        /**
         * Curated showcase apps displayed live in Icon Settings so the user can inspect
         * real internet-fetched Popular + F-Droid Adaptive Dark Icons immediately.
         */
        val SHOWCASE_SPECS: List<Triple<String, String, OnlineIconSource>> = listOf(
            // Popular Apps (CDN)
            Triple("com.whatsapp", "WhatsApp", OnlineIconSource.POPULAR_CDN),
            Triple("com.google.android.youtube", "YouTube", OnlineIconSource.POPULAR_CDN),
            Triple("com.spotify.music", "Spotify", OnlineIconSource.POPULAR_CDN),
            Triple("com.github.android", "GitHub", OnlineIconSource.POPULAR_CDN),
            Triple("org.telegram.messenger", "Telegram", OnlineIconSource.POPULAR_CDN),
            Triple("com.android.chrome", "Chrome", OnlineIconSource.POPULAR_CDN),
            // Open Source Apps from F-Droid
            Triple("org.fdroid.fdroid", "F-Droid", OnlineIconSource.FDROID_FOSS),
            Triple("org.schabi.newpipe", "NewPipe", OnlineIconSource.FDROID_FOSS),
            Triple("com.termux", "Termux", OnlineIconSource.FDROID_FOSS),
            Triple("com.x8bit.bitwarden", "Bitwarden", OnlineIconSource.FDROID_FOSS),
            Triple("app.organicmaps", "Organic Maps", OnlineIconSource.FDROID_FOSS),
            Triple("org.jellyfin.mobile", "Jellyfin", OnlineIconSource.FDROID_FOSS)
        )
    }

    /**
     * Immediately returns any already-cached icons from memory or disk without network I/O.
     */
    suspend fun loadCachedForApps(apps: List<AppEntry>): Map<String, OnlineDarkIconEntry> =
        withContext(Dispatchers.IO) {
            val out = LinkedHashMap<String, OnlineDarkIconEntry>()
            for (app in apps) {
                val pkg = app.packageName
                if (out.containsKey(pkg)) continue
                memoryCache[pkg]?.let {
                    out[pkg] = it
                    continue
                }
                readFromDiskCache(pkg)?.let { entry ->
                    memoryCache[pkg] = entry
                    out[pkg] = entry
                }
            }
            out
        }

    /**
     * Fetches real adaptive dark icons over HTTPS for all matching installed popular apps
     * and open-source F-Droid apps (plus live F-Droid API discovery for non-system FOSS packages).
     */
    suspend fun fetchIconsForApps(
        apps: List<AppEntry>,
        forceRefresh: Boolean = false
    ): Map<String, OnlineDarkIconEntry> = withContext(Dispatchers.IO) {
        if (forceRefresh) {
            failedPackages.clear()
        }

        val uniquePackages = apps.distinctBy { it.packageName }
        coroutineScope {
            uniquePackages.map { app ->
                async(Dispatchers.IO) {
                    val pkg = app.packageName
                    if (!forceRefresh) {
                        memoryCache[pkg]?.let { return@async pkg to it }
                        readFromDiskCache(pkg)?.let { cached ->
                            memoryCache[pkg] = cached
                            return@async pkg to cached
                        }
                    }
                    if (!forceRefresh && failedPackages.contains(pkg)) {
                        return@async null
                    }
                    val entry = resolvePackageOnline(app, forceRefresh)
                    if (entry != null) {
                        memoryCache[pkg] = entry
                        pkg to entry
                    } else {
                        failedPackages.add(pkg)
                        null
                    }
                }
            }.awaitAll()
        }.filterNotNull().toMap()
    }

    /**
     * Fetches the live Showcase strip (6 Popular CDN apps + 6 F-Droid open-source apps).
     */
    suspend fun fetchShowcaseIcons(forceRefresh: Boolean = false): List<OnlineDarkShowcaseItem> =
        withContext(Dispatchers.IO) {
            coroutineScope {
                SHOWCASE_SPECS.map { (pkg, label, source) ->
                    async(Dispatchers.IO) {
                        val cached = if (!forceRefresh) {
                            memoryCache[pkg] ?: readFromDiskCache(pkg)?.also { memoryCache[pkg] = it }
                        } else null

                        val entry = cached ?: resolveByPackageAndSource(pkg, source)?.also {
                            memoryCache[pkg] = it
                        }

                        OnlineDarkShowcaseItem(
                            id = pkg,
                            packageName = pkg,
                            label = label,
                            source = entry?.source ?: source,
                            bitmap = entry?.bitmap,
                            isLoading = false
                        )
                    }
                }.awaitAll()
            }
        }

    suspend fun clearCache() = withContext(Dispatchers.IO) {
        memoryCache.clear()
        failedPackages.clear()
        cacheDir.listFiles()?.forEach { runCatching { it.delete() } }
    }

    private suspend fun resolvePackageOnline(
        app: AppEntry,
        forceRefresh: Boolean
    ): OnlineDarkIconEntry? {
        val pkg = app.packageName
        if (!SAFE_PACKAGE_REGEX.matches(pkg)) return null

        // 1. Known F-Droid Open-Source app: try live F-Droid 640px icon API first, then CDN FOSS slugs
        if (FDROID_APP_SLUGS.containsKey(pkg)) {
            return resolveByPackageAndSource(pkg, OnlineIconSource.FDROID_FOSS)
        }

        // 2. Known Popular app: fetch bright/dark-optimized PNG from CDN
        if (POPULAR_APP_SLUGS.containsKey(pkg)) {
            return resolveByPackageAndSource(pkg, OnlineIconSource.POPULAR_CDN)
        }

        // 3. Dynamic discovery for any other installed non-system app:
        //    Check live F-Droid package API first (real FOSS apps hosted on F-Droid!)
        if (!app.isSystemApp) {
            fetchFromFdroidApi(pkg)?.let { bmp ->
                writeToDiskCache(pkg, OnlineIconSource.FDROID_FOSS, bmp)
                return OnlineDarkIconEntry(pkg, bmp, OnlineIconSource.FDROID_FOSS)
            }
            // Fallback slug guess from clean display label for popular third-party apps not in map
            val guessedSlug = app.label.lowercase()
                .replace(Regex("[^a-z0-9]+"), "-")
                .trim('-')
            if (guessedSlug.length in 3..24 && SAFE_SLUG_REGEX.matches(guessedSlug)) {
                fetchFromCdnSlugs(listOf(guessedSlug))?.let { bmp ->
                    writeToDiskCache(pkg, OnlineIconSource.POPULAR_CDN, bmp)
                    return OnlineDarkIconEntry(pkg, bmp, OnlineIconSource.POPULAR_CDN)
                }
            }
        }

        return null
    }

    private suspend fun resolveByPackageAndSource(
        pkg: String,
        source: OnlineIconSource
    ): OnlineDarkIconEntry? {
        if (!SAFE_PACKAGE_REGEX.matches(pkg)) return null
        return when (source) {
            OnlineIconSource.FDROID_FOSS -> {
                // Prefer official F-Droid live API + 640px PNG icon, fallback to FOSS CDN slug
                val fdroidSlugs = FDROID_APP_SLUGS[pkg].orEmpty()
                val bmp = fetchFromFdroidApi(pkg) ?: fetchFromCdnSlugs(fdroidSlugs)
                bmp?.let {
                    writeToDiskCache(pkg, OnlineIconSource.FDROID_FOSS, it)
                    OnlineDarkIconEntry(pkg, it, OnlineIconSource.FDROID_FOSS)
                }
            }
            OnlineIconSource.POPULAR_CDN -> {
                val slugs = POPULAR_APP_SLUGS[pkg].orEmpty()
                val bmp = fetchFromCdnSlugs(slugs)
                bmp?.let {
                    writeToDiskCache(pkg, OnlineIconSource.POPULAR_CDN, it)
                    OnlineDarkIconEntry(pkg, it, OnlineIconSource.POPULAR_CDN)
                }
            }
        }
    }

    /**
     * Queries F-Droid's official REST API (`https://f-droid.org/api/v1/packages/{pkg}`)
     * to discover the latest `suggestedVersionCode`, then downloads the crisp official
     * PNG icon from `https://f-droid.org/repo/icons-640/{pkg}.{suggestedVersionCode}.png`.
     */
    private suspend fun fetchFromFdroidApi(packageName: String): Bitmap? {
        if (!SAFE_PACKAGE_REGEX.matches(packageName)) return null
        val jsonText = downloadText("$FDROID_API_BASE$packageName") ?: return null
        val suggestedVersion = runCatching {
            val root = JSONObject(jsonText)
            val suggested = root.optLong("suggestedVersionCode", -1L)
            if (suggested > 0L) {
                suggested
            } else {
                val packages = root.optJSONArray("packages")
                if (packages != null && packages.length() > 0) {
                    packages.getJSONObject(0).optLong("versionCode", -1L)
                } else -1L
            }
        }.getOrDefault(-1L)
        if (suggestedVersion <= 0L) return null
        val iconUrl = "$FDROID_ICON_BASE$packageName.$suggestedVersion.png"
        return downloadBitmap(iconUrl)
    }

    /**
     * Fetches PNG glyphs from `homarr-labs/dashboard-icons` and `selfhst/icons` via jsDelivr.
     * Tries `-light.png` first (white/high-contrast glyphs made for dark backgrounds), then `.png`.
     */
    private suspend fun fetchFromCdnSlugs(slugs: List<String>): Bitmap? {
        for (rawSlug in slugs) {
            val slug = rawSlug.lowercase().trim()
            if (!SAFE_SLUG_REGEX.matches(slug)) continue
            val candidateUrls = listOf(
                "$DASHBOARD_ICONS_BASE$slug-light.png",
                "$DASHBOARD_ICONS_BASE$slug.png",
                "$SELFHST_ICONS_BASE$slug-light.png",
                "$SELFHST_ICONS_BASE$slug.png"
            )
            for (url in candidateUrls) {
                downloadBitmap(url)?.let { return it }
            }
        }
        return null
    }

    private suspend fun downloadText(urlString: String): String? = networkSemaphore.withPermit {
        runCatching {
            val conn = (URL(urlString).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = CONNECT_TIMEOUT_MS
                readTimeout = READ_TIMEOUT_MS
                instanceFollowRedirects = true
                setRequestProperty("User-Agent", "KhichadiLauncher/3.0-beta.1 (Android)")
                setRequestProperty("Accept", "application/json")
            }
            try {
                if (conn.responseCode != HttpURLConnection.HTTP_OK) return@runCatching null
                conn.inputStream.bufferedReader(Charsets.UTF_8).use { reader ->
                    val sb = StringBuilder()
                    val buf = CharArray(2048)
                    var total = 0
                    while (true) {
                        val read = reader.read(buf)
                        if (read <= 0) break
                        total += read
                        if (total > 256_000) break
                        sb.append(buf, 0, read)
                    }
                    sb.toString()
                }
            } finally {
                conn.disconnect()
            }
        }.getOrNull()
    }

    private suspend fun downloadBitmap(urlString: String): Bitmap? = networkSemaphore.withPermit {
        runCatching {
            val conn = (URL(urlString).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = CONNECT_TIMEOUT_MS
                readTimeout = READ_TIMEOUT_MS
                instanceFollowRedirects = true
                setRequestProperty("User-Agent", "KhichadiLauncher/3.0-beta.1 (Android)")
                setRequestProperty("Accept", "image/png,image/webp,image/*")
            }
            try {
                if (conn.responseCode != HttpURLConnection.HTTP_OK) return@runCatching null
                val bytes = conn.inputStream.use { input ->
                    val out = ByteArrayOutputStream()
                    val buf = ByteArray(8192)
                    var total = 0
                    while (true) {
                        val read = input.read(buf)
                        if (read <= 0) break
                        total += read
                        if (total > MAX_ICON_BYTES) return@runCatching null
                        out.write(buf, 0, read)
                    }
                    out.toByteArray()
                }
                decodeScaledBitmap(bytes)
            } finally {
                conn.disconnect()
            }
        }.getOrNull()
    }

    private fun decodeScaledBitmap(bytes: ByteArray): Bitmap? {
        if (bytes.isEmpty()) return null
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

        var sample = 1
        while ((bounds.outWidth / (sample * 2)) >= TARGET_ICON_PX &&
            (bounds.outHeight / (sample * 2)) >= TARGET_ICON_PX
        ) {
            sample *= 2
        }
        val opts = BitmapFactory.Options().apply {
            inSampleSize = sample
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        val decoded = BitmapFactory.decodeByteArray(bytes, 0, bytes.size, opts) ?: return null
        return if (decoded.width > TARGET_ICON_PX + 64 || decoded.height > TARGET_ICON_PX + 64) {
            val ratio = TARGET_ICON_PX.toFloat() / maxOf(decoded.width, decoded.height).toFloat()
            val w = (decoded.width * ratio).toInt().coerceAtLeast(1)
            val h = (decoded.height * ratio).toInt().coerceAtLeast(1)
            val scaled = Bitmap.createScaledBitmap(decoded, w, h, true)
            if (scaled !== decoded) decoded.recycle()
            scaled
        } else {
            decoded
        }
    }

    private fun cacheFile(packageName: String, source: OnlineIconSource): File {
        val prefix = if (source == OnlineIconSource.FDROID_FOSS) "fd_" else "pop_"
        val safeName = packageName.replace(Regex("[^a-zA-Z0-9._-]"), "_")
        return File(cacheDir, "$prefix$safeName.png")
    }

    private fun readFromDiskCache(packageName: String): OnlineDarkIconEntry? {
        val now = System.currentTimeMillis()
        for (source in listOf(OnlineIconSource.FDROID_FOSS, OnlineIconSource.POPULAR_CDN)) {
            val f = cacheFile(packageName, source)
            if (f.exists() && f.length() > 0L && (now - f.lastModified()) < CACHE_TTL_MS) {
                val bmp = runCatching { BitmapFactory.decodeFile(f.absolutePath) }.getOrNull()
                if (bmp != null) {
                    return OnlineDarkIconEntry(packageName, bmp, source)
                }
            }
        }
        return null
    }

    private fun writeToDiskCache(packageName: String, source: OnlineIconSource, bitmap: Bitmap) {
        runCatching {
            val f = cacheFile(packageName, source)
            f.outputStream().use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 95, out)
                out.flush()
            }
        }
    }
}
