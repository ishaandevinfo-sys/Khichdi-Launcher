package com.example.data

import android.app.ActivityOptions
import android.app.role.RoleManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.LauncherApps
import android.content.pm.PackageManager
import android.content.res.Resources
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.Build
import android.os.Process
import android.provider.Settings
import android.util.Xml
import com.example.model.AppEntry
import com.example.model.IconPackOption
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.xmlpull.v1.XmlPullParser
import java.util.Calendar
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.abs

private data class IconPackFilterData(
    val componentToDrawable: Map<String, String> = emptyMap(),
    val packageToDrawable: Map<String, String> = emptyMap(),
    val calendarPrefixes: Map<String, String> = emptyMap(),
    val iconBacks: List<String> = emptyList(),
    val iconMask: String? = null,
    val iconUpon: String? = null,
    val scaleFactor: Float = 0.80f
)

class InstalledAppsRepository(private val context: Context) {

    private val pm: PackageManager = context.packageManager
    private val iconPackDataCache = ConcurrentHashMap<String, IconPackFilterData>()
    private val iconDrawableCache = ConcurrentHashMap<String, Drawable>()
    private val installTimeCache = ConcurrentHashMap<String, Long>()
    @Volatile
    private var cachedIconPacks: List<IconPackOption>? = null
    private val maskPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        xfermode = PorterDuffXfermode(PorterDuff.Mode.DST_IN)
    }

    suspend fun getLauncherActivityCount(): Int = withContext(Dispatchers.IO) {
        val launcherApps = context.getSystemService(Context.LAUNCHER_APPS_SERVICE) as? LauncherApps
        val count = try {
            launcherApps?.getActivityList(null, Process.myUserHandle())?.size ?: 0
        } catch (_: Exception) {
            0
        }
        if (count > 0) return@withContext count
        val mainIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.queryIntentActivities(mainIntent, PackageManager.ResolveInfoFlags.of(0L)).size
        } else {
            @Suppress("DEPRECATION")
            pm.queryIntentActivities(mainIntent, 0).size
        }
    }

    suspend fun loadInstalledApps(
        customLabels: Map<String, String>,
        launchStats: Map<String, Pair<Int, Long>>
    ): List<AppEntry> = withContext(Dispatchers.IO) {
        val results = mutableListOf<AppEntry>()
        val seenKeys = HashSet<String>()

        val launcherApps = context.getSystemService(Context.LAUNCHER_APPS_SERVICE) as? LauncherApps
        val activityList = try {
            launcherApps?.getActivityList(null, Process.myUserHandle()).orEmpty()
        } catch (_: Exception) {
            emptyList()
        }

        if (activityList.isNotEmpty()) {
            for (info in activityList) {
                val pkg = info.applicationInfo.packageName
                if (pkg == context.packageName) continue
                val cls = info.componentName.className
                val key = "$pkg/$cls"
                if (!seenKeys.add(key)) continue

                val appInfo = info.applicationInfo
                val isSystem = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
                val installTime = installTimeCache.getOrPut(pkg) {
                    runCatching { pm.getPackageInfo(pkg, 0).firstInstallTime }.getOrDefault(0L)
                }
                val stats = launchStats[pkg]
                val icon = runCatching { info.getBadgedIcon(0) }.getOrNull()
                    ?: runCatching { pm.getApplicationIcon(pkg) }.getOrNull()

                results.add(
                    AppEntry(
                        packageName = pkg,
                        activityName = cls,
                        label = info.label?.toString().orEmpty().ifBlank { pkg },
                        customLabel = customLabels[key] ?: customLabels[pkg],
                        icon = icon,
                        isSystemApp = isSystem,
                        firstInstallTime = installTime,
                        launchCount = stats?.first ?: 0,
                        lastLaunchTime = stats?.second ?: 0L
                    )
                )
            }
        } else {
            val mainIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
            val resolved = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.queryIntentActivities(mainIntent, PackageManager.ResolveInfoFlags.of(0L))
            } else {
                @Suppress("DEPRECATION")
                pm.queryIntentActivities(mainIntent, 0)
            }
            for (ri in resolved) {
                val pkg = ri.activityInfo.packageName
                if (pkg == context.packageName) continue
                val cls = ri.activityInfo.name
                val key = "$pkg/$cls"
                if (!seenKeys.add(key)) continue

                val appInfo = ri.activityInfo.applicationInfo
                val isSystem = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
                val installTime = installTimeCache.getOrPut(pkg) {
                    runCatching { pm.getPackageInfo(pkg, 0).firstInstallTime }.getOrDefault(0L)
                }
                val stats = launchStats[pkg]
                val icon = runCatching { ri.loadIcon(pm) }.getOrNull()

                results.add(
                    AppEntry(
                        packageName = pkg,
                        activityName = cls,
                        label = ri.loadLabel(pm).toString().ifBlank { pkg },
                        customLabel = customLabels[key] ?: customLabels[pkg],
                        icon = icon,
                        isSystemApp = isSystem,
                        firstInstallTime = installTime,
                        launchCount = stats?.first ?: 0,
                        lastLaunchTime = stats?.second ?: 0L
                    )
                )
            }
        }

        results.sortedBy { it.displayLabel.lowercase() }
    }

    suspend fun discoverIconPacks(forceRefresh: Boolean = false): List<IconPackOption> = withContext(Dispatchers.IO) {
        if (!forceRefresh) {
            cachedIconPacks?.let { return@withContext it }
        }
        val builtIn = listOf(
            IconPackOption(
                id = "system",
                label = "Pixel System Default",
                description = "Original adaptive icons clipped to your chosen shape",
                isBuiltIn = true
            ),
            IconPackOption(
                id = "online_adaptive_dark",
                label = "Adaptive Dark Icons (Online & F-Droid)",
                description = "Dark adaptive icons fetched from the internet for popular & F-Droid FOSS apps",
                isBuiltIn = true
            ),
            IconPackOption(
                id = "themed_monochrome",
                label = "Material You Monochrome",
                description = "Dynamic Pixel themed icons synced to your wallpaper palette",
                isBuiltIn = true
            ),
            IconPackOption(
                id = "pastel_glass",
                label = "Pixel Pastel Glass",
                description = "Soft translucent Material 3 tinted icon badges",
                isBuiltIn = true
            ),
            IconPackOption(
                id = "amoled_neon",
                label = "Obsidian Ring",
                description = "Matte dark icon wells with Material You rim highlights",
                isBuiltIn = true
            )
        )

        val intents = listOf(
            Intent("org.adw.launcher.THEMES"),
            Intent("org.adw.launcher.icons.ACTION_PICK_ICON"),
            Intent("com.novalauncher.THEME"),
            Intent("com.anddoes.launcher.THEME"),
            Intent("com.teslacoilsw.launcher.THEME"),
            Intent("com.gau.go.launcherex.theme"),
            Intent("ginlemon.smartlauncher.THEMES"),
            Intent("com.dlto.atom.launcher.THEME"),
            Intent("com.sonymobile.home.ICON_PACK"),
            Intent("app.lawnchair.icons.THEMED_ICON"),
            Intent(Intent.ACTION_MAIN).addCategory("com.anddoes.launcher.THEME"),
            Intent(Intent.ACTION_MAIN).addCategory("com.teslacoilsw.launcher.THEME")
        )
        val externalMap = LinkedHashMap<String, IconPackOption>()
        for (intent in intents) {
            val resolved = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.queryIntentActivities(intent, PackageManager.ResolveInfoFlags.of(0L))
            } else {
                @Suppress("DEPRECATION")
                pm.queryIntentActivities(intent, 0)
            }
            for (ri in resolved) {
                val pkg = ri.activityInfo.packageName
                if (pkg == context.packageName || externalMap.containsKey(pkg)) continue
                val label = runCatching { ri.loadLabel(pm).toString() }.getOrDefault("").ifBlank { pkg }
                val icon = runCatching { ri.loadIcon(pm) }.getOrNull()
                externalMap[pkg] = IconPackOption(
                    id = pkg,
                    label = label,
                    description = "Third-party icon pack · $pkg",
                    isBuiltIn = false,
                    packageName = pkg,
                    previewIcon = icon
                )
            }
        }

        // Also detect installed apps that ship an appfilter.xml without standard launcher intent filters
        val launcherIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val allLauncherApps = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.queryIntentActivities(launcherIntent, PackageManager.ResolveInfoFlags.of(0L))
        } else {
            @Suppress("DEPRECATION")
            pm.queryIntentActivities(launcherIntent, 0)
        }
        for (ri in allLauncherApps) {
            val appInfo = ri.activityInfo.applicationInfo
            val isSystem = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
            if (isSystem) continue
            val pkg = ri.activityInfo.packageName
            if (pkg == context.packageName || externalMap.containsKey(pkg)) continue
            val hasAppFilter = runCatching {
                val res = pm.getResourcesForApplication(pkg)
                res.getIdentifier("appfilter", "xml", pkg) != 0 ||
                    res.getIdentifier("appfilter", "raw", pkg) != 0 ||
                    res.assets.list("")?.contains("appfilter.xml") == true
            }.getOrDefault(false)
            if (hasAppFilter) {
                val label = runCatching { ri.loadLabel(pm).toString() }.getOrDefault("").ifBlank { pkg }
                val icon = runCatching { ri.loadIcon(pm) }.getOrNull()
                externalMap[pkg] = IconPackOption(
                    id = pkg,
                    label = label,
                    description = "Third-party icon pack · $pkg",
                    isBuiltIn = false,
                    packageName = pkg,
                    previewIcon = icon
                )
            }
        }

        val combined = builtIn + externalMap.values.sortedBy { it.label.lowercase() }
        cachedIconPacks = combined
        combined
    }

    suspend fun preloadExternalIconPackIcons(
        packPackageName: String,
        apps: List<AppEntry>
    ): Map<String, Drawable> = withContext(Dispatchers.IO) {
        val packResources = runCatching { pm.getResourcesForApplication(packPackageName) }.getOrNull()
            ?: return@withContext emptyMap()
        val data = iconPackDataCache.getOrPut(packPackageName) {
            parseAppFilter(packResources, packPackageName)
        }
        val result = HashMap<String, Drawable>(apps.size)
        for (app in apps) {
            resolvePackIconInternal(
                packPackageName = packPackageName,
                packResources = packResources,
                data = data,
                appPackageName = app.packageName,
                appActivityName = app.activityName
            )?.let { result[app.componentKey] = it }
        }
        result
    }

    suspend fun resolveExternalPackIcon(
        packPackageName: String,
        appPackageName: String,
        appActivityName: String
    ): Drawable? = withContext(Dispatchers.IO) {
        val cacheKey = "$packPackageName|$appPackageName/$appActivityName"
        iconDrawableCache[cacheKey]?.let { return@withContext it }

        val packResources = runCatching { pm.getResourcesForApplication(packPackageName) }.getOrNull()
            ?: return@withContext null

        val data = iconPackDataCache.getOrPut(packPackageName) {
            parseAppFilter(packResources, packPackageName)
        }

        resolvePackIconInternal(
            packPackageName = packPackageName,
            packResources = packResources,
            data = data,
            appPackageName = appPackageName,
            appActivityName = appActivityName
        )
    }

    private fun resolvePackIconInternal(
        packPackageName: String,
        packResources: Resources,
        data: IconPackFilterData,
        appPackageName: String,
        appActivityName: String
    ): Drawable? {
        val cacheKey = "$packPackageName|$appPackageName/$appActivityName"
        iconDrawableCache[cacheKey]?.let { return it }

        val pkgLower = appPackageName.lowercase()
        val actLower = appActivityName.lowercase()
        val fullKey = "$pkgLower/$actLower"
        val shortKey = if (actLower.startsWith(pkgLower)) {
            "$pkgLower/${actLower.removePrefix(pkgLower)}"
        } else {
            fullKey
        }

        // 1. Dynamic Calendar icon support
        val calPrefix = data.calendarPrefixes[fullKey] ?: data.calendarPrefixes[shortKey]
        if (!calPrefix.isNullOrBlank()) {
            val day = Calendar.getInstance().get(Calendar.DAY_OF_MONTH)
            val calDrawable = loadPackDrawable(packResources, packPackageName, "$calPrefix$day")
                ?: loadPackDrawable(packResources, packPackageName, "${calPrefix}_$day")
            if (calDrawable != null) {
                iconDrawableCache[cacheKey] = calDrawable
                return calDrawable
            }
        }

        // 2. Direct component match, short component match, or package fallback
        val drawableName = data.componentToDrawable[fullKey]
            ?: data.componentToDrawable[shortKey]
            ?: data.packageToDrawable[pkgLower]

        if (!drawableName.isNullOrBlank()) {
            val loaded = loadPackDrawable(packResources, packPackageName, drawableName)
            if (loaded != null) {
                iconDrawableCache[cacheKey] = loaded
                return loaded
            }
        }

        // 3. Apply iconback / iconmask / iconupon uniform masking to unmapped apps
        if (data.iconBacks.isNotEmpty() || data.iconMask != null || data.iconUpon != null) {
            val original = runCatching { pm.getApplicationIcon(appPackageName) }.getOrNull()
            if (original != null) {
                val masked = renderMaskedIcon(
                    packResources = packResources,
                    packPkg = packPackageName,
                    appPkg = appPackageName,
                    original = original,
                    data = data
                )
                if (masked != null) {
                    iconDrawableCache[cacheKey] = masked
                    return masked
                }
            }
        }

        return null
    }

    private fun loadPackDrawable(
        res: Resources,
        packPkg: String,
        rawName: String
    ): Drawable? {
        val clean = rawName
            .removePrefix("@drawable/")
            .substringBeforeLast('.')
            .trim()
        if (clean.isEmpty()) return null
        val resId = res.getIdentifier(clean, "drawable", packPkg)
        if (resId == 0) return null
        return runCatching { res.getDrawable(resId, null) }.getOrNull()
    }

    private fun renderMaskedIcon(
        packResources: Resources,
        packPkg: String,
        appPkg: String,
        original: Drawable,
        data: IconPackFilterData
    ): Drawable? {
        val size = 192
        val result = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(result)

        val backName = data.iconBacks.takeIf { it.isNotEmpty() }?.let { backs ->
            backs[abs(appPkg.hashCode()) % backs.size]
        }
        val backDrawable = backName?.let { loadPackDrawable(packResources, packPkg, it) }
        val maskDrawable = data.iconMask?.let { loadPackDrawable(packResources, packPkg, it) }
        val uponDrawable = data.iconUpon?.let { loadPackDrawable(packResources, packPkg, it) }

        if (backDrawable == null && maskDrawable == null && uponDrawable == null) {
            result.recycle()
            return null
        }

        // Draw iconback first
        backDrawable?.apply {
            setBounds(0, 0, size, size)
            draw(canvas)
        }

        // Render scaled original icon into temp layer so iconmask clips cleanly
        val temp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        try {
            val tempCanvas = Canvas(temp)
            val scale = data.scaleFactor.coerceIn(0.45f, 1.0f)
            val inset = ((size * (1f - scale)) / 2f).toInt()
            original.setBounds(inset, inset, size - inset, size - inset)
            original.draw(tempCanvas)

            if (maskDrawable != null) {
                val maskBmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
                try {
                    val maskCanvas = Canvas(maskBmp)
                    maskDrawable.setBounds(0, 0, size, size)
                    maskDrawable.draw(maskCanvas)
                    tempCanvas.drawBitmap(maskBmp, 0f, 0f, maskPaint)
                } finally {
                    maskBmp.recycle()
                }
            }

            canvas.drawBitmap(temp, 0f, 0f, null)
        } finally {
            temp.recycle()
        }

        uponDrawable?.apply {
            setBounds(0, 0, size, size)
            draw(canvas)
        }

        return BitmapDrawable(context.resources, result)
    }

    private fun parseAppFilter(res: Resources, packageName: String): IconPackFilterData {
        val componentMap = HashMap<String, String>()
        val packageMap = HashMap<String, String>()
        val calendarMap = HashMap<String, String>()
        val iconBacks = mutableListOf<String>()
        var iconMask: String? = null
        var iconUpon: String? = null
        var scaleFactor = 0.80f

        fun runParser(parser: XmlPullParser) {
            var eventType = parser.eventType
            while (eventType != XmlPullParser.END_DOCUMENT) {
                if (eventType == XmlPullParser.START_TAG) {
                    when (parser.name.lowercase()) {
                        "item" -> {
                            val rawComp = parser.getAttributeValue(null, "component")
                            val drawable = parser.getAttributeValue(null, "drawable")
                            val normalized = normalizeComponentInfo(rawComp)
                            if (normalized != null && !drawable.isNullOrBlank()) {
                                componentMap[normalized] = drawable
                                val pkg = normalized.substringBefore('/')
                                packageMap.putIfAbsent(pkg, drawable)
                            }
                        }
                        "calendar" -> {
                            val rawComp = parser.getAttributeValue(null, "component")
                            val prefix = parser.getAttributeValue(null, "prefix")
                            val normalized = normalizeComponentInfo(rawComp)
                            if (normalized != null && !prefix.isNullOrBlank()) {
                                calendarMap[normalized] = prefix
                            }
                        }
                        "iconback" -> {
                            for (i in 0 until parser.attributeCount) {
                                val v = parser.getAttributeValue(i)
                                if (!v.isNullOrBlank()) iconBacks.add(v)
                            }
                        }
                        "iconmask" -> {
                            iconMask = parser.getAttributeValue(null, "img1")
                                ?: (0 until parser.attributeCount).firstOrNull()?.let { parser.getAttributeValue(it) }
                        }
                        "iconupon" -> {
                            iconUpon = parser.getAttributeValue(null, "img1")
                                ?: (0 until parser.attributeCount).firstOrNull()?.let { parser.getAttributeValue(it) }
                        }
                        "scale" -> {
                            parser.getAttributeValue(null, "factor")?.toFloatOrNull()?.let {
                                scaleFactor = it
                            }
                        }
                    }
                }
                eventType = parser.next()
            }
        }

        val xmlId = res.getIdentifier("appfilter", "xml", packageName)
        if (xmlId != 0) {
            runCatching { runParser(res.getXml(xmlId)) }
        }
        if (componentMap.isEmpty()) {
            val rawId = res.getIdentifier("appfilter", "raw", packageName)
            if (rawId != 0) {
                runCatching {
                    res.openRawResource(rawId).use { stream ->
                        val parser = Xml.newPullParser()
                        parser.setInput(stream, "UTF-8")
                        runParser(parser)
                    }
                }
            }
        }
        if (componentMap.isEmpty()) {
            runCatching {
                res.assets.open("appfilter.xml").use { stream ->
                    val parser = Xml.newPullParser()
                    parser.setInput(stream, "UTF-8")
                    runParser(parser)
                }
            }
        }

        return IconPackFilterData(
            componentToDrawable = componentMap,
            packageToDrawable = packageMap,
            calendarPrefixes = calendarMap,
            iconBacks = iconBacks,
            iconMask = iconMask,
            iconUpon = iconUpon,
            scaleFactor = scaleFactor
        )
    }

    private fun normalizeComponentInfo(raw: String?): String? {
        if (raw.isNullOrBlank()) return null
        val inner = raw.trim()
            .removePrefix("ComponentInfo{")
            .removeSuffix("}")
            .trim()
        if (!inner.contains('/')) return null
        return inner.lowercase()
    }

    fun launchApp(packageName: String, activityName: String): Boolean {
        val launcherApps = context.getSystemService(Context.LAUNCHER_APPS_SERVICE) as? LauncherApps
        val component = ComponentName(packageName, activityName)
        val options = ActivityOptions.makeCustomAnimation(
            context,
            android.R.anim.fade_in,
            android.R.anim.fade_out
        ).toBundle()

        val launchedViaLauncherApps = runCatching {
            if (launcherApps != null) {
                launcherApps.startMainActivity(component, Process.myUserHandle(), null, options)
                true
            } else false
        }.getOrDefault(false)

        if (launchedViaLauncherApps) return true

        val explicitIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
            setComponent(component)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
        }
        val launchedExplicit = runCatching {
            context.startActivity(explicitIntent, options)
            true
        }.getOrDefault(false)
        if (launchedExplicit) return true

        val fallback = pm.getLaunchIntentForPackage(packageName)?.apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        } ?: return false
        return runCatching {
            context.startActivity(fallback, options)
            true
        }.getOrDefault(false)
    }

    fun openAppInfo(packageName: String) {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", packageName, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }

    fun uninstallApp(packageName: String) {
        val intent = Intent(Intent.ACTION_DELETE).apply {
            data = Uri.fromParts("package", packageName, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }

    fun openSystemSearch(query: String? = null) {
        if (query.isNullOrBlank()) {
            val googleApp = pm.getLaunchIntentForPackage("com.google.android.googlequicksearchbox")?.apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            if (googleApp != null && runCatching { context.startActivity(googleApp); true }.getOrDefault(false)) {
                return
            }
        }

        val webSearch = Intent(Intent.ACTION_WEB_SEARCH).apply {
            if (!query.isNullOrBlank()) putExtra("query", query)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        if (runCatching { context.startActivity(webSearch); true }.getOrDefault(false)) return

        val browserSearch = Intent(
            Intent.ACTION_VIEW,
            Uri.parse("https://www.google.com/search?q=${Uri.encode(query.orEmpty())}")
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { context.startActivity(browserSearch) }
    }

    fun openVoiceSearch(): Boolean {
        val voiceIntent = Intent("android.speech.action.VOICE_SEARCH_HANDS_FREE").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        if (runCatching { context.startActivity(voiceIntent); true }.getOrDefault(false)) return true

        val googleVoice = Intent("android.speech.action.WEB_SEARCH").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching {
            context.startActivity(googleVoice)
            true
        }.getOrDefault(false)
    }

    fun openGoogleLens(): Boolean {
        val lensPkg = pm.getLaunchIntentForPackage("com.google.ar.lens")?.apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        if (lensPkg != null && runCatching { context.startActivity(lensPkg); true }.getOrDefault(false)) {
            return true
        }
        val lensUri = Intent(Intent.ACTION_VIEW, Uri.parse("google://lens")).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        if (runCatching { context.startActivity(lensUri); true }.getOrDefault(false)) return true

        val cameraIntent = Intent("android.media.action.STILL_IMAGE_CAMERA").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching {
            context.startActivity(cameraIntent)
            true
        }.getOrDefault(false)
    }

    fun isDefaultHomeLauncher(): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val roleManager = context.getSystemService(Context.ROLE_SERVICE) as? RoleManager
            if (roleManager != null && roleManager.isRoleAvailable(RoleManager.ROLE_HOME)) {
                return roleManager.isRoleHeld(RoleManager.ROLE_HOME)
            }
        }
        val homeIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
        val res = pm.resolveActivity(homeIntent, PackageManager.MATCH_DEFAULT_ONLY)
        return res?.activityInfo?.packageName == context.packageName
    }

    fun createSetDefaultHomeIntent(): Intent {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val roleManager = context.getSystemService(Context.ROLE_SERVICE) as? RoleManager
            if (roleManager != null && roleManager.isRoleAvailable(RoleManager.ROLE_HOME)) {
                return roleManager.createRequestRoleIntent(RoleManager.ROLE_HOME)
            }
        }
        return Intent(Settings.ACTION_HOME_SETTINGS)
    }
}
