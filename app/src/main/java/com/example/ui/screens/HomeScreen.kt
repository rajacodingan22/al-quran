package com.example.ui.screens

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
import com.example.ui.theme.MintSageContainer
import com.example.ui.theme.PlayfairFontFamily
import com.example.ui.theme.PlusJakartaFontFamily
import com.example.ui.theme.SoftSageTint
import com.example.ui.theme.TextPrimaryInk
import com.example.ui.theme.TextSecondaryMuted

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
    onTafsirClick: () -> Unit,
    onDoaHarianClick: () -> Unit,
    onQuoteCardClick: () -> Unit,
    onLihatSemuaClick: () -> Unit,
    onSurahClick: (Surah) -> Unit,
    onPlaySurahClick: (Surah) -> Unit,
    modifier: Modifier = Modifier
) {
    val bg = MaterialTheme.colorScheme.background
    val cardColor = MaterialTheme.colorScheme.surface
    val primaryColor = MaterialTheme.colorScheme.primary
    val onSurfaceColor = MaterialTheme.colorScheme.onSurface
    val mutedColor = MaterialTheme.colorScheme.onSurfaceVariant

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
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            // Hero + Overlapping Jadwal Sholat 5 Waktu + Terakhir dibaca slightly below
            item {
                Box(modifier = Modifier.fillMaxWidth()) {
                    // Full-bleed Hero Sunrise Mosque Landscape
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(274.dp)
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
                                        0.0f to Color(0x66F5F3EE),
                                        0.38f to Color.Transparent,
                                        0.76f to Color.Transparent,
                                        1.0f to bg
                                    )
                                )
                        )

                        // Header Logo, Title, Subtitle, Search button
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .statusBarsPadding()
                                .padding(start = 20.dp, end = 18.dp, top = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Image(
                                        painter = painterResource(id = R.drawable.img_mosque_logo),
                                        contentDescription = stringResource(R.string.cd_mosque_logo),
                                        modifier = Modifier.size(36.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = stringResource(R.string.app_name),
                                        fontFamily = PlayfairFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 31.sp,
                                        color = ForestGreen
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = stringResource(R.string.tagline),
                                    fontFamily = PlusJakartaFontFamily,
                                    fontWeight = FontWeight.Normal,
                                    fontSize = 14.sp,
                                    lineHeight = 20.sp,
                                    color = Color(0xFF334036)
                                )
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(24.dp),
                                    color = Color.White.copy(alpha = 0.88f),
                                    shadowElevation = 4.dp,
                                    modifier = Modifier
                                        .height(48.dp)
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
                                            tint = ForestGreen,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "${streak.currentStreakDays}h",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = ForestGreen
                                        )
                                    }
                                }

                                Surface(
                                    shape = CircleShape,
                                    color = Color.White.copy(alpha = 0.88f),
                                    shadowElevation = 4.dp,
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
                                            tint = ForestGreen,
                                            modifier = Modifier.size(23.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Stacked Cards starting overlapping the hero:
                    // 1. Jadwal Sholat 5 Waktu (on top)
                    // 2. Terakhir dibaca (moved slightly below)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 16.dp, top = 216.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // 1. Jadwal Sholat 5 Waktu Card
                        FivePrayerTimesCard(
                            prayerSchedule = prayerSchedule,
                            nextPrayer = nextPrayer,
                            activeAdzanPrayer = activeAdzanPrayer,
                            onCardClick = onJadwalSholatClick,
                            onStopAdzan = onStopAdzan
                        )

                        // 2. Terakhir dibaca Card (placed below Jadwal Sholat 5 Waktu)
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = cardColor,
                            shadowElevation = 5.dp,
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
                                        .size(54.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(MintSageContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.MenuBook,
                                        contentDescription = null,
                                        tint = ForestGreen,
                                        modifier = Modifier.size(28.dp)
                                    )
                                }

                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(horizontal = 14.dp)
                                ) {
                                    Text(
                                        text = stringResource(R.string.last_read),
                                        fontSize = 12.sp,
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
                                    Text(
                                        text = "Ayat ${preferences.lastReadAyah}  •  Juz ${preferences.lastReadJuz}",
                                        fontSize = 13.sp,
                                        color = mutedColor
                                    )
                                }

                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .background(primaryColor)
                                        .clickable(onClick = onLastReadClick)
                                        .testTag("last_read_play_button"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.PlayArrow,
                                        contentDescription = stringResource(R.string.cd_play_last_read),
                                        tint = Color.White,
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 2x2 Feature Grid (Baca Al-Qur'an, Tata Cara Sholat, Tafsir, Doa Harian)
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
                            testTag = "menu_baca_quran",
                            onClick = onBacaQuranClick,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MenuBook,
                                contentDescription = null,
                                tint = primaryColor,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        HomeMenuCard(
                            label = stringResource(R.string.menu_tata_cara_sholat),
                            testTag = "menu_tata_cara_sholat",
                            onClick = onTataCaraSholatClick,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AccessibilityNew,
                                contentDescription = null,
                                tint = primaryColor,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        HomeMenuCard(
                            label = stringResource(R.string.menu_tafsir),
                            testTag = "menu_tafsir",
                            onClick = onTafsirClick,
                            modifier = Modifier.weight(1f)
                        ) {
                            QuillIcon(
                                tint = primaryColor,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        HomeMenuCard(
                            label = stringResource(R.string.menu_doa_harian),
                            testTag = "menu_doa_harian",
                            onClick = onDoaHarianClick,
                            modifier = Modifier.weight(1f)
                        ) {
                            PrayingHandsIcon(
                                tint = primaryColor,
                                modifier = Modifier.size(27.dp)
                            )
                        }
                    }
                }
            }

            // Daily Quote / Ayah Card
            item {
                Spacer(modifier = Modifier.height(14.dp))
                DailyQuoteCard(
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
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onLihatSemuaClick)
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                            .testTag("lihat_semua_button")
                    ) {
                        Text(
                            text = stringResource(R.string.lihat_semua),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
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
                        shape = RoundedCornerShape(16.dp),
                        color = cardColor,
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
    onCardClick: () -> Unit,
    onStopAdzan: () -> Unit
) {
    val fivePrayers = remember(prayerSchedule) {
        prayerSchedule.times.filter { it.prayer != PrayerName.TERBIT }
    }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 6.dp,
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
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "${prayerSchedule.city.name} • ${prayerSchedule.dateDisplay}",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(if (activeAdzanPrayer != null) ForestGreen else MintSageContainer)
                        .clickable {
                            if (activeAdzanPrayer != null) onStopAdzan() else onCardClick()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (activeAdzanPrayer != null) Icons.Rounded.StopCircle else Icons.Rounded.NotificationsActive,
                        contentDescription = if (activeAdzanPrayer != null) "Hentikan Adzan" else "Atur Pengingat Adzan",
                        tint = if (activeAdzanPrayer != null) Color.White else ForestGreen,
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
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isNext) ForestGreen else SoftSageTint.copy(alpha = 0.7f))
                            .padding(vertical = 8.dp, horizontal = 2.dp)
                    ) {
                        Text(
                            text = item.prayer.displayName,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium,
                            color = if (isNext) Color.White.copy(alpha = 0.9f) else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = item.time24,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isNext) Color.White else TextPrimaryInk,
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
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: @Composable () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 2.5.dp,
        modifier = modifier
            .height(86.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            icon()
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = label,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun DailyQuoteCard(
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
        color = Color(0xFFF3F1EA),
        shadowElevation = 2.dp,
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
                            colors = listOf(
                                Color(0xCCFDFBF6),
                                Color(0x66F8F6EE),
                                Color.Transparent
                            )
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
                    color = TextPrimaryInk,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "“Sesungguhnya bersama kesulitan\nada kemudahan.”",
                    fontFamily = PlusJakartaFontFamily,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    color = Color(0xFF2B382F),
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
                            .background(Color(0xFFAAB5AC))
                    )
                    Text(
                        text = "   QS. Al-Insyirah : 6   ",
                        fontSize = 12.sp,
                        color = TextSecondaryMuted,
                        fontWeight = FontWeight.Medium
                    )
                    Box(
                        modifier = Modifier
                            .width(22.dp)
                            .height(1.dp)
                            .background(Color(0xFFAAB5AC))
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
    onRowClick: () -> Unit,
    onPlayClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 2.dp,
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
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
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(SoftSageTint),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = surah.number.toString(),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = ForestGreen
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 14.dp)
            ) {
                Text(
                    text = surah.latinName,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${surah.totalAyahs} Ayat",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary)
                    .clickable(onClick = onPlayClick)
                    .testTag("play_surah_${surah.number}"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = stringResource(R.string.cd_play_surah),
                    tint = Color.White,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}
