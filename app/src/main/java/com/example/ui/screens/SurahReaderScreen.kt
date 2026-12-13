package com.example.ui.screens

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlaylistPlay
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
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
import com.example.ui.theme.MintSageContainer
import com.example.ui.theme.PlayfairFontFamily
import com.example.ui.theme.SoftSageTint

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
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onToggleFavorite: (Int) -> Unit,
    onPlaySurah: (Surah) -> Unit,
    onPlayAyah: (Surah, Ayah) -> Unit,
    onToggleBookmark: (Surah, Ayah) -> Unit,
    onMarkLastRead: (Surah, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val listState = rememberLazyListState()
    val expandedTafsirMap = remember(surahNumber) { mutableStateMapOf<Int, Boolean>() }

    LaunchedEffect(readerState, targetAyah) {
        if (readerState is ReaderUiState.Success && targetAyah > 1) {
            val idx = readerState.ayahs.indexOfFirst { it.ayahNumber == targetAyah }
            if (idx >= 0) {
                listState.animateScrollToItem(idx + 1)
            }
        }
    }

    LaunchedEffect(audioState.currentSurahNumber, audioState.currentAyahNumber) {
        val activeAyah = audioState.currentAyahNumber
        if (readerState is ReaderUiState.Success &&
            audioState.currentSurahNumber == surahNumber &&
            activeAyah != null
        ) {
            val idx = readerState.ayahs.indexOfFirst { it.ayahNumber == activeAyah }
            if (idx >= 0) {
                listState.animateScrollToItem(idx + 1)
            }
        }
    }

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

            // Top App Bar
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 2.dp
            ) {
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
                    if (loadedSurah != null) {
                        val isPlayingSurah = audioState.currentSurahNumber == loadedSurah.number &&
                            audioState.currentAyahNumber == null &&
                            audioState.isPlaying
                        IconButton(
                            onClick = onToggleAutoNextAyah
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlaylistPlay,
                                contentDescription = "Otomatis lanjut ayat berikutnya",
                                tint = if (autoNextAyah) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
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
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        // Surah Banner Card with Bismillah
                        item {
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                shadowElevation = 3.dp,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(
                                            Brush.linearGradient(
                                                colors = listOf(ForestGreen, Color(0xFF285F3F))
                                            )
                                        )
                                        .padding(20.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = surah.arabicName,
                                            fontFamily = AmiriFontFamily,
                                            fontSize = 30.sp,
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
                                        Text(
                                            text = "${surah.revelationPlace} • ${surah.totalAyahs} Ayat • Juz ${surah.juz}",
                                            fontSize = 12.sp,
                                            color = Color.White.copy(alpha = 0.82f)
                                        )
                                        if (surah.number != 1 && surah.number != 9) {
                                            Spacer(modifier = Modifier.height(14.dp))
                                            HorizontalDivider(color = Color.White.copy(alpha = 0.25f))
                                            Spacer(modifier = Modifier.height(12.dp))
                                            Text(
                                                text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                                                fontFamily = AmiriFontFamily,
                                                fontSize = 24.sp,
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
                            val isThisAyahPlaying = audioState.currentSurahNumber == surah.number &&
                                audioState.currentAyahNumber == ayah.ayahNumber &&
                                audioState.isPlaying
                            val isHighlighted = ayah.ayahNumber == targetAyah ||
                                (audioState.currentSurahNumber == surah.number && audioState.currentAyahNumber == ayah.ayahNumber)
                            val isTafsirExpanded = expandedTafsirMap[ayah.ayahNumber] ?: initialShowTafsir

                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = if (isHighlighted) {
                                    MintSageContainer.copy(alpha = 0.35f)
                                } else {
                                    MaterialTheme.colorScheme.surface
                                },
                                shadowElevation = 1.5.dp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("ayah_card_${ayah.ayahNumber}")
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp)
                                ) {
                                    // Top action bar per Ayah
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                                            .padding(horizontal = 10.dp, vertical = 4.dp)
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
                                                color = Color.White,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold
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
                                                    ForestGreen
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

                                    Spacer(modifier = Modifier.height(14.dp))

                                    // Arabic text
                                    Text(
                                        text = ayah.arabicText,
                                        fontFamily = AmiriFontFamily,
                                        fontSize = preferences.arabicFontSize.sp,
                                        lineHeight = (preferences.arabicFontSize * 1.65f).sp,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        textAlign = TextAlign.End,
                                        modifier = Modifier.fillMaxWidth()
                                    )

                                    if (preferences.showLatin && ayah.latinText.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(10.dp))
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

                                    if (ayah.tafsirText.isNotBlank()) {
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
                                                shape = RoundedCornerShape(12.dp),
                                                color = SoftSageTint.copy(alpha = 0.55f),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(top = 4.dp)
                                            ) {
                                                Column(modifier = Modifier.padding(12.dp)) {
                                                    Text(
                                                        text = "Tafsir Ayat ${ayah.ayahNumber}",
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 12.sp,
                                                        color = ForestGreen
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
                    }
                }
            }
        }
    }
}
