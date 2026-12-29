package com.example.ui

import android.app.Application
import android.content.Intent
import android.graphics.drawable.Drawable
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.data.InstalledAppsRepository
import com.example.data.LauncherPreferencesRepository
import com.example.data.OnlineDarkIconEntry
import com.example.data.OnlineDarkIconRepository
import com.example.data.OnlineDarkIconStatus
import com.example.data.OnlineDarkShowcaseItem
import com.example.data.OnlineIconSource
import com.example.model.AdaptiveDarkIconMode
import com.example.model.AppEntry
import com.example.model.DrawerSortOrder
import com.example.model.HomeItem
import com.example.model.IconPackOption
import com.example.model.LabCategory
import com.example.model.LabFeature
import com.example.model.LauncherSettings
import com.example.model.ShortcutSlotItem
import com.example.model.WidgetType
import com.example.model.hasFeature
import com.example.ui.components.IconBitmapCache
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.util.UUID

data class LauncherUiState(
    val isLoading: Boolean = true,
    val settings: LauncherSettings = LauncherSettings(),
    val installedApps: List<AppEntry> = emptyList(),
    val visibleDrawerApps: List<AppEntry> = emptyList(),
    val suggestedApps: List<AppEntry> = emptyList(),
    val homeItems: List<HomeItem> = emptyList(),
    val availableIconPacks: List<IconPackOption> = emptyList(),
    val isDefaultHome: Boolean = false,
    val focusDimActive: Boolean = false,
    val searchQuery: String = ""
)

private data class PreparedDrawerCatalog(
    val settings: LauncherSettings = LauncherSettings(),
    val allApps: List<AppEntry> = emptyList(),
    val unhiddenApps: List<AppEntry> = emptyList(),
    val labelLowerMap: Map<String, String> = emptyMap(),
    val sortedBaseApps: List<AppEntry> = emptyList(),
    val suggestedApps: List<AppEntry> = emptyList(),
    val prefixOnlySearch: Boolean = false
)

class LauncherViewModel(application: Application) : AndroidViewModel(application) {

    private val appsRepo = InstalledAppsRepository(application)
    private val prefsRepo = LauncherPreferencesRepository(application)
    private val onlineDarkIconRepo = OnlineDarkIconRepository(application)

    private val settingsMutex = Mutex()
    private val homeItemsMutex = Mutex()

    private val _liveSettings = MutableStateFlow<LauncherSettings?>(null)
    private val _liveHomeItems = MutableStateFlow<List<HomeItem>?>(null)

    private val _installedApps = MutableStateFlow<List<AppEntry>>(emptyList())
    private val _iconPacks = MutableStateFlow<List<IconPackOption>>(emptyList())
    private val _isLoading = MutableStateFlow(true)
    private val _isDefaultHome = MutableStateFlow(false)
    private val _focusDimActive = MutableStateFlow(false)
    private val _searchQuery = MutableStateFlow("")
    private val _externalPackIcons = MutableStateFlow<Map<String, Drawable>>(emptyMap())
    private val _onlineDarkIcons = MutableStateFlow<Map<String, OnlineDarkIconEntry>>(emptyMap())
    private val _onlineDarkIconStatus = MutableStateFlow(OnlineDarkIconStatus())
    private val _showcaseDarkIcons = MutableStateFlow(
        OnlineDarkIconRepository.SHOWCASE_SPECS.map { (pkg, label, src) ->
            OnlineDarkShowcaseItem(
                id = pkg,
                packageName = pkg,
                label = label,
                source = src,
                bitmap = null,
                isLoading = true
            )
        }
    )

    val externalPackIcons: StateFlow<Map<String, Drawable>> = _externalPackIcons.asStateFlow()
    val onlineDarkIcons: StateFlow<Map<String, OnlineDarkIconEntry>> = _onlineDarkIcons.asStateFlow()
    val onlineDarkIconStatus: StateFlow<OnlineDarkIconStatus> = _onlineDarkIconStatus.asStateFlow()
    val showcaseDarkIcons: StateFlow<List<OnlineDarkShowcaseItem>> = _showcaseDarkIcons.asStateFlow()

    val settingsFlow: StateFlow<LauncherSettings> = combine(
        _liveSettings,
        prefsRepo.settingsFlow
    ) { live, stored -> live ?: stored }
        .distinctUntilChanged()
        .stateIn(viewModelScope, SharingStarted.Eagerly, LauncherSettings())

