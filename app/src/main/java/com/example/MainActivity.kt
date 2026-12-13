package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.StopCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.AlQuranViewModel
import com.example.ui.components.AlQuranBottomBar
import com.example.ui.components.AudioMiniPlayerBar
import com.example.ui.components.MainTab
import com.example.ui.screens.BookmarkTabScreen
import com.example.ui.screens.DoaHarianScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.JadwalSholatScreen
import com.example.ui.screens.ProfilSettingsScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.StatistikTabScreen
import com.example.ui.screens.SurahListMode
import com.example.ui.screens.SurahListScreen
import com.example.ui.screens.SurahReaderScreen
import com.example.ui.screens.TataCaraSholatScreen
import com.example.ui.theme.AlQuranTheme
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.MintSageContainer

object Routes {
    const val BERANDA = "beranda"
    const val BOOKMARK = "bookmark"
    const val STATISTIK = "statistik"
    const val PROFIL = "profil"
    const val SEARCH = "search"
    const val DOA = "doa"
    const val TATA_CARA_SHOLAT = "tata_cara_sholat"
    const val JADWAL_SHOLAT = "jadwal_sholat"
    const val SURAH_LIST = "surah_list/{mode}"
    const val READER = "reader/{surahNumber}/{targetAyah}/{showTafsir}"

    fun surahList(mode: SurahListMode) = "surah_list/${mode.name}"
    fun reader(surahNumber: Int, targetAyah: Int = 1, showTafsir: Boolean = false) =
        "reader/$surahNumber/$targetAyah/$showTafsir"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        )
        setContent {
            val viewModel: AlQuranViewModel = viewModel()
            val prefs by viewModel.preferences.collectAsStateWithLifecycle()

            LaunchedEffect(prefs.darkMode) {
                enableEdgeToEdge(
                    statusBarStyle = if (prefs.darkMode) {
                        SystemBarStyle.dark(Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                    },
                    navigationBarStyle = if (prefs.darkMode) {
                        SystemBarStyle.dark(Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                    }
                )
            }

            val openJadwal = intent?.getStringExtra("open_route") == Routes.JADWAL_SHOLAT

            AlQuranTheme(darkTheme = prefs.darkMode) {
                AlQuranAppRoot(viewModel = viewModel, openJadwalOnStart = openJadwal)
            }
        }
    }
}

