package eu.kanade.tachiyomi.ui.home

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.util.fastFilter
import androidx.compose.ui.util.fastForEach
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import cafe.adriel.voyager.navigator.tab.LocalTabNavigator
import cafe.adriel.voyager.navigator.tab.TabNavigator
import eu.kanade.core.preference.asState
import eu.kanade.domain.source.service.SourcePreferences
import eu.kanade.domain.ui.UiPreferences
import eu.kanade.presentation.kodi.KodiBookmarksScreen
import eu.kanade.presentation.kodi.KodiDownloadScreen
import eu.kanade.presentation.kodi.KodiExtensionsScreen
import eu.kanade.presentation.kodi.KodiHistoryScreen
import eu.kanade.presentation.kodi.KodiHome
import eu.kanade.presentation.kodi.KodiMenuAction
import eu.kanade.presentation.kodi.KodiMenuEntry
import eu.kanade.presentation.kodi.KodiMigrateScreen
import eu.kanade.presentation.kodi.KodiMissingSourcesScreen
import eu.kanade.presentation.kodi.KodiNav
import eu.kanade.presentation.kodi.KodiPoster
import eu.kanade.presentation.kodi.KodiSourcesScreen
import eu.kanade.presentation.kodi.KodiUpdatesScreen
import eu.kanade.presentation.kodi.KomikSettingsScreen
import eu.kanade.presentation.kodi.SystemSettingsScreen
import eu.kanade.presentation.util.Screen
import eu.kanade.presentation.util.isTabletUi
import eu.kanade.tachiyomi.ui.browse.BrowseTab
import eu.kanade.tachiyomi.data.library.LibraryUpdateJob
import eu.kanade.tachiyomi.ui.download.DownloadQueueScreen
import eu.kanade.tachiyomi.ui.history.HistoryTab
import eu.kanade.tachiyomi.ui.library.LibraryTab
import eu.kanade.tachiyomi.ui.libraryUpdateError.LibraryUpdateErrorScreen
import eu.kanade.tachiyomi.ui.manga.MangaScreen
import eu.kanade.tachiyomi.ui.more.MoreTab
import eu.kanade.tachiyomi.ui.updates.UpdatesTab
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import soup.compose.material.motion.animation.materialFadeThroughIn
import soup.compose.material.motion.animation.materialFadeThroughOut
import tachiyomi.domain.library.service.LibraryPreferences
import tachiyomi.domain.manga.interactor.GetLibraryManga
import tachiyomi.domain.manga.model.MangaCover
import tachiyomi.i18n.kmk.KMR
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.components.material.NavigationBar
import tachiyomi.presentation.core.components.material.NavigationRail
import tachiyomi.presentation.core.components.material.Scaffold
import tachiyomi.presentation.core.i18n.pluralStringResource
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.util.collectAsState
import uy.kohesive.injekt.Injekt
import uy.kohesive.injekt.api.get

object HomeScreen : Screen() {
    @Suppress("unused")
    private fun readResolve(): Any = HomeScreen

    private val librarySearchEvent = Channel<String>()
    private val openTabEvent = Channel<Tab>()
    private val showBottomNavEvent = Channel<Boolean>()

    @Suppress("ConstPropertyName")
    private const val TabFadeDuration = 200

    @Suppress("ConstPropertyName")
    private const val TabNavigatorKey = "HomeTabs"

    private val TABS = listOf(
        LibraryTab,
        UpdatesTab,
        HistoryTab,
        BrowseTab,
        MoreTab,
    )

    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow

        // SY -->
        val scope = rememberCoroutineScope()
        val alwaysShowLabel by remember {
            Injekt.get<UiPreferences>().bottomBarLabels().asState(scope)
        }
        // SY <--