    private val homeItemsStateFlow: StateFlow<List<HomeItem>> = combine(
        _liveHomeItems,
        prefsRepo.homeItemsFlow
    ) { live, stored -> live ?: stored }
        .distinctUntilChanged()
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    private val drawerCatalogFlow = combine(
        settingsFlow,
        _installedApps
    ) { settings, allApps ->
        val hideSystemApps = settings.hasFeature(LabFeature.DRAWER_HIDE_SYSTEM_APPS)
        val prefixOnlySearch = settings.hasFeature(LabFeature.DRAWER_USER_APPS_ONLY_SEARCH)
        val reverseSort = settings.hasFeature(LabFeature.DRAWER_REVERSE_SORT)

        val unhiddenApps = ArrayList<AppEntry>(allApps.size)
        val labelLowerMap = HashMap<String, String>(allApps.size)
        for (app in allApps) {
            if (app.packageName !in settings.hiddenPackages) {
                labelLowerMap[app.componentKey] = app.displayLabel.lowercase()
                if (!hideSystemApps || !app.isSystemApp) {
                    unhiddenApps.add(app)
                }
            }
        }

        val sorted = when (settings.drawerSortOrder) {
            DrawerSortOrder.A_TO_Z -> unhiddenApps.sortedBy { labelLowerMap[it.componentKey].orEmpty() }
            DrawerSortOrder.MOST_USED -> unhiddenApps.sortedWith(
                compareByDescending<AppEntry> { it.launchCount }
                    .thenByDescending { it.lastLaunchTime }
                    .thenBy { labelLowerMap[it.componentKey].orEmpty() }
            )
            DrawerSortOrder.RECENTLY_INSTALLED -> unhiddenApps.sortedWith(
                compareByDescending<AppEntry> { it.firstInstallTime }
                    .thenBy { labelLowerMap[it.componentKey].orEmpty() }
            )
        }
        val sortedBase = if (reverseSort) sorted.asReversed() else sorted

        val suggested = unhiddenApps
            .sortedWith(
                compareByDescending<AppEntry> { it.launchCount }
                    .thenByDescending { it.lastLaunchTime }
                    .thenBy { labelLowerMap[it.componentKey].orEmpty() }
            )
            .take(5)

        PreparedDrawerCatalog(
            settings = settings,
            allApps = allApps,
            unhiddenApps = unhiddenApps,
            labelLowerMap = labelLowerMap,
            sortedBaseApps = sortedBase,
            suggestedApps = suggested,
            prefixOnlySearch = prefixOnlySearch
        )
    }.flowOn(Dispatchers.Default)

    val uiState: StateFlow<LauncherUiState> = combine(
        _isLoading,
        drawerCatalogFlow,
        homeItemsStateFlow,
        _iconPacks,
        _isDefaultHome,
        _focusDimActive,
        _searchQuery
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val loading = values[0] as Boolean
        val catalog = values[1] as PreparedDrawerCatalog
        val homeItems = values[2] as List<HomeItem>
        val packs = values[3] as List<IconPackOption>
        val defaultHome = values[4] as Boolean
        val focusDim = values[5] as Boolean
        val query = values[6] as String

        val visibleApps = if (query.isBlank()) {
            catalog.sortedBaseApps
        } else {
            val q = query.trim().lowercase()
            catalog.sortedBaseApps.filter { app ->
                val lowerLabel = catalog.labelLowerMap[app.componentKey].orEmpty()
                if (catalog.prefixOnlySearch) {
                    lowerLabel.startsWith(q)
                } else {
                    lowerLabel.contains(q) || app.packageName.lowercase().contains(q)
                }
            }
        }

        LauncherUiState(
            isLoading = loading,
            settings = catalog.settings,
            installedApps = catalog.allApps,
            visibleDrawerApps = visibleApps,
            suggestedApps = catalog.suggestedApps,
            homeItems = homeItems,
            availableIconPacks = packs,
            isDefaultHome = defaultHome,
            focusDimActive = focusDim,
            searchQuery = query
        )
    }
        .flowOn(Dispatchers.Default)
        .distinctUntilChanged()
        .stateIn(viewModelScope, SharingStarted.Eagerly, LauncherUiState())

    private var lastKnownLauncherCount: Int = -1

    init {
        refreshAll(forceRescanPacks = false)
    }