@Composable
fun AlQuranAppRoot(viewModel: AlQuranViewModel, openJadwalOnStart: Boolean = false) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    LaunchedEffect(openJadwalOnStart) {
        if (openJadwalOnStart) {
            navController.navigate(Routes.JADWAL_SHOLAT) {
                launchSingleTop = true
            }
        }
    }

    val surahs by viewModel.surahs.collectAsStateWithLifecycle()
    val favoriteSurahs by viewModel.favoriteSurahs.collectAsStateWithLifecycle()
    val bookmarks by viewModel.bookmarks.collectAsStateWithLifecycle()
    val readingStats by viewModel.readingStats.collectAsStateWithLifecycle()
    val streakSummary by viewModel.streakSummary.collectAsStateWithLifecycle()
    val autoNextAyah by viewModel.autoNextAyah.collectAsStateWithLifecycle()
    val searchedAyahs by viewModel.searchedAyahs.collectAsStateWithLifecycle()
    val preferences by viewModel.preferences.collectAsStateWithLifecycle()
    val audioState by viewModel.audioState.collectAsStateWithLifecycle()
    val readerState by viewModel.readerState.collectAsStateWithLifecycle()
    val prayerSchedule by viewModel.prayerSchedule.collectAsStateWithLifecycle()
    val nextPrayer by viewModel.nextPrayerInfo.collectAsStateWithLifecycle()
    val activeAdzanPrayer by viewModel.activeAdzanPrayer.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(snackbarMessage) {
        val msg = snackbarMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    LaunchedEffect(audioState.errorMessage) {
        val err = audioState.errorMessage
        if (err != null) {
            snackbarHostState.showSnackbar(err)
            viewModel.clearAudioError()
        }
    }

    val activeTab = when (currentRoute) {
        Routes.BERANDA -> MainTab.BERANDA
        Routes.BOOKMARK -> MainTab.BOOKMARK
        Routes.STATISTIK -> MainTab.STATISTIK
        Routes.PROFIL -> MainTab.PROFIL
        else -> null
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            Column {
                AnimatedVisibility(visible = activeAdzanPrayer != null && currentRoute != Routes.JADWAL_SHOLAT) {
                    Surface(
                        color = ForestGreen,
                        shape = RoundedCornerShape(16.dp),
                        shadowElevation = 6.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                            .clickable { navController.navigate(Routes.JADWAL_SHOLAT) }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.NotificationsActive,
                                contentDescription = null,
                                tint = MintSageContainer
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Waktu Sholat ${activeAdzanPrayer.orEmpty()} Telah Tiba",
                                    color = androidx.compose.ui.graphics.Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                                Text(
                                    text = "Adzan sedang berkumandang",
                                    color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.85f),
                                    fontSize = 11.sp
                                )
                            }
                            Button(
                                onClick = { viewModel.stopAdzan() },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = androidx.compose.ui.graphics.Color.White,
                                    contentColor = ForestGreen
                                ),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(Icons.Rounded.StopCircle, contentDescription = "Matikan Adzan")
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Hentikan", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
                AudioMiniPlayerBar(
                    audioState = audioState,
                    onTogglePlayPause = { viewModel.togglePlayPause() },
                    onOpenPlayer = {
                        val surahNum = audioState.currentSurahNumber
                        if (surahNum != null) {
                            navController.navigate(
                                Routes.reader(surahNum, audioState.currentAyahNumber ?: 1)
                            )
                        }
                    },
                    onClose = { viewModel.stopAudio() }
                )
                if (activeTab != null) {
                    AlQuranBottomBar(
                        selectedTab = activeTab,
                        onSelectTab = { tab ->
                            val targetRoute = when (tab) {
                                MainTab.BERANDA -> Routes.BERANDA
                                MainTab.BOOKMARK -> Routes.BOOKMARK
                                MainTab.STATISTIK -> Routes.STATISTIK
                                MainTab.PROFIL -> Routes.PROFIL
                            }
                            if (currentRoute != targetRoute) {
                                navController.navigate(targetRoute) {
                                    popUpTo(Routes.BERANDA) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            NavHost(
                navController = navController,
                startDestination = Routes.BERANDA
            ) {
                composable(Routes.BERANDA) {
                    HomeScreen(
                        preferences = preferences,
                        streak = streakSummary,
                        favoriteSurahs = favoriteSurahs,
                        audioState = audioState,
                        prayerSchedule = prayerSchedule,
                        nextPrayer = nextPrayer,
                        activeAdzanPrayer = activeAdzanPrayer,
                        onSearchClick = { navController.navigate(Routes.SEARCH) },
                        onStreakClick = {
                            navController.navigate(Routes.STATISTIK) {
                                popUpTo(Routes.BERANDA) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        onJadwalSholatClick = { navController.navigate(Routes.JADWAL_SHOLAT) },
                        onStopAdzan = { viewModel.stopAdzan() },
                        onLastReadClick = {
                            navController.navigate(
                                Routes.reader(
                                    surahNumber = preferences.lastReadSurahNumber,
                                    targetAyah = preferences.lastReadAyah,
                                    showTafsir = false
                                )
                            )
                        },
                        onBacaQuranClick = {
                            navController.navigate(Routes.surahList(SurahListMode.READ))
                        },
                        onTataCaraSholatClick = {
                            navController.navigate(Routes.TATA_CARA_SHOLAT)
                        },
                        onTafsirClick = {
                            navController.navigate(Routes.surahList(SurahListMode.TAFSIR))
                        },
                        onDoaHarianClick = {
                            navController.navigate(Routes.DOA)
                        },
                        onQuoteCardClick = {
                            navController.navigate(
                                Routes.reader(surahNumber = 94, targetAyah = 6, showTafsir = false)
                            )
                        },
                        onLihatSemuaClick = {
                            navController.navigate(Routes.surahList(SurahListMode.READ))
                        },
                        onSurahClick = { surah ->
                            navController.navigate(Routes.reader(surahNumber = surah.number))
                        },
                        onPlaySurahClick = { surah ->
                            viewModel.playSurahAudio(surah)
                        }
                    )
                }

                composable(Routes.BOOKMARK) {
                    BookmarkTabScreen(
                        bookmarks = bookmarks,
                        onOpenBookmark = { item ->
                            navController.navigate(
                                Routes.reader(surahNumber = item.surahNumber, targetAyah = item.ayahNumber)
                            )
                        },
                        onDeleteBookmark = { viewModel.removeBookmark(it) },
                        onExploreQuran = {
                            navController.navigate(Routes.surahList(SurahListMode.READ))
                        }
                    )
                }

                composable(Routes.STATISTIK) {
                    StatistikTabScreen(
                        stats = readingStats,
                        streak = streakSummary,
                        preferences = preferences,
                        bookmarkCount = bookmarks.size,
                        onLogQuickReading = { viewModel.logReadingSession(it) }
                    )
                }

                composable(Routes.PROFIL) {
                    ProfilSettingsScreen(
                        preferences = preferences,
                        showBackButton = false,
                        onBack = {},
                        onUpdateUserName = { viewModel.updateUserName(it) },
                        onUpdateDailyTarget = { viewModel.updateDailyTarget(it) },
                        onUpdateArabicFontSize = { viewModel.updateArabicFontSize(it) },
                        onUpdateShowLatin = { viewModel.updateShowLatin(it) },
                        onUpdateShowTranslation = { viewModel.updateShowTranslation(it) },
                        onUpdateSelectedQari = { viewModel.updateSelectedQari(it) },
                        onUpdateDarkMode = { viewModel.updateDarkMode(it) }
                    )
                }

                composable(Routes.SEARCH) {
                    SearchScreen(
                        surahs = surahs,
                        doas = viewModel.doas,
                        searchedAyahs = searchedAyahs,
                        onSearchAyahs = { viewModel.searchAyahTranslations(it) },
                        onBack = { navController.popBackStack() },
                        onOpenSurah = { surahNum, ayahNum ->
                            navController.navigate(Routes.reader(surahNum, ayahNum))
                        },
                        onOpenDoa = { navController.navigate(Routes.DOA) }
                    )
                }

                composable(Routes.TATA_CARA_SHOLAT) {
                    TataCaraSholatScreen(
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(Routes.DOA) {
                    DoaHarianScreen(
                        doas = viewModel.doas,
                        onBack = { navController.popBackStack() },
                        onDzikirTargetReached = { viewModel.logDzikirCheckIn() }
                    )
                }

                composable(Routes.JADWAL_SHOLAT) {
                    JadwalSholatScreen(
                        schedule = prayerSchedule,
                        nextPrayer = nextPrayer,
                        preferences = preferences,
                        activeAdzanPrayer = activeAdzanPrayer,
                        onBack = { navController.popBackStack() },
                        onSelectCity = { viewModel.selectPrayerCity(it) },
                        onTogglePrayerReminder = { prayer, enabled ->
                            viewModel.togglePrayerReminder(prayer, enabled)
                        },
                        onToggleAdzanSound = { viewModel.updateAdzanSoundEnabled(it) },
                        onSelectAdzanVoice = { viewModel.updateSelectedAdzan(it) },
                        onTestAdzan = { viewModel.testAdzanReminder() },
                        onStopAdzan = { viewModel.stopAdzan() }
                    )
                }

                composable(
                    route = Routes.SURAH_LIST,
                    arguments = listOf(navArgument("mode") { type = NavType.StringType })
                ) { entry ->
                    val modeArg = entry.arguments?.getString("mode") ?: SurahListMode.READ.name
                    val mode = runCatching { SurahListMode.valueOf(modeArg) }.getOrDefault(SurahListMode.READ)
                    SurahListScreen(
                        mode = mode,
                        surahs = surahs,
                        audioState = audioState,
                        onBack = { navController.popBackStack() },
                        onSurahSelect = { surah ->
                            navController.navigate(
                                Routes.reader(
                                    surahNumber = surah.number,
                                    targetAyah = 1,
                                    showTafsir = mode == SurahListMode.TAFSIR
                                )
                            )
                        },
                        onToggleFavorite = { viewModel.toggleFavorite(it) },
                        onPlaySurah = { viewModel.playSurahAudio(it) }
                    )
                }

                composable(
                    route = Routes.READER,
                    arguments = listOf(
                        navArgument("surahNumber") { type = NavType.IntType },
                        navArgument("targetAyah") { type = NavType.IntType },
                        navArgument("showTafsir") { type = NavType.BoolType }
                    )
                ) { entry ->
                    val surahNumber = entry.arguments?.getInt("surahNumber") ?: 1
                    val targetAyah = entry.arguments?.getInt("targetAyah") ?: 1
                    val showTafsir = entry.arguments?.getBoolean("showTafsir") ?: false

                    LaunchedEffect(surahNumber) {
                        viewModel.loadSurah(surahNumber)
                    }

                    SurahReaderScreen(
                        surahNumber = surahNumber,
                        targetAyah = targetAyah,
                        initialShowTafsir = showTafsir,
                        readerState = readerState,
                        preferences = preferences,
                        bookmarks = bookmarks,
                        audioState = audioState,
                        autoNextAyah = autoNextAyah,
                        onToggleAutoNextAyah = { viewModel.toggleAutoNextAyah() },
                        onBack = { navController.popBackStack() },
                        onRetry = { viewModel.loadSurah(surahNumber) },
                        onToggleFavorite = { viewModel.toggleFavorite(it) },
                        onPlaySurah = { viewModel.playSurahAudio(it) },
                        onPlayAyah = { surah, ayah -> viewModel.playAyahAudio(surah, ayah) },
                        onToggleBookmark = { surah, ayah -> viewModel.toggleBookmark(surah, ayah) },
                        onMarkLastRead = { surah, ayahNum -> viewModel.markAyahAsLastRead(surah, ayahNum) }
                    )
                }
            }
        }
    }
}
