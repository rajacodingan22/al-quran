package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.FullscreenExit
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AudioPlaybackState
import com.example.data.model.Ayah
import com.example.data.model.BookmarkItem
import com.example.data.model.Surah
import com.example.data.model.UserPreferences
import com.example.ui.ReaderUiState
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.ForestGreenDark
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.MintSageContainer
import com.example.ui.theme.PlayfairFontFamily

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SurahReaderScreen(
    surahNumber: Int,
    targetAyah: Int,
    initialShowTafsir: Boolean,
    readerState: ReaderUiState,
    preferences: UserPreferences,
    bookmarks: List<BookmarkItem>,
    audioState: AudioPlaybackState,
    autoNextAyah: Boolean,
    onToggleAutoNextAyah: () -> Unit,
    onUpdateArabicFontSize: (Float) -> Unit,
    onUpdateShowLatin: (Boolean) -> Unit,
    onUpdateShowTranslation: (Boolean) -> Unit,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onToggleFavorite: (Int) -> Unit,
    onPlaySurah: (Surah) -> Unit,
    onPlayAyah: (Surah, Ayah) -> Unit,
    onToggleBookmark: (Surah, Ayah) -> Unit,
    onMarkLastRead: (Surah, Int) -> Unit,
    prevSurah: Surah? = null,
    nextSurah: Surah? = null,
    onNavigateSurah: (Int) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val listState = rememberLazyListState()
    val expandedTafsirMap = remember(surahNumber) { mutableStateMapOf<Int, Boolean>() }
    var showDisplaySheet by remember { mutableStateOf(false) }
    var focusMode by remember { mutableStateOf(false) }
    var wasAudioActiveInThisSurah by remember(surahNumber) { mutableStateOf(false) }

    BackHandler(enabled = focusMode) {
        focusMode = false
    }

    LaunchedEffect(readerState, targetAyah) {
        if (readerState is ReaderUiState.Success && targetAyah > 1) {
            val idx = readerState.ayahs.indexOfFirst { it.ayahNumber == targetAyah }
            if (idx >= 0) {
                listState.animateScrollToItem(idx + 1)
            }
        }
    }

    // Auto-follow into adjacent surah when audio advances across surah boundary
    LaunchedEffect(
        surahNumber,
        audioState.currentSurahNumber,
        audioState.isPlaying,
        audioState.isBuffering
    ) {
        val currentPlayingSurah = audioState.currentSurahNumber
        val isPlaybackActive = audioState.isPlaying || audioState.isBuffering
        if (currentPlayingSurah == surahNumber && isPlaybackActive) {
            wasAudioActiveInThisSurah = true
        } else if (
            wasAudioActiveInThisSurah &&
            currentPlayingSurah != null &&
            currentPlayingSurah != surahNumber &&
            isPlaybackActive &&
            (currentPlayingSurah == surahNumber + 1 ||
                currentPlayingSurah == surahNumber - 1 ||
                (surahNumber == 114 && currentPlayingSurah == 1))
        ) {
            onNavigateSurah(currentPlayingSurah)
        }
    }

    val activeScrollAyah = audioState.activeAyahNumber ?: audioState.currentAyahNumber
    LaunchedEffect(readerState, audioState.currentSurahNumber, activeScrollAyah) {
        if (readerState is ReaderUiState.Success &&
            audioState.currentSurahNumber == surahNumber &&
            activeScrollAyah != null
        ) {
            val idx = readerState.ayahs.indexOfFirst { it.ayahNumber == activeScrollAyah }
            if (idx >= 0) {
                listState.animateScrollToItem(idx + 1)
            }
        }
    }

    if (showDisplaySheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showDisplaySheet = false },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Pengaturan Tampilan Bacaan",
                    fontFamily = PlayfairFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 19.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Ukuran Huruf Arab", fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    Text(
                        text = "${preferences.arabicFontSize.toInt()} sp",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Slider(
                    value = preferences.arabicFontSize,
                    onValueChange = onUpdateArabicFontSize,
                    valueRange = 20f..38f,
                    colors = SliderDefaults.colors(
                        thumbColor = MaterialTheme.colorScheme.primary,
                        activeTrackColor = MaterialTheme.colorScheme.primary
                    )
                )

                ReaderSheetSwitch(
                    title = "Tampilkan Teks Latin",
                    checked = preferences.showLatin,
                    onCheckedChange = onUpdateShowLatin
                )
                ReaderSheetSwitch(
                    title = "Tampilkan Terjemahan",
                    checked = preferences.showTranslation,
                    onCheckedChange = onUpdateShowTranslation
                )
                ReaderSheetSwitch(
                    title = "Lanjut Ayat Berikutnya Otomatis",
                    checked = autoNextAyah,
                    onCheckedChange = { onToggleAutoNextAyah() }
                )
                ReaderSheetSwitch(
                    title = "Mode Fokus Baca (Bebas Gangguan)",
                    checked = focusMode,
                    onCheckedChange = {
                        focusMode = it
                        if (it) showDisplaySheet = false
                    }
                )

                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }

    val hairlineBorder = BorderStroke(0.9.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
        ) {
            val loadedSurah = (readerState as? ReaderUiState.Success)?.surah
                ?: (readerState as? ReaderUiState.Error)?.surah

            // Clean Top App Bar with subtle hairline divider (hidden in Focus Mode)
            AnimatedVisibility(visible = !focusMode) {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 0.dp
                ) {
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .statusBarsPadding()
                                .padding(horizontal = 8.dp, vertical = 8.dp)
                        ) {
                            IconButton(
                                onClick = onBack,
                                modifier = Modifier.testTag("reader_back_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = "Kembali",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = loadedSurah?.latinName ?: "Surah $surahNumber",
                                    fontFamily = PlayfairFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 19.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                if (loadedSurah != null) {
                                    Text(
                                        text = "${loadedSurah.meaning} • ${loadedSurah.totalAyahs} Ayat",
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            IconButton(
                                onClick = { focusMode = true },
                                modifier = Modifier.testTag("reader_focus_mode_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Fullscreen,
                                    contentDescription = "Mode Fokus Baca",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                            IconButton(
                                onClick = { showDisplaySheet = true },
                                modifier = Modifier.testTag("reader_display_settings")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Tune,
                                    contentDescription = "Atur ukuran teks & tampilan",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                            if (loadedSurah != null) {
                                val isPlayingSurah = audioState.currentSurahNumber == loadedSurah.number &&
                                    audioState.currentAyahNumber == null &&
                                    audioState.isPlaying
                                IconButton(
                                    onClick = { onToggleFavorite(loadedSurah.number) }
                                ) {
                                    Icon(
                                        imageVector = if (loadedSurah.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                        contentDescription = "Favoritkan Surah",
                                        tint = if (loadedSurah.isFavorite) Color(0xFFD14B4B) else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(
                                    onClick = { onPlaySurah(loadedSurah) },
                                    modifier = Modifier.testTag("reader_play_full_surah")
                                ) {
                                    Icon(
                                        imageVector = if (isPlayingSurah) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                        contentDescription = "Putar Murattal Surah",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                        HorizontalDivider(thickness = 0.8.dp, color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                    }
                }
            }

            when (readerState) {
                is ReaderUiState.Loading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Memuat ayat & tafsir...",
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                is ReaderUiState.Error -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Rounded.AutoStories,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = readerState.message,
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(
                                onClick = onRetry,
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                            ) {
                                Icon(Icons.Rounded.Refresh, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Coba Lagi")
                            }
                        }
                    }
                }

                is ReaderUiState.Success -> {
                    val surah = readerState.surah
                    LazyColumn(
                        state = listState,
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            top = if (focusMode) 12.dp else 16.dp,
                            bottom = if (focusMode) 92.dp else 16.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(if (focusMode) 14.dp else 12.dp),
                        modifier = Modifier
                            .fillMaxSize()
                            .then(if (focusMode) Modifier.statusBarsPadding() else Modifier)
                    ) {
                        // Surah Header Banner with Bismillah
                        item {
                            Surface(
                                shape = RoundedCornerShape(22.dp),
                                shadowElevation = 4.dp,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(
                                            Brush.linearGradient(
                                                colors = listOf(ForestGreen, ForestGreenDark)
                                            )
                                        )
                                        .padding(22.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = surah.arabicName,
                                            fontFamily = AmiriFontFamily,
                                            fontSize = 32.sp,
                                            color = Color.White
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "${surah.latinName} • ${surah.meaning}",
                                            fontFamily = PlayfairFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 18.sp,
                                            color = Color.White
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Surface(
                                            shape = RoundedCornerShape(20.dp),
                                            color = Color.White.copy(alpha = 0.14f)
                                        ) {
                                            Text(
                                                text = "${surah.revelationPlace} • ${surah.totalAyahs} Ayat • Juz ${surah.juz}",
                                                fontSize = 11.5.sp,
                                                color = MintSageContainer,
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                            )
                                        }
                                        if (surah.number != 1 && surah.number != 9) {
                                            Spacer(modifier = Modifier.height(14.dp))
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.Center,
                                                modifier = Modifier.fillMaxWidth(0.7f)
                                            ) {
                                                HorizontalDivider(
                                                    modifier = Modifier.weight(1f),
                                                    color = GoldAccent.copy(alpha = 0.65f)
                                                )
                                                Box(
                                                    modifier = Modifier
                                                        .padding(horizontal = 8.dp)
                                                        .size(6.dp)
                                                        .clip(CircleShape)
                                                        .background(GoldAccent)
                                                )
                                                HorizontalDivider(
                                                    modifier = Modifier.weight(1f),
                                                    color = GoldAccent.copy(alpha = 0.65f)
                                                )
                                            }
                                            Spacer(modifier = Modifier.height(10.dp))
                                            Text(
                                                text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                                                fontFamily = AmiriFontFamily,
                                                fontSize = 25.sp,
                                                color = Color.White
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Ayah Items
                        items(readerState.ayahs, key = { it.ayahNumber }) { ayah ->
                            val isBookmarked = bookmarks.any {
                                it.surahNumber == surah.number && it.ayahNumber == ayah.ayahNumber
                            }
                            val activePlayingAyah = audioState.activeAyahNumber ?: audioState.currentAyahNumber
                            val isThisAyahPlaying = audioState.currentSurahNumber == surah.number &&
                                activePlayingAyah == ayah.ayahNumber &&
                                audioState.isPlaying
                            val isAudioActiveHere = audioState.currentSurahNumber == surah.number &&
                                activePlayingAyah == ayah.ayahNumber
                            val isHighlighted = isAudioActiveHere ||
                                (targetAyah > 1 && ayah.ayahNumber == targetAyah && audioState.currentSurahNumber != surah.number)
                            val isTafsirExpanded = expandedTafsirMap[ayah.ayahNumber] ?: initialShowTafsir

                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = if (isHighlighted) {
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)
                                } else {
                                    MaterialTheme.colorScheme.surface
                                },
                                shadowElevation = 1.dp,
                                border = if (isHighlighted) {
                                    BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary)
                                } else {
                                    hairlineBorder
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("ayah_card_${ayah.ayahNumber}")
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp)
                                ) {
                                    if (focusMode) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(28.dp)
                                                    .clip(CircleShape)
                                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = ayah.ayahNumber.toString(),
                                                    color = MaterialTheme.colorScheme.primary,
                                                    fontSize = 11.5.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                            if (isThisAyahPlaying) {
                                                Text(
                                                    text = "Sedang diputar",
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                            }
                                        }
                                    } else {
                                        // Top action bar per Ayah
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                                                .padding(horizontal = 10.dp, vertical = 2.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(30.dp)
                                                    .clip(CircleShape)
                                                    .background(MaterialTheme.colorScheme.primary),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = ayah.ayahNumber.toString(),
                                                    color = MaterialTheme.colorScheme.onPrimary,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                            if (isThisAyahPlaying) {
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(
                                                    text = "Sedang diputar",
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                            }
                                            Spacer(modifier = Modifier.weight(1f))

                                            IconButton(
                                                onClick = { onPlayAyah(surah, ayah) },
                                                modifier = Modifier.testTag("play_ayah_${ayah.ayahNumber}")
                                            ) {
                                                Icon(
                                                    imageVector = if (isThisAyahPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                                    contentDescription = "Putar ayat ${ayah.ayahNumber}",
                                                    tint = MaterialTheme.colorScheme.primary
                                                )
                                            }
                                            IconButton(
                                                onClick = { onToggleBookmark(surah, ayah) },
                                                modifier = Modifier.testTag("bookmark_ayah_${ayah.ayahNumber}")
                                            ) {
                                                Icon(
                                                    imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                                                    contentDescription = "Simpan Bookmark",
                                                    tint = MaterialTheme.colorScheme.primary
                                                )
                                            }
                                            IconButton(
                                                onClick = { onMarkLastRead(surah, ayah.ayahNumber) },
                                                modifier = Modifier.testTag("mark_last_read_${ayah.ayahNumber}")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.CheckCircle,
                                                    contentDescription = "Tandai terakhir dibaca",
                                                    tint = if (preferences.lastReadSurahNumber == surah.number &&
                                                        preferences.lastReadAyah == ayah.ayahNumber
                                                    ) {
                                                        MaterialTheme.colorScheme.primary
                                                    } else {
                                                        MaterialTheme.colorScheme.onSurfaceVariant
                                                    }
                                                )
                                            }
                                            IconButton(
                                                onClick = {
                                                    val shareText = "${ayah.arabicText}\n\n\"${ayah.translationId}\"\n(QS. ${surah.latinName} : ${ayah.ayahNumber})"
                                                    val intent = Intent(Intent.ACTION_SEND).apply {
                                                        type = "text/plain"
                                                        putExtra(Intent.EXTRA_TEXT, shareText)
                                                    }
                                                    context.startActivity(Intent.createChooser(intent, "Bagikan Ayat"))
                                                }
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Share,
                                                    contentDescription = "Bagikan ayat",
                                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(if (focusMode) 12.dp else 16.dp))

                                    // Arabic text
                                    Text(
                                        text = ayah.arabicText,
                                        fontFamily = AmiriFontFamily,
                                        fontSize = preferences.arabicFontSize.sp,
                                        lineHeight = (preferences.arabicFontSize * 1.7f).sp,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        textAlign = TextAlign.End,
                                        modifier = Modifier.fillMaxWidth()
                                    )

                                    if (preferences.showLatin && ayah.latinText.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(12.dp))
                                        Text(
                                            text = ayah.latinText,
                                            fontSize = 13.sp,
                                            fontStyle = FontStyle.Italic,
                                            color = MaterialTheme.colorScheme.primary,
                                            lineHeight = 19.sp
                                        )
                                    }

                                    if (preferences.showTranslation && ayah.translationId.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            text = ayah.translationId,
                                            fontSize = 14.sp,
                                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.88f),
                                            lineHeight = 21.sp
                                        )
                                    }

                                    if (!focusMode && ayah.tafsirText.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(6.dp))
                                        TextButton(
                                            onClick = {
                                                expandedTafsirMap[ayah.ayahNumber] = !isTafsirExpanded
                                            },
                                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.MenuBook,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = if (isTafsirExpanded) "Sembunyikan Tafsir" else "Baca Tafsir Ayat",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }

                                        AnimatedVisibility(visible = isTafsirExpanded) {
                                            Surface(
                                                shape = RoundedCornerShape(14.dp),
                                                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(top = 4.dp)
                                            ) {
                                                Column(modifier = Modifier.padding(14.dp)) {
                                                    Text(
                                                        text = "Tafsir Ayat ${ayah.ayahNumber}",
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 12.sp,
                                                        color = MaterialTheme.colorScheme.primary
                                                    )
                                                    Spacer(modifier = Modifier.height(4.dp))
                                                    Text(
                                                        text = ayah.tafsirText,
                                                        fontSize = 13.sp,
                                                        lineHeight = 20.sp,
                                                        color = MaterialTheme.colorScheme.onSurface
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Previous / Next Surah Navigation Footer
                        item {
                            Spacer(modifier = Modifier.height(6.dp))
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = hairlineBorder,
                                shadowElevation = 1.dp,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp)
                                ) {
                                    if (prevSurah != null) {
                                        androidx.compose.material3.OutlinedButton(
                                            onClick = { onNavigateSurah(prevSurah.number) },
                                            shape = RoundedCornerShape(14.dp),
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("prev_surah_button")
                                        ) {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "Sebelumnya",
                                                    fontSize = 10.sp,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                                Text(
                                                    text = "${prevSurah.number}. ${prevSurah.latinName}",
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    maxLines = 1,
                                                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                    }

                                    if (nextSurah != null) {
                                        Button(
                                            onClick = { onNavigateSurah(nextSurah.number) },
                                            shape = RoundedCornerShape(14.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = MaterialTheme.colorScheme.primary,
                                                contentColor = MaterialTheme.colorScheme.onPrimary
                                            ),
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("next_surah_button")
                                        ) {
                                            Column(
                                                horizontalAlignment = Alignment.End,
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Text(
                                                    text = "Selanjutnya",
                                                    fontSize = 10.sp,
                                                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                                                )
                                                Text(
                                                    text = "${nextSurah.number}. ${nextSurah.latinName}",
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    maxLines = 1,
                                                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    } else {
                                        Button(
                                            onClick = { onNavigateSurah(1) },
                                            shape = RoundedCornerShape(14.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = MaterialTheme.colorScheme.primary,
                                                contentColor = MaterialTheme.colorScheme.onPrimary
                                            ),
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("restart_khatam_button")
                                        ) {
                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                Text(
                                                    text = "Alhamdulillah Khatam",
                                                    fontSize = 10.sp,
                                                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                                                )
                                                Text(
                                                    text = "Kembali ke Al-Fatihah",
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                        }
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = focusMode,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 18.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                shadowElevation = 6.dp,
                border = hairlineBorder,
                modifier = Modifier
                    .height(48.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .clickable { focusMode = false }
                    .testTag("exit_focus_mode_button")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 18.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.FullscreenExit,
                        contentDescription = "Keluar dari Mode Fokus",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Keluar Fokus",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
private fun ReaderSheetSwitch(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = title,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                checkedTrackColor = MaterialTheme.colorScheme.primary
            )
        )
    }
}