    fun refreshAll(forceRescanPacks: Boolean = true) {
        viewModelScope.launch {
            if (_installedApps.value.isEmpty()) {
                _isLoading.value = true
            }
            val labels = prefsRepo.customLabelsFlow.first()
            val stats = prefsRepo.launchStatsFlow.first()
            val settings = prefsRepo.settingsFlow.first()
            if (_liveSettings.value == null) {
                _liveSettings.value = settings
            }
            val apps = appsRepo.loadInstalledApps(labels, stats)
            lastKnownLauncherCount = apps.size
            _installedApps.value = apps
            _iconPacks.value = appsRepo.discoverIconPacks(forceRefresh = forceRescanPacks)
            _isDefaultHome.value = appsRepo.isDefaultHomeLauncher()

            val initialized = prefsRepo.isLayoutInitialized()
            if (!initialized && apps.isNotEmpty()) {
                val defaultLayout = prefsRepo.buildDefaultHomeLayout(
                    installedApps = apps,
                    gridColumns = settings.gridColumns,
                    hotseatCount = settings.hotseatCount
                )
                commitHomeItems(defaultLayout)
            } else if (_liveHomeItems.value == null) {
                _liveHomeItems.value = prefsRepo.homeItemsFlow.first()
            }

            preloadExternalIconPackIfSelected(settingsFlow.value.selectedIconPackId, apps)
            _isLoading.value = false
            val currentSettings = settingsFlow.value
            val hiRes = currentSettings.hasFeature(LabFeature.POWER_EXPERT_CLEAR_ICON_CACHE)
            viewModelScope.launch {
                IconBitmapCache.prewarm(
                    apps = apps,
                    iconPackId = currentSettings.selectedIconPackId,
                    externalPackIcons = _externalPackIcons.value,
                    hiRes = hiRes
                )
            }
            if (currentSettings.adaptiveDarkIconMode != AdaptiveDarkIconMode.OFF ||
                currentSettings.selectedIconPackId == "online_adaptive_dark"
            ) {
                syncOnlineDarkIconsInternal(apps, forceRefresh = false)
            }
        }
    }

    fun refreshIfNeeded() {
        if (_installedApps.value.isEmpty()) {
            refreshAll(forceRescanPacks = false)
            return
        }
        viewModelScope.launch {
            _isDefaultHome.value = appsRepo.isDefaultHomeLauncher()
            val currentCount = appsRepo.getLauncherActivityCount()
            if (lastKnownLauncherCount >= 0 && kotlin.math.abs(currentCount - lastKnownLauncherCount) > 1) {
                refreshAll(forceRescanPacks = true)
            }
        }
    }

    fun refreshDefaultHomeStatus() {
        _isDefaultHome.value = appsRepo.isDefaultHomeLauncher()
    }