        TabNavigator(
            tab = LibraryTab,
            key = TabNavigatorKey,
        ) { tabNavigator ->
            // KMK -->
            val kodiPref = remember { Injekt.get<UiPreferences>().kodiLayout() }
            val kodiUi by kodiPref.collectAsState()
            var kodiHome by rememberSaveable { mutableStateOf(true) }

            // Registered before the content so screens opened below (e.g. a library group) get
            // priority over this handler.
            BackHandler(enabled = kodiUi && !kodiHome) { kodiHome = true }
            // KMK <--

            // Provide usable navigator to content screen
            CompositionLocalProvider(LocalNavigator provides navigator) {
                Scaffold(
                    startBar = {
                        if (isTabletUi() /* KMK --> */ && !kodiUi /* KMK <-- */) {
                            NavigationRail {
                                TABS
                                    // SY -->
                                    .fastFilter { it.isEnabled() }
                                    // SY <--
                                    .fastForEach {
                                        NavigationRailItem(it/* SY --> */, alwaysShowLabel/* SY <-- */)
                                    }
                            }
                        }
                    },
                    bottomBar = {
                        if (!isTabletUi() /* KMK --> */ && !kodiUi /* KMK <-- */) {
                            val bottomNavVisible by produceState(initialValue = true) {
                                showBottomNavEvent.receiveAsFlow().collectLatest { value = it }
                            }
                            AnimatedVisibility(
                                visible = bottomNavVisible,
                                enter = expandVertically(),
                                exit = shrinkVertically(),
                            ) {
                                NavigationBar {
                                    TABS
                                        // SY -->
                                        .fastFilter { it.isEnabled() }
                                        // SY <--
                                        .fastForEach {
                                            NavigationBarItem(it/* SY --> */, alwaysShowLabel/* SY <-- */)
                                        }
                                }
                            }
                        }
                    },
                    contentWindowInsets = WindowInsets(0),
                ) { contentPadding ->
                    Box(
                        modifier = Modifier
                            .padding(contentPadding)
                            .consumeWindowInsets(contentPadding),
                    ) {
                        // KMK -->
                        if (kodiUi && kodiHome) {
                            KodiHomeContent(
                                onOpenTab = { tab ->
                                    tabNavigator.current = tab
                                    kodiHome = false
                                },
                            )
                        } else
                        // KMK <--
                        AnimatedContent(
                            targetState = tabNavigator.current,
                            transitionSpec = {
                                materialFadeThroughIn(initialScale = 1f, durationMillis = TabFadeDuration) togetherWith
                                    materialFadeThroughOut(durationMillis = TabFadeDuration)
                            },
                            label = "tabContent",
                            contentKey = { it.key },
                        ) {
                            tabNavigator.saveableState(key = "currentTab", it) {
                                it.Content()
                            }
                        }
                    }
                }
            }

            val goToLibraryTab = { tabNavigator.current = LibraryTab }

            BackHandler(enabled = /* KMK --> */ !kodiUi && /* KMK <-- */ tabNavigator.current != LibraryTab, onBack = goToLibraryTab)

            LaunchedEffect(Unit) {
                launch {
                    librarySearchEvent.receiveAsFlow().collectLatest {
                        // KMK -->
                        kodiHome = false
                        // KMK <--
                        goToLibraryTab()
                        LibraryTab.search(it)
                    }
                }
                launch {
                    openTabEvent.receiveAsFlow().collectLatest {
                        // KMK -->
                        kodiHome = false
                        // KMK <--
                        tabNavigator.current = when (it) {
                            is Tab.Library -> LibraryTab
                            Tab.Updates -> UpdatesTab
                            Tab.History -> HistoryTab
                            is Tab.Browse -> {
                                if (it.toExtensions) {
                                    BrowseTab.showExtension()
                                }
                                BrowseTab
                            }
                            is Tab.More -> MoreTab
                        }

                        if (it is Tab.Library && it.mangaIdToOpen != null) {
                            navigator.push(MangaScreen(it.mangaIdToOpen))
                        }
                        if (it is Tab.More) {
                            if (it.toDownloads) {
                                navigator.push(DownloadQueueScreen)
                                // KMK -->
                            } else if (it.toLibraryUpdateErrors) {
                                navigator.push(LibraryUpdateErrorScreen())
                                // KMK <--
                            }
                        }
                    }
                }
            }
        }
    }

    // KMK -->
    @Composable
    private fun KodiHomeContent(onOpenTab: (eu.kanade.presentation.util.Tab) -> Unit) {
        val navigator = LocalNavigator.currentOrThrow
        val scope = rememberCoroutineScope()
        val context = LocalContext.current
        val vrPref = remember { Injekt.get<UiPreferences>().vrMode() }
        val vrEnabled by vrPref.collectAsState()

        val posters by produceState(initialValue = emptyList<KodiPoster>()) {
            value = runCatching {
                Injekt.get<GetLibraryManga>().await()
                    // Newest updated manga first (left)
                    .sortedByDescending { it.latestUpload }
                    .take(14)
                    .map {
                        KodiPoster(
                            mangaId = it.manga.id,
                            cover = MangaCover(
                                mangaId = it.manga.id,
                                sourceId = it.manga.source,
                                isMangaFavorite = it.manga.favorite,
                                ogUrl = it.manga.thumbnailUrl,
                                lastModified = it.manga.coverLastModified,
                            ),
                        )
                    }
            }.getOrDefault(emptyList())
        }

        val groups by produceState(initialValue = emptyList<tachiyomi.domain.category.model.Category>()) {
            Injekt.get<tachiyomi.domain.category.interactor.GetCategories>().subscribe().collect { list ->
                value = list.filter { !it.isSystemCategory && !it.hidden }
            }
        }

        // KMK -->
        // Library manga that are in no group (left over from deleted groups): offered for removal.
        val ungrouped by produceState(initialValue = emptyList<Long>()) {
            Injekt.get<tachiyomi.domain.manga.interactor.GetLibraryManga>().subscribe().collect { list ->
                value = list.filter { lm -> lm.categories.all { it == 0L } }.map { it.manga.id }
            }
        }
        var confirmRemoveUngrouped by remember { mutableStateOf(false) }
        if (confirmRemoveUngrouped) {
            eu.kanade.presentation.kodi.KodiAlertDialog(
                onDismissRequest = { confirmRemoveUngrouped = false },
                title = { Text(stringResource(KMR.strings.kodi_remove_ungrouped, ungrouped.size)) },
                text = { Text(stringResource(KMR.strings.kodi_remove_ungrouped_confirm)) },
                confirmButton = {
                    androidx.compose.material3.TextButton(
                        onClick = {
                            confirmRemoveUngrouped = false
                            val ids = ungrouped
                            scope.launch {
                                Injekt.get<tachiyomi.domain.manga.repository.MangaRepository>().updateAll(
                                    ids.map { tachiyomi.domain.manga.model.MangaUpdate(id = it, favorite = false) },
                                )
                            }
                        },
                    ) { Text(stringResource(MR.strings.action_remove)) }
                },
                dismissButton = {
                    androidx.compose.material3.TextButton(onClick = { confirmRemoveUngrouped = false }) {
                        Text(stringResource(MR.strings.action_cancel))
                    }
                },
            )
        }
        // KMK <--

        // Menu button (Y) on a library group: rename / delete / create group.
        var groupMenu by remember { mutableStateOf<tachiyomi.domain.category.model.Category?>(null) }
        var groupMenuOpen by remember { mutableStateOf(false) }

        // KMK -->
        // Order: History (left), Latest, Library (middle), Browse, Elenaku.
        val menu = listOf(
            KodiMenuEntry(
                title = HistoryTab.options.title,
                actions = listOf(
                    KodiMenuAction(HistoryTab.options.title) { navigator.push(KodiHistoryScreen) },
                ),
            ),
            // KMK <--
            KodiMenuEntry(
                title = stringResource(KMR.strings.kodi_menu_latest),
                actions = listOf(
                    KodiMenuAction(stringResource(KMR.strings.latest_updates)) {
                        navigator.push(KodiUpdatesScreen)
                    },
                    KodiMenuAction(stringResource(KMR.strings.latest_bookmarks)) {
                        navigator.push(KodiBookmarksScreen)
                    },
                    KodiMenuAction(stringResource(KMR.strings.latest_download)) {
                        navigator.push(KodiDownloadScreen)
                    },
                ),
            ),
            KodiMenuEntry(
                title = LibraryTab.options.title,
                // KMK -->
                // Only real groups: there is no "Library" default list any more.
                actions = groups.map { group ->
                    KodiMenuAction(
                        group.name,
                        onMenu = {
                            groupMenu = group
                            groupMenuOpen = true
                        },
                    ) {
                        KodiNav.pendingCategoryId = group.id
                        onOpenTab(LibraryTab)
                    }
                } + listOfNotNull(
                    if (ungrouped.isNotEmpty()) {
                        KodiMenuAction(stringResource(KMR.strings.kodi_remove_ungrouped, ungrouped.size)) {
                            confirmRemoveUngrouped = true
                        }
                    } else {
                        null
                    },
                ) + KodiMenuAction(eu.kanade.presentation.kodi.createGroupLabel()) {
                    // Create group button: always last in the Library list (the only way when there are no groups).
                    groupMenu = null
                    groupMenuOpen = true
                },
                // KMK <--
            ),
            KodiMenuEntry(
                title = BrowseTab.options.title,
                actions = listOf(
                    KodiMenuAction(stringResource(MR.strings.label_sources)) { navigator.push(KodiSourcesScreen) },
                    KodiMenuAction(stringResource(MR.strings.label_extensions)) {
                        navigator.push(KodiExtensionsScreen)
                    },
                    KodiMenuAction(stringResource(MR.strings.label_migration)) { navigator.push(KodiMigrateScreen) },
                    KodiMenuAction(stringResource(KMR.strings.kodi_menu_browse_missing)) {
                        navigator.push(KodiMissingSourcesScreen)
                    },
                    KodiMenuAction(stringResource(KMR.strings.kodi_menu_browse_blank)) {
                        navigator.push(eu.kanade.presentation.kodi.KodiBlankSourcesScreen)
                    },
                ),
            ),
            KodiMenuEntry(
                title = stringResource(KMR.strings.kodi_menu_elenaku),
                actions = listOf(
                    KodiMenuAction(
                        stringResource(if (vrEnabled) KMR.strings.vr_mode_on else KMR.strings.vr_mode_off),
                    ) { scope.launch { vrPref.set(!vrEnabled) } },
                    KodiMenuAction(stringResource(KMR.strings.komik_settings)) {
                        navigator.push(KomikSettingsScreen)
                    },
                    KodiMenuAction(stringResource(KMR.strings.system_settings)) {
                        navigator.push(SystemSettingsScreen)
                    },
                ),
            ),
        )

        eu.kanade.presentation.kodi.KodiMenuHost(
            active = groupMenuOpen,
            overlay = {
                eu.kanade.presentation.kodi.KodiGroupMenu(
                    group = groupMenu,
                    groups = groups,
                    onDismiss = { groupMenuOpen = false },
                )
            },
        ) {
            KodiHome(
                menu = menu,
                posters = posters,
                onClickPoster = { navigator.push(MangaScreen(it)) },
                updateLabel = stringResource(MR.strings.action_update_library),
                onUpdateAll = { LibraryUpdateJob.startNow(context) },
            )
        }
    }
    // KMK <--

    @Composable
    private fun RowScope.NavigationBarItem(
        tab: eu.kanade.presentation.util.Tab,
        // SY -->
        alwaysShowLabel: Boolean,
        // SY <--
    ) {
        val tabNavigator = LocalTabNavigator.current
        val navigator = LocalNavigator.currentOrThrow
        val scope = rememberCoroutineScope()
        val selected = tabNavigator.current::class == tab::class
        NavigationBarItem(
            selected = selected,
            onClick = {
                if (!selected) {
                    tabNavigator.current = tab
                } else {
                    scope.launch { tab.onReselect(navigator) }
                }
            },
            icon = { NavigationIconItem(tab) },
            label = {
                Text(
                    text = tab.options.title,
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            },
            alwaysShowLabel = /* SY --> */alwaysShowLabel, /* SY <-- */
        )
    }

    @Composable
    fun NavigationRailItem(
        tab: eu.kanade.presentation.util.Tab,
        // SY -->
        alwaysShowLabel: Boolean,
        // SY <--
    ) {
        val tabNavigator = LocalTabNavigator.current
        val navigator = LocalNavigator.currentOrThrow
        val scope = rememberCoroutineScope()
        val selected = tabNavigator.current::class == tab::class
        NavigationRailItem(
            selected = selected,
            onClick = {
                if (!selected) {
                    tabNavigator.current = tab
                } else {
                    scope.launch { tab.onReselect(navigator) }
                }
            },
            icon = { NavigationIconItem(tab) },
            label = {
                Text(
                    text = tab.options.title,
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            },
            alwaysShowLabel = /* SY --> */alwaysShowLabel, /* SY <-- */
        )
    }

    @Composable
    private fun NavigationIconItem(tab: eu.kanade.presentation.util.Tab) {
        BadgedBox(
            badge = {
                when {
                    tab is UpdatesTab -> {
                        val count by produceState(initialValue = 0) {
                            val pref = Injekt.get<LibraryPreferences>()
                            combine(
                                pref.newShowUpdatesCount().changes(),
                                pref.newUpdatesCount().changes(),
                            ) { show, count -> if (show) count else 0 }
                                .collectLatest { value = it }
                        }
                        if (count > 0) {
                            Badge {
                                val desc = pluralStringResource(
                                    MR.plurals.notification_chapters_generic,
                                    count = count,
                                    count,
                                )
                                Text(
                                    text = count.toString(),
                                    modifier = Modifier.semantics { contentDescription = desc },
                                )
                            }
                        }
                    }
                    BrowseTab::class.isInstance(tab) -> {
                        val count by produceState(initialValue = 0) {
                            Injekt.get<SourcePreferences>().extensionUpdatesCount().changes()
                                .collectLatest { value = it }
                        }
                        if (count > 0) {
                            Badge {
                                val desc = pluralStringResource(
                                    MR.plurals.update_check_notification_ext_updates,
                                    count = count,
                                    count,
                                )
                                Text(
                                    text = count.toString(),
                                    modifier = Modifier.semantics { contentDescription = desc },
                                )
                            }
                        }
                    }
                }
            },
        ) {
            Icon(
                painter = tab.options.icon!!,
                contentDescription = tab.options.title,
            )
        }
    }

    suspend fun search(query: String) {
        librarySearchEvent.send(query)
    }

    suspend fun openTab(tab: Tab) {
        openTabEvent.send(tab)
    }

    suspend fun showBottomNav(show: Boolean) {
        showBottomNavEvent.send(show)
    }

    sealed interface Tab {
        data class Library(val mangaIdToOpen: Long? = null) : Tab
        data object Updates : Tab
        data object History : Tab
        data class Browse(val toExtensions: Boolean = false) : Tab
        data class More(
            val toDownloads: Boolean,
            // KMK -->
            val toLibraryUpdateErrors: Boolean = false,
            // KMK <--
        ) : Tab
    }
}
