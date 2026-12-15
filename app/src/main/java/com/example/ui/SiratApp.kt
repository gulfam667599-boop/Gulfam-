package com.example.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.core.AppLanguage
import com.example.core.SiratCopy
import com.example.core.SiratLocalization
import com.example.core.authStateFlow
import com.example.data.local.AuthenticIslamicCatalog
import com.example.data.local.LocalBookmarkRecord
import com.example.data.local.LocalPreferencesStore
import com.example.data.local.LocalSettings
import com.example.data.model.ThemePreference
import com.example.data.repository.HijriCalendarHelper
import com.example.data.repository.PrayerTimeCalculator
import com.example.data.repository.UserCloudRepository
import com.example.ui.components.LanguageSelectionDialog
import com.example.ui.components.SiratSplashOverlay
import com.example.ui.components.SiratTopBar
import com.example.ui.screens.AccountScreen
import com.example.ui.screens.AiGuideScreen
import com.example.ui.screens.DailyDuasScreen
import com.example.ui.screens.DigitalTasbeehScreen
import com.example.ui.screens.EducationListScreen
import com.example.ui.screens.HadithLibraryScreen
import com.example.ui.screens.HijriCalendarScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.IslamicShoppingScreen
import com.example.ui.screens.IslamicVideosScreen
import com.example.ui.screens.NearbyMosquesScreen
import com.example.ui.screens.PrayerTimesScreen
import com.example.ui.screens.QiblaCompassScreen
import com.example.ui.screens.QuranListScreen
import com.example.ui.screens.QuranReaderScreen
import com.example.ui.screens.ZakatCalculatorScreen
import com.example.ui.theme.SiratTheme
import com.example.ui.viewmodel.AiGuideViewModel
import com.example.ui.viewmodel.AppSettingsViewModel
import com.example.ui.viewmodel.CloudSyncViewModel
import com.example.ui.viewmodel.CloudUiState
import com.example.ui.viewmodel.HadithViewModel
import com.example.ui.viewmodel.QiblaSensorViewModel
import com.example.ui.viewmodel.QuranViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.delay

private data class BottomNavTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

