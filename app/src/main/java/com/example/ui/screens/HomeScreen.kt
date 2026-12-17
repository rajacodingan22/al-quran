package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.StopCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.AudioPlaybackState
import com.example.data.model.PrayerName
import com.example.data.model.PrayerSchedule
import com.example.data.model.StreakSummary
import com.example.data.model.Surah
import com.example.data.model.UserPreferences
import com.example.ui.NextPrayerInfo
import com.example.ui.components.PrayingHandsIcon
import com.example.ui.components.QuillIcon
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.ForestGreenDark
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.MintSageContainer
import com.example.ui.theme.PlayfairFontFamily
import com.example.ui.theme.PlusJakartaFontFamily
import java.util.Calendar

@Composable
fun HomeScreen(
    preferences: UserPreferences,
    streak: StreakSummary,
    favoriteSurahs: List<Surah>,
    audioState: AudioPlaybackState,
    prayerSchedule: PrayerSchedule,
    nextPrayer: NextPrayerInfo?,
    activeAdzanPrayer: String?,
    onSearchClick: () -> Unit,
    onStreakClick: () -> Unit,
    onJadwalSholatClick: () -> Unit,
    onStopAdzan: () -> Unit,
    onLastReadClick: () -> Unit,
    onBacaQuranClick: () -> Unit,
    onTataCaraSholatClick: () -> Unit,
    onHadisArbainClick: () -> Unit,
    onDzikirPagiPetangClick: () -> Unit,
    onQuoteCardClick: () -> Unit,
    onLihatSemuaClick: () -> Unit,
    onSurahClick: (Surah) -> Unit,
    onPlaySurahClick: (Surah) -> Unit,
    modifier: Modifier = Modifier
) {
    val bg = MaterialTheme.colorScheme.background
    val cardColor = MaterialTheme.colorScheme.surface
    val primaryColor = MaterialTheme.colorScheme.primary
    val primaryContainer = MaterialTheme.colorScheme.primaryContainer
    val onSurfaceColor = MaterialTheme.colorScheme.onSurface
    val mutedColor = MaterialTheme.colorScheme.onSurfaceVariant
    val hairlineBorder = BorderStroke(0.9.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f))
    val isDark = preferences.darkMode
    val currentHour = remember { Calendar.getInstance().get(Calendar.HOUR_OF_DAY) }
    val greetingPrefix = remember(currentHour) {
        when (currentHour) {
            in 4..10 -> "Selamat Pagi"
            in 11..14 -> "Selamat Siang"
            in 15..17 -> "Selamat Sore"
            else -> "Selamat Malam"
        }
    }
    val dzikirSubtitle = remember(currentHour) {
        when (currentHour) {
            in 4..11 -> "Waktunya Dzikir Pagi"
            in 15..20 -> "Waktunya Dzikir Petang"
            else -> "Pagi, Petang & Tasbih"
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(bg),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp),
            contentPadding = PaddingValues(bottom = 28.dp)
        ) {
            // Hero + Overlapping Jadwal Sholat 5 Waktu + Terakhir dibaca
            item {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(276.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_hero_mosque),
                            contentDescription = stringResource(R.string.cd_hero_mosque),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        0.0f to if (isDark) Color(0xCC101813) else Color(0x88F5F3EE),
                                        0.42f to if (isDark) Color(0x4D101813) else Color.Transparent,
                                        0.76f to Color.Transparent,
                                        1.0f to bg
                                    )
                                )
                        )

                        // Header Logo, Title, Subtitle, Streak pill & Search button
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .statusBarsPadding()
                                .padding(start = 20.dp, end = 16.dp, top = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Image(
                                        painter = painterResource(id = R.drawable.img_mosque_logo),
                                        contentDescription = stringResource(R.string.cd_mosque_logo),
                                        modifier = Modifier.size(34.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = stringResource(R.string.app_name),
                                        fontFamily = PlayfairFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 30.sp,
                                        color = if (isDark) Color.White else ForestGreen
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "$greetingPrefix, ${preferences.userName}",
                                    fontFamily = PlusJakartaFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.5.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    color = if (isDark) MintSageContainer else ForestGreen
                                )
                                Text(
                                    text = stringResource(R.string.tagline),
                                    fontFamily = PlusJakartaFontFamily,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 12.5.sp,
                                    lineHeight = 18.sp,
                                    color = if (isDark) Color.White.copy(alpha = 0.82f) else Color(0xFF2D3A31)
                                )
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(24.dp),
                                    color = cardColor.copy(alpha = 0.92f),
                                    shadowElevation = 3.dp,
                                    border = hairlineBorder,
                                    modifier = Modifier
                                        .height(44.dp)
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(24.dp))
                                        .clickable(onClick = onStreakClick)
                                        .testTag("home_streak_pill")
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 12.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.LocalFireDepartment,
                                            contentDescription = "Day Streak",
                                            tint = if (streak.currentStreakDays > 0) GoldAccent else primaryColor,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "${streak.currentStreakDays}h",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = onSurfaceColor
                                        )
                                    }
                                }

                                Surface(
                                    shape = CircleShape,
                                    color = cardColor.copy(alpha = 0.92f),
                                    shadowElevation = 3.dp,
                                    border = hairlineBorder,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .clickable(onClick = onSearchClick)
                                        .testTag("search_button")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Rounded.Search,
                                            contentDescription = stringResource(R.string.cd_search),
                                            tint = primaryColor,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Overlapping Cards: 1. Jadwal Sholat 5 Waktu, 2. Terakhir dibaca
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 16.dp, top = 214.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        FivePrayerTimesCard(
                            prayerSchedule = prayerSchedule,
                            nextPrayer = nextPrayer,
                            activeAdzanPrayer = activeAdzanPrayer,
                            border = hairlineBorder,
                            onCardClick = onJadwalSholatClick,
                            onStopAdzan = onStopAdzan
                        )

                        // Terakhir dibaca Card
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = cardColor,
                            shadowElevation = 3.dp,
                            border = hairlineBorder,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(22.dp))
                                .clickable(onClick = onLastReadClick)
                                .testTag("last_read_card")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(52.dp)
                                        .clip(RoundedCornerShape(15.dp))
                                        .background(primaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.MenuBook,
                                        contentDescription = null,
                                        tint = primaryColor,
                                        modifier = Modifier.size(26.dp)
                                    )
                                }

                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(horizontal = 14.dp)
                                ) {
                                    Text(
                                        text = stringResource(R.string.last_read),
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = mutedColor
                                    )
                                    Text(
                                        text = "Surah ${preferences.lastReadSurahName}",
                                        fontFamily = PlayfairFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 18.sp,
                                        color = onSurfaceColor,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = primaryContainer.copy(alpha = 0.7f)
                                    ) {
                                        Text(
                                            text = "Ayat ${preferences.lastReadAyah} • Juz ${preferences.lastReadJuz}",
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = primaryColor,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                }

                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .background(
                                            Brush.linearGradient(
                                                colors = listOf(ForestGreen, ForestGreenDark)
                                            )
                                        )
                                        .clickable(onClick = onLastReadClick)
                                        .testTag("last_read_play_button"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.PlayArrow,
                                        contentDescription = stringResource(R.string.cd_play_last_read),
                                        tint = Color.White,
                                        modifier = Modifier.size(25.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 2x2 Feature Grid with refined icon badges & subtle micro-captions
            item {
                Spacer(modifier = Modifier.height(14.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        HomeMenuCard(
                            label = stringResource(R.string.menu_baca_quran),
                            subtitle = "114 Surah & Juz",
                            testTag = "menu_baca_quran",
                            border = hairlineBorder,
                            onClick = onBacaQuranClick,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MenuBook,
                                contentDescription = null,
                                tint = primaryColor,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        HomeMenuCard(
                            label = stringResource(R.string.menu_tata_cara_sholat),
                            subtitle = "Sholat & Wudhu",
                            testTag = "menu_tata_cara_sholat",
                            border = hairlineBorder,
                            onClick = onTataCaraSholatClick,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AccessibilityNew,
                                contentDescription = null,
                                tint = primaryColor,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        HomeMenuCard(
                            label = stringResource(R.string.menu_hadis_arbain),
                            subtitle = "42 Hadits Nawawi",
                            testTag = "menu_hadis_arbain",
                            border = hairlineBorder,
                            onClick = onHadisArbainClick,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoStories,
                                contentDescription = null,
                                tint = primaryColor,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        HomeMenuCard(
                            label = stringResource(R.string.menu_dzikir_pagi_petang),
                            subtitle = dzikirSubtitle,
                            testTag = "menu_dzikir_pagi_petang",
                            border = hairlineBorder,
                            onClick = onDzikirPagiPetangClick,
                            modifier = Modifier.weight(1f)
                        ) {
                            PrayingHandsIcon(
                                tint = primaryColor,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }

            // Daily Quote / Ayah Card
            item {
                Spacer(modifier = Modifier.height(14.dp))
                DailyQuoteCard(
                    isDark = isDark,
                    border = hairlineBorder,
                    onClick = onQuoteCardClick,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            // Surah Favorit Header
            item {
                Spacer(modifier = Modifier.height(18.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.surah_favorit),
                        fontFamily = PlayfairFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = onSurfaceColor
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(onClick = onLihatSemuaClick)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                            .testTag("lihat_semua_button")
                    ) {
                        Text(
                            text = stringResource(R.string.lihat_semua),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = primaryColor
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = null,
                            tint = primaryColor,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
            }

            // Favorite Surahs List
            if (favoriteSurahs.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = cardColor,
                        border = hairlineBorder,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .clickable(onClick = onLihatSemuaClick)
                    ) {
                        Text(
                            text = "Belum ada surah favorit. Ketuk Lihat Semua untuk memilih surah favorit Anda.",
                            fontSize = 13.sp,
                            color = mutedColor,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            } else {
                items(favoriteSurahs, key = { it.number }) { surah ->
                    val isThisPlaying = audioState.currentSurahNumber == surah.number &&
                        audioState.currentAyahNumber == null &&
                        audioState.isPlaying
                    FavoriteSurahRowCard(
                        surah = surah,
                        isPlaying = isThisPlaying,
                        border = hairlineBorder,
                        onRowClick = { onSurahClick(surah) },
                        onPlayClick = { onPlaySurahClick(surah) },
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 5.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun FivePrayerTimesCard(
    prayerSchedule: PrayerSchedule,
    nextPrayer: NextPrayerInfo?,
    activeAdzanPrayer: String?,
    border: BorderStroke,
    onCardClick: () -> Unit,
    onStopAdzan: () -> Unit
) {
    val fivePrayers = remember(prayerSchedule) {
        prayerSchedule.times.filter { it.prayer != PrayerName.TERBIT }
    }
    val primaryColor = MaterialTheme.colorScheme.primary
    val primaryContainer = MaterialTheme.colorScheme.primaryContainer
    val surfaceVariant = MaterialTheme.colorScheme.surfaceVariant
    val onSurface = MaterialTheme.colorScheme.onSurface
    val mutedColor = MaterialTheme.colorScheme.onSurfaceVariant

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 4.dp,
        border = if (activeAdzanPrayer != null) BorderStroke(1.3.dp, primaryColor) else border,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onCardClick)
            .testTag("home_jadwal_sholat_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (activeAdzanPrayer != null) {
                            "Adzan $activeAdzanPrayer Berkumandang"
                        } else if (nextPrayer != null) {
                            "Menuju ${nextPrayer.prayer.displayName} • ${nextPrayer.countdownText}"
                        } else {
                            "Jadwal Sholat 5 Waktu"
                        },
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.5.sp,
                        color = primaryColor
                    )
                    Text(
                        text = "${prayerSchedule.city.name} • ${prayerSchedule.dateDisplay}",
                        fontSize = 11.sp,
                        color = mutedColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(if (activeAdzanPrayer != null) ForestGreen else primaryContainer)
                        .clickable {
                            if (activeAdzanPrayer != null) onStopAdzan() else onCardClick()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (activeAdzanPrayer != null) Icons.Rounded.StopCircle else Icons.Rounded.NotificationsActive,
                        contentDescription = if (activeAdzanPrayer != null) "Hentikan Adzan" else "Atur Pengingat Adzan & Kiblat",
                        tint = if (activeAdzanPrayer != null) Color.White else primaryColor,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                fivePrayers.forEach { item ->
                    val isNext = nextPrayer?.prayer == item.prayer
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(13.dp))
                            .background(
                                if (isNext) {
                                    Brush.verticalGradient(listOf(ForestGreen, ForestGreenDark))
                                } else {
                                    Brush.verticalGradient(
                                        listOf(surfaceVariant.copy(alpha = 0.65f), surfaceVariant.copy(alpha = 0.65f))
                                    )
                                }
                            )
                            .padding(vertical = 8.dp, horizontal = 2.dp)
                    ) {
                        Text(
                            text = item.prayer.displayName,
                            fontSize = 10.sp,
                            fontWeight = if (isNext) FontWeight.SemiBold else FontWeight.Medium,
                            color = if (isNext) MintSageContainer else mutedColor,
                            maxLines = 1
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = item.time24,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isNext) Color.White else onSurface,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeMenuCard(
    label: String,
    subtitle: String,
    testTag: String,
    border: BorderStroke,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: @Composable () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 2.dp,
        border = border,
        modifier = modifier
            .height(88.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                icon()
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun DailyQuoteCard(
    isDark: Boolean,
    border: BorderStroke,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val quoteShape = remember {
        GenericShape { size, _ ->
            val w = size.width
            val h = size.height
            val peakH = 18f
            val r = 46f
            moveTo(0f, peakH + r)
            quadraticTo(0f, peakH, r, peakH)
            lineTo(w * 0.5f - 26f, peakH)
            quadraticTo(w * 0.5f, 0f, w * 0.5f + 26f, peakH)
            lineTo(w - r, peakH)
            quadraticTo(w, peakH, w, peakH + r)
            lineTo(w, h - r)
            quadraticTo(w, h, w - r, h)
            lineTo(r, h)
            quadraticTo(0f, h, 0f, h - r)
            close()
        }
    }

    Surface(
        shape = quoteShape,
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 2.dp,
        border = border,
        modifier = modifier
            .fillMaxWidth()
            .clip(quoteShape)
            .clickable(onClick = onClick)
            .testTag("daily_quote_card")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(178.dp),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_quote_bg),
                contentDescription = stringResource(R.string.cd_quote_bg),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            colors = if (isDark) {
                                listOf(
                                    Color(0xE01A251E),
                                    Color(0xB81A251E),
                                    Color(0x80101813)
                                )
                            } else {
                                listOf(
                                    Color(0xCCFDFBF6),
                                    Color(0x66F8F6EE),
                                    Color.Transparent
                                )
                            }
                        )
                    )
            )

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 18.dp)
            ) {
                Text(
                    text = "إِنَّ مَعَ الْعُسْرِ يُسْرًا",
                    fontFamily = AmiriFontFamily,
                    fontSize = 29.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "“Sesungguhnya bersama kesulitan\nada kemudahan.”",
                    fontFamily = PlusJakartaFontFamily,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.88f),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .width(22.dp)
                            .height(1.dp)
                            .background(MaterialTheme.colorScheme.outline)
                    )
                    Text(
                        text = "   QS. Al-Insyirah : 6   ",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Medium
                    )
                    Box(
                        modifier = Modifier
                            .width(22.dp)
                            .height(1.dp)
                            .background(MaterialTheme.colorScheme.outline)
                    )
                }
            }
        }
    }
}

@Composable
private fun FavoriteSurahRowCard(
    surah: Surah,
    isPlaying: Boolean,
    border: BorderStroke,
    onRowClick: () -> Unit,
    onPlayClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val primaryContainer = MaterialTheme.colorScheme.primaryContainer

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = if (isPlaying) primaryContainer.copy(alpha = 0.25f) else MaterialTheme.colorScheme.surface,
        shadowElevation = 2.dp,
        border = if (isPlaying) BorderStroke(1.2.dp, primaryColor) else border,
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onRowClick)
            .testTag("favorite_surah_${surah.number}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = surah.number.toString(),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = primaryColor
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp)
            ) {
                Text(
                    text = surah.latinName,
                    fontSize = 15.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${surah.totalAyahs} Ayat • ${surah.revelationPlace}",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text(
                text = surah.arabicName,
                fontFamily = AmiriFontFamily,
                fontSize = 20.sp,
                color = primaryColor,
                modifier = Modifier.padding(end = 10.dp)
            )

            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(primaryColor)
                    .clickable(onClick = onPlayClick)
                    .testTag("play_surah_${surah.number}"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = stringResource(R.string.cd_play_surah),
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}