    fun refreshIconPacks() {
        viewModelScope.launch {
            _iconPacks.value = appsRepo.discoverIconPacks(forceRefresh = true)
            preloadExternalIconPackIfSelected(settingsFlow.value.selectedIconPackId, _installedApps.value)
        }
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun updateSettings(transform: (LauncherSettings) -> LauncherSettings) {
        val current = _liveSettings.value ?: settingsFlow.value
        val updated = transform(current)
        if (updated == current) return
        _liveSettings.value = updated

        val prevHiRes = current.hasFeature(LabFeature.POWER_EXPERT_CLEAR_ICON_CACHE)
        val nextHiRes = updated.hasFeature(LabFeature.POWER_EXPERT_CLEAR_ICON_CACHE)
        if (prevHiRes != nextHiRes) {
            IconBitmapCache.clear()
        }
        if (updated.selectedIconPackId != current.selectedIconPackId || prevHiRes != nextHiRes) {
            preloadExternalIconPackIfSelected(updated.selectedIconPackId, _installedApps.value, nextHiRes)
        }
        val darkNowEnabled = updated.adaptiveDarkIconMode != AdaptiveDarkIconMode.OFF ||
            updated.selectedIconPackId == "online_adaptive_dark"
        val darkWasEnabled = current.adaptiveDarkIconMode != AdaptiveDarkIconMode.OFF ||
            current.selectedIconPackId == "online_adaptive_dark"
        if (darkNowEnabled && (!darkWasEnabled || _onlineDarkIcons.value.isEmpty())) {
            syncOnlineDarkIcons(forceRefresh = false)
        }

        viewModelScope.launch {
            settingsMutex.withLock {
                val snapshot = _liveSettings.value ?: updated
                prefsRepo.saveSettings(snapshot)
            }
        }
    }

    suspend fun updateSettingsAndCommit(transform: (LauncherSettings) -> LauncherSettings) {
        val current = _liveSettings.value ?: settingsFlow.value
        val updated = transform(current)
        _liveSettings.value = updated
        val prevHiRes = current.hasFeature(LabFeature.POWER_EXPERT_CLEAR_ICON_CACHE)
        val nextHiRes = updated.hasFeature(LabFeature.POWER_EXPERT_CLEAR_ICON_CACHE)
        if (prevHiRes != nextHiRes) {
            IconBitmapCache.clear()
        }
        settingsMutex.withLock {
            val snapshot = _liveSettings.value ?: updated
            prefsRepo.saveSettings(snapshot)
        }
    }

    private fun commitHomeItems(items: List<HomeItem>) {
        _liveHomeItems.value = items
        viewModelScope.launch {
            homeItemsMutex.withLock {
                val snapshot = _liveHomeItems.value ?: items
                prefsRepo.saveHomeItems(snapshot)
            }
        }
    }

    fun toggleLabFeature(feature: LabFeature, enabled: Boolean) {
        updateSettings { current ->
            val next = current.enabledFeatures.toMutableSet()
            if (enabled) next.add(feature.key) else next.remove(feature.key)
            current.copy(enabledFeatures = next)
        }
    }

    fun disableAllLabFeatures() {
        updateSettings { it.copy(enabledFeatures = emptySet()) }
    }

    fun toggleLabCategory(category: LabCategory, enableAll: Boolean) {
        updateSettings { current ->
            val next = current.enabledFeatures.toMutableSet()
            val keys = LabFeature.entries.filter { it.category == category }.map { it.key }
            if (enableAll) next.addAll(keys) else next.removeAll(keys.toSet())
            current.copy(enabledFeatures = next)
        }
    }

    suspend fun buildBackupPreviewJson(): String = withContext(Dispatchers.Default) {
        prefsRepo.exportBackupJson(BuildConfig.VERSION_NAME)
    }

    suspend fun exportBackupToUri(uri: Uri): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val json = prefsRepo.exportBackupJson(BuildConfig.VERSION_NAME)
            val stream = getApplication<Application>().contentResolver.openOutputStream(uri)
                ?: error("Unable to open destination file for writing")
            stream.use { out ->
                out.write(json.toByteArray(Charsets.UTF_8))
                out.flush()
            }
            json
        }
    }

    suspend fun parseBackupFromUri(uri: Uri): Result<LauncherPreferencesRepository.ParsedBackup> = withContext(Dispatchers.IO) {
        runCatching {
            val stream = getApplication<Application>().contentResolver.openInputStream(uri)
                ?: error("Unable to open selected backup file")
            val rawText = stream.use { input ->
                val bytes = input.readBytes()
                require(bytes.size <= 5 * 1024 * 1024) { "Backup file is too large (max 5 MB)" }
                bytes.toString(Charsets.UTF_8)
            }
            prefsRepo.parseBackupJson(
                rawJson = rawText,
                fallbackSettings = settingsFlow.value,
                fallbackHomeItems = homeItemsStateFlow.value
            ).getOrThrow()
        }
    }

    suspend fun applyBackup(backup: LauncherPreferencesRepository.ParsedBackup): Result<Unit> = runCatching {
        settingsMutex.withLock {
            homeItemsMutex.withLock {
                _liveSettings.value = backup.settings
                _liveHomeItems.value = backup.homeItems
                prefsRepo.restoreBackup(backup)
            }
        }
        IconBitmapCache.clear()
        val stats = prefsRepo.launchStatsFlow.first()
        val apps = appsRepo.loadInstalledApps(backup.customLabels, stats)
        _installedApps.value = apps
        preloadExternalIconPackIfSelected(
            packId = backup.settings.selectedIconPackId,
            apps = apps,
            hiRes = backup.settings.hasFeature(LabFeature.POWER_EXPERT_CLEAR_ICON_CACHE)
        )
    }

    private fun preloadExternalIconPackIfSelected(
        packId: String,
        apps: List<AppEntry>,
        hiRes: Boolean = settingsFlow.value.hasFeature(LabFeature.POWER_EXPERT_CLEAR_ICON_CACHE)
    ) {
        val pack = _iconPacks.value.firstOrNull { it.id == packId }
        if (pack == null || pack.isBuiltIn || pack.packageName == null) {
            if (_externalPackIcons.value.isNotEmpty()) {
                _externalPackIcons.value = emptyMap()
            }
            viewModelScope.launch {
                IconBitmapCache.prewarm(apps, packId, emptyMap(), hiRes)
            }
            return
        }
        viewModelScope.launch {
            val loaded = appsRepo.preloadExternalIconPackIcons(pack.packageName, apps)
            _externalPackIcons.value = loaded
            IconBitmapCache.prewarm(apps, packId, loaded, hiRes)
        }
    }

    fun syncOnlineDarkIcons(forceRefresh: Boolean = false) {
        val apps = _installedApps.value
        if (apps.isEmpty()) return
        syncOnlineDarkIconsInternal(apps, forceRefresh = forceRefresh)
    }

    private fun syncOnlineDarkIconsInternal(apps: List<AppEntry>, forceRefresh: Boolean) {
        viewModelScope.launch {
            if (!forceRefresh && _onlineDarkIcons.value.isEmpty()) {
                val cached = onlineDarkIconRepo.loadCachedForApps(apps)
                if (cached.isNotEmpty()) {
                    _onlineDarkIcons.value = cached
                    publishOnlineDarkStatus(cached, isSyncing = true, errorNote = null)
                }
            }
            _onlineDarkIconStatus.value = _onlineDarkIconStatus.value.copy(
                isSyncing = true,
                errorNote = null
            )
            runCatching {
                onlineDarkIconRepo.fetchIconsForApps(apps, forceRefresh = forceRefresh)
            }.onSuccess { fetched ->
                _onlineDarkIcons.value = fetched
                publishOnlineDarkStatus(fetched, isSyncing = false, errorNote = null)
            }.onFailure { err ->
                _onlineDarkIconStatus.value = _onlineDarkIconStatus.value.copy(
                    isSyncing = false,
                    errorNote = err.message ?: "Network unavailable"
                )
            }
        }
    }

    fun loadOnlineDarkShowcase(forceRefresh: Boolean = false) {
        viewModelScope.launch {
            if (forceRefresh || _showcaseDarkIcons.value.all { it.bitmap == null }) {
                _showcaseDarkIcons.value = _showcaseDarkIcons.value.map { it.copy(isLoading = true) }
            }
            val loaded = runCatching {
                onlineDarkIconRepo.fetchShowcaseIcons(forceRefresh = forceRefresh)
            }.getOrElse {
                _showcaseDarkIcons.value.map { it.copy(isLoading = false) }
            }
            _showcaseDarkIcons.value = loaded
        }
    }

    fun clearOnlineDarkIconCache() {
        viewModelScope.launch {
            onlineDarkIconRepo.clearCache()
            _onlineDarkIcons.value = emptyMap()
            _onlineDarkIconStatus.value = OnlineDarkIconStatus()
            _showcaseDarkIcons.value = OnlineDarkIconRepository.SHOWCASE_SPECS.map { (pkg, label, src) ->
                OnlineDarkShowcaseItem(
                    id = pkg,
                    packageName = pkg,
                    label = label,
                    source = src,
                    bitmap = null,
                    isLoading = false
                )
            }
        }
    }

    private fun publishOnlineDarkStatus(
        entries: Map<String, OnlineDarkIconEntry>,
        isSyncing: Boolean,
        errorNote: String?
    ) {
        val popularCount = entries.values.count { it.source == OnlineIconSource.POPULAR_CDN }
        val fdroidCount = entries.values.count { it.source == OnlineIconSource.FDROID_FOSS }
        _onlineDarkIconStatus.value = OnlineDarkIconStatus(
            isSyncing = isSyncing,
            fetchedCount = entries.size,
            popularCount = popularCount,
            fdroidCount = fdroidCount,
            lastSyncedAtMillis = System.currentTimeMillis(),
            errorNote = errorNote
        )
    }

    fun launchApp(app: AppEntry) {
        launchComponent(app.packageName, app.activityName)
    }

    fun launchComponent(packageName: String, activityName: String) {
        val ok = appsRepo.launchApp(packageName, activityName)
        if (ok) {
            val now = System.currentTimeMillis()
            _installedApps.value = _installedApps.value.map { entry ->
                if (entry.packageName == packageName) {
                    entry.copy(launchCount = entry.launchCount + 1, lastLaunchTime = now)
                } else {
                    entry
                }
            }
            viewModelScope.launch {
                prefsRepo.recordAppLaunch(packageName)
            }
        }
    }

    fun launchLastUsedApp() {
        val last = _installedApps.value.maxByOrNull { it.lastLaunchTime }
        if (last != null && last.lastLaunchTime > 0L) {
            launchApp(last)
        }
    }

    fun openAppInfo(packageName: String) = appsRepo.openAppInfo(packageName)

    fun uninstallApp(packageName: String) = appsRepo.uninstallApp(packageName)

    fun openSystemSearch(query: String? = null) = appsRepo.openSystemSearch(query)

    fun openVoiceSearch(): Boolean = appsRepo.openVoiceSearch()

    fun openGoogleLens(): Boolean = appsRepo.openGoogleLens()

    fun createSetDefaultHomeIntent(): Intent = appsRepo.createSetDefaultHomeIntent()

    fun toggleFocusDim() {
        _focusDimActive.value = !_focusDimActive.value
    }

    fun renameApp(app: AppEntry, newLabel: String?) {
        viewModelScope.launch {
            prefsRepo.setCustomLabel(app.componentKey, newLabel)
            val labels = prefsRepo.customLabelsFlow.first()
            val stats = prefsRepo.launchStatsFlow.first()
            _installedApps.value = appsRepo.loadInstalledApps(labels, stats)
        }
    }

    fun toggleHideApp(packageName: String) {
        updateSettings { s ->
            val next = s.hiddenPackages.toMutableSet()
            if (!next.add(packageName)) {
                next.remove(packageName)
            }
            s.copy(hiddenPackages = next)
        }
    }

    fun placeAppOnHome(
        app: AppEntry,
        targetPage: Int,
        targetRow: Int? = null,
        targetCol: Int? = null
    ): Boolean {
        val settings = settingsFlow.value
        if (settings.lockLayout) return false
        if (targetPage < -1 || targetPage >= settings.homePageCount) return false

        val items = (_liveHomeItems.value ?: homeItemsStateFlow.value).toMutableList()
        val maxCols = if (targetPage == -1) settings.hotseatCount else settings.gridColumns
        val maxRows = if (targetPage == -1) 1 else settings.gridRows

        val slot: Pair<Int, Int>? = if (targetRow != null && targetCol != null) {
            if (targetRow !in 0 until maxRows || targetCol !in 0 until maxCols) return false
            targetRow to targetCol
        } else {
            findFreeSlot(items, targetPage, maxRows, maxCols)
        }

        if (slot == null) return false

        val occupant = findOccupantAt(items, targetPage, slot.first, slot.second)
        if (occupant is HomeItem.AppShortcut && occupant.componentKey != app.componentKey) {
            items.remove(occupant)
            val suggestedTitle = suggestFolderName(listOf(occupant.packageName, app.packageName))
            items.add(
                HomeItem.Folder(
                    id = UUID.randomUUID().toString(),
                    page = targetPage,
                    row = slot.first,
                    col = slot.second,
                    title = suggestedTitle,
                    items = listOf(
                        ShortcutSlotItem(UUID.randomUUID().toString(), occupant.packageName, occupant.activityName, occupant.customLabel),
                        ShortcutSlotItem(UUID.randomUUID().toString(), app.packageName, app.activityName, app.customLabel)
                    )
                )
            )
        } else if (occupant is HomeItem.Folder) {
            if (occupant.items.any { it.componentKey == app.componentKey }) return false
            items.remove(occupant)
            items.add(
                occupant.copy(
                    items = occupant.items + ShortcutSlotItem(
                        UUID.randomUUID().toString(),
                        app.packageName,
                        app.activityName,
                        app.customLabel
                    )
                )
            )
        } else {
            if (occupant != null) return false
            items.add(
                HomeItem.AppShortcut(
                    id = UUID.randomUUID().toString(),
                    page = targetPage,
                    row = slot.first,
                    col = slot.second,
                    packageName = app.packageName,
                    activityName = app.activityName
                )
            )
        }

        commitHomeItems(items)
        return true
    }

    fun moveHomeItem(itemId: String, targetPage: Int, targetRow: Int, targetCol: Int) {
        val settings = settingsFlow.value
        if (settings.lockLayout) return
        if (targetPage < -1 || targetPage >= settings.homePageCount) return

        val items = (_liveHomeItems.value ?: homeItemsStateFlow.value).toMutableList()
        val moving = items.firstOrNull { it.id == itemId } ?: return
        val maxCols = if (targetPage == -1) settings.hotseatCount else settings.gridColumns
        val maxRows = if (targetPage == -1) 1 else settings.gridRows

        // Widgets cannot live in the 1-row Hotseat dock
        if (moving is HomeItem.WidgetCard) {
            if (targetPage == -1) return
            val spanR = moving.widgetType.spanRows.coerceAtMost(maxRows)
            val spanC = moving.widgetType.spanCols.coerceAtMost(maxCols)
            val clampedRow = targetRow.coerceIn(0, (maxRows - spanR).coerceAtLeast(0))
            val clampedCol = targetCol.coerceIn(0, (maxCols - spanC).coerceAtLeast(0))
            val otherItems = items.filter { it.id != itemId }
            val areaFree = (0 until spanR).all { dr ->
                (0 until spanC).all { dc ->
                    !isCellOccupied(otherItems, targetPage, clampedRow + dr, clampedCol + dc)
                }
            }
            if (!areaFree) return
            items.remove(moving)
            items.add(moving.copy(page = targetPage, row = clampedRow, col = clampedCol))
            commitHomeItems(items)
            return
        }

        val safeRow = targetRow.coerceIn(0, (maxRows - 1).coerceAtLeast(0))
        val safeCol = targetCol.coerceIn(0, (maxCols - 1).coerceAtLeast(0))
        val occupant = findOccupantAt(items, targetPage, safeRow, safeCol, excludeId = itemId)

        if (occupant == null) {
            items.remove(moving)
            items.add(copyWithPosition(moving, targetPage, safeRow, safeCol))
        } else if (moving is HomeItem.AppShortcut && occupant is HomeItem.AppShortcut) {
            items.remove(moving)
            items.remove(occupant)
            val suggestedTitle = suggestFolderName(listOf(occupant.packageName, moving.packageName))
            items.add(
                HomeItem.Folder(
                    id = UUID.randomUUID().toString(),
                    page = targetPage,
                    row = safeRow,
                    col = safeCol,
                    title = suggestedTitle,
                    items = listOf(
                        ShortcutSlotItem(UUID.randomUUID().toString(), occupant.packageName, occupant.activityName, occupant.customLabel),
                        ShortcutSlotItem(UUID.randomUUID().toString(), moving.packageName, moving.activityName, moving.customLabel)
                    )
                )
            )
        } else if (moving is HomeItem.AppShortcut && occupant is HomeItem.Folder) {
            items.remove(moving)
            items.remove(occupant)
            items.add(
                occupant.copy(
                    items = occupant.items + ShortcutSlotItem(
                        UUID.randomUUID().toString(),
                        moving.packageName,
                        moving.activityName,
                        moving.customLabel
                    )
                )
            )
        } else if (occupant is HomeItem.WidgetCard) {
            // Do not swap a multi-cell widget into an arbitrary 1x1 cell
            return
        } else {
            items.remove(moving)
            items.remove(occupant)
            items.add(copyWithPosition(moving, targetPage, safeRow, safeCol))
            items.add(copyWithPosition(occupant, moving.page, moving.row, moving.col))
        }

        commitHomeItems(items)
    }

    fun removeHomeItem(itemId: String) {
        if (settingsFlow.value.lockLayout) return
        val current = _liveHomeItems.value ?: homeItemsStateFlow.value
        val updated = current.filterNot { it.id == itemId }
        if (updated.size != current.size) {
            commitHomeItems(updated)
        }
    }

    fun renameFolder(folderId: String, newTitle: String) {
        val current = _liveHomeItems.value ?: homeItemsStateFlow.value
        val updated = current.map { item ->
            if (item is HomeItem.Folder && item.id == folderId) {
                item.copy(title = newTitle.trim().ifBlank { "Folder" })
            } else item
        }
        commitHomeItems(updated)
    }

    fun removeAppFromFolder(folderId: String, slotId: String) {
        if (settingsFlow.value.lockLayout) return
        val current = _liveHomeItems.value ?: homeItemsStateFlow.value
        val updated = current.mapNotNull { item ->
            if (item is HomeItem.Folder && item.id == folderId) {
                val remaining = item.items.filterNot { it.id == slotId }
                when {
                    remaining.isEmpty() -> null
                    remaining.size == 1 -> HomeItem.AppShortcut(
                        id = UUID.randomUUID().toString(),
                        page = item.page,
                        row = item.row,
                        col = item.col,
                        packageName = remaining.first().packageName,
                        activityName = remaining.first().activityName,
                        customLabel = remaining.first().customLabel
                    )
                    else -> item.copy(items = remaining)
                }
            } else item
        }
        commitHomeItems(updated)
    }

    fun addAppToFolder(folderId: String, app: AppEntry) {
        val current = _liveHomeItems.value ?: homeItemsStateFlow.value
        val updated = current.map { item ->
            if (item is HomeItem.Folder && item.id == folderId) {
                if (item.items.any { it.componentKey == app.componentKey }) {
                    item
                } else {
                    item.copy(
                        items = item.items + ShortcutSlotItem(
                            id = UUID.randomUUID().toString(),
                            packageName = app.packageName,
                            activityName = app.activityName
                        )
                    )
                }
            } else item
        }
        commitHomeItems(updated)
    }

    fun addWidgetToHome(widgetType: WidgetType, page: Int, customText: String = ""): Boolean {
        val settings = settingsFlow.value
        if (settings.lockLayout || page < 0 || page >= settings.homePageCount) return false
        val items = (_liveHomeItems.value ?: homeItemsStateFlow.value).toMutableList()
        val slot = findFreeWidgetSlot(items, page, settings.gridRows, settings.gridColumns, widgetType.spanRows, widgetType.spanCols)
            ?: return false

        items.add(
            HomeItem.WidgetCard(
                id = UUID.randomUUID().toString(),
                page = page,
                row = slot.first,
                col = slot.second,
                widgetType = widgetType,
                customText = customText
            )
        )
        commitHomeItems(items)
        return true
    }

    fun updateWidgetNote(widgetId: String, text: String) {
        val current = _liveHomeItems.value ?: homeItemsStateFlow.value
        val updated = current.map { item ->
            if (item is HomeItem.WidgetCard && item.id == widgetId) {
                item.copy(customText = text)
            } else item
        }
        commitHomeItems(updated)
    }

    fun addHomePage() {
        updateSettings { it.copy(homePageCount = (it.homePageCount + 1).coerceAtMost(6)) }
    }

    fun removeLastHomePage() {
        val currentSettings = _liveSettings.value ?: settingsFlow.value
        val currentPages = currentSettings.homePageCount
        if (currentPages <= 1) return
        val lastIdx = currentPages - 1
        val currentItems = _liveHomeItems.value ?: homeItemsStateFlow.value
        val remaining = currentItems.filterNot { it.page == lastIdx }
        val nextSettings = currentSettings.copy(homePageCount = currentPages - 1)
        _liveHomeItems.value = remaining
        _liveSettings.value = nextSettings
        viewModelScope.launch {
            homeItemsMutex.withLock {
                prefsRepo.saveHomeItems(_liveHomeItems.value ?: remaining)
            }
            settingsMutex.withLock {
                prefsRepo.saveSettings(_liveSettings.value ?: nextSettings)
            }
        }
    }

    fun resetHomeLayout() {
        viewModelScope.launch {
            homeItemsMutex.withLock {
                val defaultItems = prefsRepo.buildDefaultHomeLayout(
                    installedApps = _installedApps.value,
                    gridColumns = settingsFlow.value.gridColumns,
                    hotseatCount = settingsFlow.value.hotseatCount
                )
                _liveHomeItems.value = defaultItems
                prefsRepo.saveHomeItems(defaultItems)
            }
        }
    }

    private fun copyWithPosition(item: HomeItem, page: Int, row: Int, col: Int): HomeItem = when (item) {
        is HomeItem.AppShortcut -> item.copy(page = page, row = row, col = col)
        is HomeItem.Folder -> item.copy(page = page, row = row, col = col)
        is HomeItem.WidgetCard -> item.copy(page = page, row = row, col = col)
    }

    private fun findOccupantAt(
        items: List<HomeItem>,
        page: Int,
        row: Int,
        col: Int,
        excludeId: String? = null
    ): HomeItem? {
        for (item in items) {
            if (item.id == excludeId || item.page != page) continue
            when (item) {
                is HomeItem.WidgetCard -> {
                    val rEnd = item.row + item.widgetType.spanRows - 1
                    val cEnd = item.col + item.widgetType.spanCols - 1
                    if (row in item.row..rEnd && col in item.col..cEnd) return item
                }
                else -> {
                    if (item.row == row && item.col == col) return item
                }
            }
        }
        return null
    }

    private fun isCellOccupied(items: List<HomeItem>, page: Int, row: Int, col: Int): Boolean {
        return findOccupantAt(items, page, row, col) != null
    }

    private fun findFreeSlot(
        items: List<HomeItem>,
        page: Int,
        maxRows: Int,
        maxCols: Int
    ): Pair<Int, Int>? {
        for (r in 0 until maxRows) {
            for (c in 0 until maxCols) {
                if (!isCellOccupied(items, page, r, c)) return r to c
            }
        }
        return null
    }

    private fun findFreeWidgetSlot(
        items: List<HomeItem>,
        page: Int,
        maxRows: Int,
        maxCols: Int,
        spanRows: Int,
        spanCols: Int
    ): Pair<Int, Int>? {
        for (r in 0..(maxRows - spanRows).coerceAtLeast(0)) {
            for (c in 0..(maxCols - spanCols).coerceAtLeast(0)) {
                var free = true
                for (dr in 0 until spanRows) {
                    for (dc in 0 until spanCols) {
                        if (isCellOccupied(items, page, r + dr, c + dc)) {
                            free = false
                            break
                        }
                    }
                    if (!free) break
                }
                if (free) return r to c
            }
        }
        return null
    }

    private fun suggestFolderName(packageNames: List<String>): String {
        val joined = packageNames.joinToString(" ").lowercase()
        return when {
            listOf("google", "gmail", "drive", "docs", "maps", "chrome", "photos").count { joined.contains(it) } >= 2 -> "Google"
            listOf("whatsapp", "instagram", "telegram", "snapchat", "discord", "facebook", "twitter", "x.", "reddit", "messenger", "messages", "dialer", "phone").any { joined.contains(it) } -> "Social"
            listOf("spotify", "youtube", "music", "netflix", "video", "gallery", "camera", "vlc", "podcast").any { joined.contains(it) } -> "Media"
            listOf("game", "play", "chess", "pubg", "roblox", "minecraft").any { joined.contains(it) } -> "Games"
            listOf("calc", "clock", "calendar", "notes", "keep", "files", "settings", "browser").any { joined.contains(it) } -> "Tools"
            else -> "Folder"
        }
    }
}