@Composable
fun SiratAppRoot() {
    val settingsVm: AppSettingsViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                AppSettingsViewModel(LocalPreferencesStore(app))
            }
        }
    )

    val localSettings by settingsVm.localSettings.collectAsStateWithLifecycle()
    val systemDark = isSystemInDarkTheme()
    val useDarkTheme = when (localSettings.themePreference) {
        ThemePreference.SYSTEM -> systemDark
        ThemePreference.LIGHT -> false
        ThemePreference.DARK -> true
    }

    var showSplash by rememberSaveable { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        delay(1100L)
        showSplash = false
    }

    val currentUser by Firebase.auth.authStateFlow()
        .collectAsStateWithLifecycle(initialValue = Firebase.auth.currentUser)

    val language = localSettings.language
    val layoutDirection = if (language.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr

    SiratTheme(darkTheme = useDarkTheme, language = language) {
        CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
            Box(modifier = Modifier.fillMaxSize()) {
                val signedInUser = currentUser
                if (signedInUser != null) {
                    key(signedInUser.uid) {
                        val cloudVm: CloudSyncViewModel = viewModel(
                            key = signedInUser.uid,
                            factory = viewModelFactory {
                                initializer {
                                    val app = checkNotNull(this[APPLICATION_KEY])
                                    val dbId = app.getString(com.example.R.string.firestore_database_id)
                                    val db = FirebaseFirestore.getInstance(dbId)
                                    CloudSyncViewModel(
                                        repository = UserCloudRepository(db),
                                        localStore = LocalPreferencesStore(app),
                                        currentUserId = signedInUser.uid,
                                        initialDisplayName = signedInUser.displayName ?: "SIRAT User"
                                    )
                                }
                            }
                        )
                        val cloudBookmarksState by cloudVm.bookmarksState.collectAsStateWithLifecycle()
                        val cloudError by cloudVm.statusMessage.collectAsStateWithLifecycle()

                        val syncedBookmarks = when (val st = cloudBookmarksState) {
                            is CloudUiState.Success -> st.data.map { bm ->
                                LocalBookmarkRecord(
                                    id = bm.id,
                                    type = bm.type,
                                    title = bm.title,
                                    subtitle = bm.subtitle,
                                    arabicText = bm.arabicText,
                                    translationText = bm.translationText,
                                    reference = bm.reference,
                                    surahNumber = bm.surahNumber,
                                    ayahNumber = bm.ayahNumber
                                )
                            }
                            else -> localSettings.localBookmarks
                        }
                        val cloudErrorMsg = (cloudBookmarksState as? CloudUiState.Error)?.message ?: cloudError

                        SiratMainScaffold(
                            localSettings = localSettings,
                            currentUser = signedInUser,
                            bookmarks = syncedBookmarks,
                            cloudErrorMessage = cloudErrorMsg,
                            onSetLanguage = {
                                settingsVm.setLanguage(it)
                                cloudVm.syncPreferencesFromLocal()
                            },
                            onSetTheme = { settingsVm.setThemePreference(it) },
                            onSetCalculationMethod = {
                                settingsVm.setCalculationMethod(it)
                                cloudVm.syncPreferencesFromLocal()
                            },
                            onSetAsr = {
                                settingsVm.setAsrJuristic(it)
                                cloudVm.syncPreferencesFromLocal()
                            },
                            onSetArabicFontSize = {
                                settingsVm.setArabicFontSize(it)
                                cloudVm.syncPreferencesFromLocal()
                            },
                            onMarkReadingProgress = { s, a -> cloudVm.syncReadingProgress(s, a) },
                            onUpdateTasbeehTotal = {
                                settingsVm.setTasbeehTotal(it)
                                cloudVm.syncPreferencesFromLocal()
                            },
                            onSetAnalyticsOptOut = {
                                settingsVm.setAnalyticsOptOut(it)
                                cloudVm.syncPreferencesFromLocal()
                            },
                            onSetPrayerNotifications = {
                                settingsVm.setPrayerNotificationsEnabled(it)
                                cloudVm.syncPreferencesFromLocal()
                            },
                            onSetLocation = { name, lat, lng, tz -> settingsVm.setLocation(name, lat, lng, tz) },
                            onToggleBookmark = { record, currentlySaved ->
                                settingsVm.toggleLocalBookmark(record)
                                cloudVm.toggleCloudBookmark(record, currentlySaved)
                            },
                            onDeleteCloudAccountData = { cloudVm.deleteAccountData() }
                        )
                    }
                } else {
                    SiratMainScaffold(
                        localSettings = localSettings,
                        currentUser = null,
                        bookmarks = localSettings.localBookmarks,
                        cloudErrorMessage = null,
                        onSetLanguage = { settingsVm.setLanguage(it) },
                        onSetTheme = { settingsVm.setThemePreference(it) },
                        onSetCalculationMethod = { settingsVm.setCalculationMethod(it) },
                        onSetAsr = { settingsVm.setAsrJuristic(it) },
                        onSetArabicFontSize = { settingsVm.setArabicFontSize(it) },
                        onMarkReadingProgress = { s, a -> settingsVm.setReadingProgress(s, a) },
                        onUpdateTasbeehTotal = { settingsVm.setTasbeehTotal(it) },
                        onSetAnalyticsOptOut = { settingsVm.setAnalyticsOptOut(it) },
                        onSetPrayerNotifications = { settingsVm.setPrayerNotificationsEnabled(it) },
                        onSetLocation = { name, lat, lng, tz -> settingsVm.setLocation(name, lat, lng, tz) },
                        onToggleBookmark = { record, _ -> settingsVm.toggleLocalBookmark(record) },
                        onDeleteCloudAccountData = { Result.success(Unit) }
                    )
                }

                SiratSplashOverlay(visible = showSplash)
            }
        }
    }
}

@Composable
private fun SiratMainScaffold(
    localSettings: LocalSettings,
    currentUser: FirebaseUser?,
    bookmarks: List<LocalBookmarkRecord>,
    cloudErrorMessage: String?,
    onSetLanguage: (AppLanguage) -> Unit,
    onSetTheme: (ThemePreference) -> Unit,
    onSetCalculationMethod: (com.example.data.model.CalculationMethod) -> Unit,
    onSetAsr: (com.example.data.model.AsrJuristic) -> Unit,
    onSetArabicFontSize: (Int) -> Unit,
    onMarkReadingProgress: (Int, Int) -> Unit,
    onUpdateTasbeehTotal: (Int) -> Unit,
    onSetAnalyticsOptOut: (Boolean) -> Unit,
    onSetPrayerNotifications: (Boolean) -> Unit,
    onSetLocation: (String, Double, Double, String) -> Unit,
    onToggleBookmark: (LocalBookmarkRecord, Boolean) -> Unit,
    onDeleteCloudAccountData: suspend () -> Result<Unit>
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: "home"
    var showLanguageDialog by remember { mutableStateOf(false) }

    val aiGuideVm: AiGuideViewModel = viewModel()
    val quranVm: QuranViewModel = viewModel()
    val hadithVm: HadithViewModel = viewModel()
    val qiblaVm: QiblaSensorViewModel = viewModel()

    val copy: SiratCopy = remember(localSettings.language) {
        SiratLocalization.copyFor(localSettings.language)
    }

    val prayerTimes = remember(
        localSettings.latitude,
        localSettings.longitude,
        localSettings.timeZoneId,
        localSettings.calculationMethod,
        localSettings.asrJuristic,
        copy
    ) {
        PrayerTimeCalculator.calculatePrayerTimes(
            latitude = localSettings.latitude,
            longitude = localSettings.longitude,
            timeZoneId = localSettings.timeZoneId,
            method = localSettings.calculationMethod,
            asrJuristic = localSettings.asrJuristic,
            copy = copy
        )
    }
    val nextPrayer = prayerTimes.firstOrNull { it.isNext }
    val hijriDate = remember { HijriCalendarHelper.currentHijriDate(0) }
    val savedBookmarkIds = remember(bookmarks) { bookmarks.map { it.id }.toSet() }

    val primaryTabs = remember(copy) {
        listOf(
            BottomNavTab("home", copy.navHome, Icons.Filled.Home, Icons.Outlined.Home),
            BottomNavTab("quran_list", copy.navQuran, Icons.Filled.MenuBook, Icons.Outlined.MenuBook),
            BottomNavTab("ai_guide", copy.navAiGuide, Icons.Filled.AutoAwesome, Icons.Outlined.AutoAwesome),
            BottomNavTab("prayer_times", copy.navPrayer, Icons.Filled.AccessTime, Icons.Outlined.AccessTime),
            BottomNavTab("account", copy.navAccount, Icons.Filled.Person, Icons.Outlined.Person)
        )
    }

    val primaryRoutes = remember { setOf("home", "quran_list", "ai_guide", "prayer_times", "account") }
    val showTopBar = currentRoute != "home"
    val showBottomOrRail = currentRoute in primaryRoutes

    val topBarTitle = when {
        currentRoute.startsWith("quran_reader") -> copy.cardQuran
        currentRoute == "quran_list" -> copy.cardQuran
        currentRoute == "ai_guide" -> copy.cardAiGuide
        currentRoute == "prayer_times" -> copy.cardPrayer
        currentRoute == "hijri_calendar" -> copy.cardHijri
        currentRoute == "qibla" -> copy.cardQibla
        currentRoute == "hadith" -> copy.cardHadith
        currentRoute == "duas" -> copy.cardDuas
        currentRoute == "tasbeeh" -> copy.cardTasbeeh
        currentRoute == "zakat" -> copy.cardZakat
        currentRoute == "education" -> copy.cardEducation
        currentRoute == "hajj_umrah" -> copy.cardHajj
        currentRoute == "shopping" -> copy.cardShopping
        currentRoute == "videos" -> copy.cardVideos
        currentRoute == "nearby_mosques" -> copy.cardMosques
        currentRoute == "account" -> copy.navAccount
        else -> copy.appTitle
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWide = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            topBar = {
                if (showTopBar) {
                    SiratTopBar(
                        title = topBarTitle,
                        subtitle = if (currentRoute == "prayer_times") localSettings.cityName else null,
                        onBack = if (currentRoute !in primaryRoutes) {
                            { navController.popBackStack() }
                        } else null,
                        currentLanguage = localSettings.language,
                        onOpenLanguageSelector = { showLanguageDialog = true }
                    )
                }
            },
            bottomBar = {
                if (showBottomOrRail && !isWide) {
                    Column {
                        HorizontalDivider(
                            thickness = 1.dp,
                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)
                        )
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 4.dp,
                            windowInsets = WindowInsets.navigationBars
                        ) {
                            primaryTabs.forEach { tab ->
                                val selected = currentRoute == tab.route
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = {
                                        navController.navigate(tab.route) {
                                            popUpTo(navController.graph.findStartDestination().id) {
                                                saveState = true
                                            }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = tab.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            maxLines = 1
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    modifier = Modifier.testTag("nav_tab_${tab.route}")
                                )
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (showBottomOrRail && isWide) {
                    NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
                        primaryTabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = {
                                    navController.navigate(tab.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = {
                                    Text(
                                        text = tab.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1
                                    )
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                        }
                    }
                }

                Box(
                    contentAlignment = androidx.compose.ui.Alignment.TopCenter,
                    modifier = Modifier.weight(1f).fillMaxSize()
                ) {
                    NavHost(
                        navController = navController,
                        startDestination = "home",
                        modifier = Modifier
                            .widthIn(max = 960.dp)
                            .fillMaxSize()
                    ) {
                    composable("home") {
                        HomeScreen(
                            copy = copy,
                            language = localSettings.language,
                            cityName = localSettings.cityName,
                            nextPrayer = nextPrayer,
                            hijriDate = hijriDate,
                            isSignedIn = currentUser != null,
                            userDisplayName = currentUser?.displayName,
                            onOpenLanguageSelector = { showLanguageDialog = true },
                            onNavigate = { route -> navController.navigate(route) }
                        )
                    }
                    composable("ai_guide") {
                        AiGuideScreen(viewModel = aiGuideVm, language = localSettings.language)
                    }
                    composable("quran_list") {
                        QuranListScreen(
                            viewModel = quranVm,
                            copy = copy,
                            lastSurahNumber = localSettings.lastSurahNumber,
                            lastAyahNumber = localSettings.lastAyahNumber,
                            onOpenSurah = { surahNum ->
                                navController.navigate("quran_reader/$surahNum")
                            }
                        )
                    }
                    composable(
                        route = "quran_reader/{surahNumber}",
                        arguments = listOf(navArgument("surahNumber") { type = NavType.IntType })
                    ) { entry ->
                        val surahNum = entry.arguments?.getInt("surahNumber") ?: 1
                        QuranReaderScreen(
                            surahNumber = surahNum,
                            viewModel = quranVm,
                            language = localSettings.language,
                            arabicFontSizeSp = localSettings.arabicFontSizeSp,
                            savedBookmarkIds = savedBookmarkIds,
                            onArabicFontSizeChange = onSetArabicFontSize,
                            onMarkProgress = onMarkReadingProgress,
                            onToggleBookmark = onToggleBookmark
                        )
                    }
                    composable("hadith") {
                        HadithLibraryScreen(
                            viewModel = hadithVm,
                            savedBookmarkIds = savedBookmarkIds,
                            onToggleBookmark = onToggleBookmark
                        )
                    }
                    composable("duas") {
                        DailyDuasScreen(
                            savedBookmarkIds = savedBookmarkIds,
                            onToggleBookmark = onToggleBookmark
                        )
                    }
                    composable("prayer_times") {
                        PrayerTimesScreen(
                            copy = copy,
                            cityName = localSettings.cityName,
                            latitude = localSettings.latitude,
                            longitude = localSettings.longitude,
                            timeZoneId = localSettings.timeZoneId,
                            calculationMethod = localSettings.calculationMethod,
                            asrJuristic = localSettings.asrJuristic,
                            notificationsEnabled = localSettings.prayerNotificationsEnabled,
                            prayerTimes = prayerTimes,
                            onSelectLocation = onSetLocation,
                            onSelectMethod = onSetCalculationMethod,
                            onSelectAsr = onSetAsr,
                            onToggleNotifications = onSetPrayerNotifications
                        )
                    }
                    composable("hijri_calendar") {
                        HijriCalendarScreen()
                    }
                    composable("qibla") {
                        QiblaCompassScreen(
                            viewModel = qiblaVm,
                            cityName = localSettings.cityName,
                            latitude = localSettings.latitude,
                            longitude = localSettings.longitude
                        )
                    }
                    composable("tasbeeh") {
                        DigitalTasbeehScreen(
                            totalCount = localSettings.tasbeehTotalCount,
                            onUpdateTotalCount = onUpdateTasbeehTotal
                        )
                    }
                    composable("zakat") {
                        ZakatCalculatorScreen()
                    }
                    composable("education") {
                        EducationListScreen(topics = AuthenticIslamicCatalog.educationTopics)
                    }
                    composable("hajj_umrah") {
                        EducationListScreen(
                            topics = AuthenticIslamicCatalog.hajjSteps,
                            showKaabaBanner = true
                        )
                    }
                    composable("shopping") {
                        IslamicShoppingScreen()
                    }
                    composable("videos") {
                        IslamicVideosScreen()
                    }
                    composable("nearby_mosques") {
                        NearbyMosquesScreen(
                            cityName = localSettings.cityName,
                            latitude = localSettings.latitude,
                            longitude = localSettings.longitude
                        )
                    }
                    composable("account") {
                        AccountScreen(
                            currentUser = currentUser,
                            currentLanguage = localSettings.language,
                            themePreference = localSettings.themePreference,
                            lastSurahNumber = localSettings.lastSurahNumber,
                            lastAyahNumber = localSettings.lastAyahNumber,
                            analyticsOptOut = localSettings.analyticsOptOut,
                            bookmarks = bookmarks,
                            cloudErrorMessage = cloudErrorMessage,
                            onOpenLanguageSelector = { showLanguageDialog = true },
                            onSelectTheme = onSetTheme,
                            onToggleAnalyticsOptOut = onSetAnalyticsOptOut,
                            onOpenSurah = { surahNum ->
                                navController.navigate("quran_reader/$surahNum")
                            },
                            onRemoveBookmark = { bm -> onToggleBookmark(bm, true) },
                            onDeleteCloudAccountData = onDeleteCloudAccountData,
                            onAuthChanged = {}
                        )
                    }
                    }
                }
            }
        }
    }

    if (showLanguageDialog) {
        LanguageSelectionDialog(
            currentLanguage = localSettings.language,
            disclaimerText = copy.languageDisclaimer,
            onSelectLanguage = onSetLanguage,
            onDismiss = { showLanguageDialog = false }
        )
    }
}
