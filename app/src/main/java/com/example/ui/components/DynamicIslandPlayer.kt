package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AudioPlaybackState
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.MintSageContainer
import com.example.ui.theme.PlusJakartaFontFamily

@Composable
fun DynamicIslandPlayer(
    audioState: AudioPlaybackState,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    onTogglePlayPause: () -> Unit,
    onPrevAyah: () -> Unit,
    onNextAyah: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onOpenSurah: (Int, Int) -> Unit,
    onStop: () -> Unit,
    visible: Boolean = true,
    atBottom: Boolean = false,
    hasBottomBar: Boolean = false,
    modifier: Modifier = Modifier
) {
    val isVisible = visible && audioState.currentSurahNumber != null
    val isDarkTheme = MaterialTheme.colorScheme.background.luminance() < 0.5f

    val glassBrush = if (isDarkTheme) {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xA6132119),
                Color(0x801A2C22)
            )
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xAAFFFFFF),
                Color(0x85F3F7F4)
            )
        )
    }

    val glassBorderBrush = if (isDarkTheme) {
        Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.28f),
                Color.White.copy(alpha = 0.08f)
            )
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.85f),
                ForestGreen.copy(alpha = 0.14f)
            )
        )
    }

    val primaryTextColor = if (isDarkTheme) Color.White else Color(0xFF16241B)
    val secondaryTextColor = if (isDarkTheme) Color(0xFFAEC0B4) else Color(0xFF56685D)
    val accentColor = if (isDarkTheme) MintSageContainer else ForestGreen
    val innerGlassColor = if (isDarkTheme) {
        Color.White.copy(alpha = 0.06f)
    } else {
        Color.White.copy(alpha = 0.42f)
    }
    val innerGlassBorder = if (isDarkTheme) {
        Color.White.copy(alpha = 0.10f)
    } else {
        Color.White.copy(alpha = 0.65f)
    }

    Box(modifier = modifier.fillMaxSize()) {
        AnimatedVisibility(
            visible = isVisible && expanded,
            enter = fadeIn(tween(180)),
            exit = fadeOut(tween(160))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = if (isDarkTheme) 0.24f else 0.12f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { onExpandedChange(false) }
            )
        }

        AnimatedVisibility(
            visible = isVisible,
            enter = slideInVertically(
                initialOffsetY = { if (atBottom) it else -it },
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            ) + fadeIn(tween(180)),
            exit = slideOutVertically(
                targetOffsetY = { if (atBottom) it else -it },
                animationSpec = tween(160)
            ) + fadeOut(tween(140)),
            modifier = if (atBottom) {
                Modifier
                    .align(Alignment.BottomCenter)
                    .then(if (!hasBottomBar) Modifier.navigationBarsPadding() else Modifier)
                    .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))
                    .padding(bottom = 10.dp, start = 16.dp, end = 16.dp)
            } else {
                Modifier
                    .align(Alignment.TopCenter)
                    .windowInsetsPadding(
                        WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)
                    )
                    .padding(top = 4.dp, start = 16.dp, end = 16.dp)
            }
        ) {
            val activeAyah = audioState.activeAyahNumber ?: audioState.currentAyahNumber ?: 1

            Surface(
                color = Color.Transparent,
                shape = RoundedCornerShape(if (expanded) 28.dp else 24.dp),
                shadowElevation = if (expanded) 10.dp else 3.dp,
                border = BorderStroke(0.9.dp, glassBorderBrush),
                modifier = Modifier
                    .then(
                        if (expanded) {
                            Modifier
                                .fillMaxWidth()
                                .widthIn(max = 440.dp)
                        } else {
                            Modifier.widthIn(min = 192.dp, max = 282.dp)
                        }
                    )
                    .animateContentSize(
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioLowBouncy,
                            stiffness = Spring.StiffnessMediumLow
                        )
                    )
                    .clip(RoundedCornerShape(if (expanded) 28.dp else 24.dp))
                    .testTag("dynamic_island_container")
            ) {
                Box(modifier = Modifier.background(glassBrush)) {
                    if (!expanded) {
                        CollapsedGlassPill(
                            audioState = audioState,
                            activeAyah = activeAyah,
                            primaryTextColor = primaryTextColor,
                            secondaryTextColor = secondaryTextColor,
                            accentColor = accentColor,
                            onExpand = { onExpandedChange(true) },
                            onTogglePlayPause = onTogglePlayPause
                        )
                    } else {
                        ExpandedGlassCard(
                            audioState = audioState,
                            activeAyah = activeAyah,
                            primaryTextColor = primaryTextColor,
                            secondaryTextColor = secondaryTextColor,
                            accentColor = accentColor,
                            innerGlassColor = innerGlassColor,
                            innerGlassBorder = innerGlassBorder,
                            isDarkTheme = isDarkTheme,
                            atBottom = atBottom,
                            onCollapse = { onExpandedChange(false) },
                            onTogglePlayPause = onTogglePlayPause,
                            onPrevAyah = onPrevAyah,
                            onNextAyah = onNextAyah,
                            onSeekTo = onSeekTo,
                            onOpenSurah = {
                                val surahNum = audioState.currentSurahNumber ?: 1
                                onExpandedChange(false)
                                onOpenSurah(surahNum, activeAyah)
                            },
                            onStop = {
                                onExpandedChange(false)
                                onStop()
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CollapsedGlassPill(
    audioState: AudioPlaybackState,
    activeAyah: Int,
    primaryTextColor: Color,
    secondaryTextColor: Color,
    accentColor: Color,
    onExpand: () -> Unit,
    onTogglePlayPause: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clickable { onExpand() }
            .padding(start = 10.dp, end = 6.dp, top = 3.dp, bottom = 3.dp)
            .testTag("dynamic_island_pill")
    ) {
        Box(
            modifier = Modifier.size(24.dp),
            contentAlignment = Alignment.Center
        ) {
            if (audioState.isBuffering) {
                CircularProgressIndicator(
                    color = accentColor,
                    strokeWidth = 1.7.dp,
                    modifier = Modifier.size(13.dp)
                )
            } else {
                MinimalEqualizerBars(isPlaying = audioState.isPlaying, barColor = accentColor)
            }
        }

        Spacer(modifier = Modifier.width(7.dp))

        Column(modifier = Modifier.weight(1f, fill = false)) {
            Text(
                text = "QS. ${audioState.currentSurahName} • $activeAyah",
                color = primaryTextColor,
                fontFamily = PlusJakartaFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.5.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (audioState.lyricArabic.isNotBlank()) {
                Text(
                    text = audioState.lyricArabic,
                    color = secondaryTextColor,
                    fontFamily = AmiriFontFamily,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Spacer(modifier = Modifier.width(4.dp))

        Box(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .size(32.dp)
                .clip(CircleShape)
                .clickable { onTogglePlayPause() }
                .testTag("dynamic_island_toggle"),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (audioState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                contentDescription = if (audioState.isPlaying) "Jeda murottal" else "Putar murottal",
                tint = primaryTextColor,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun ExpandedGlassCard(
    audioState: AudioPlaybackState,
    activeAyah: Int,
    primaryTextColor: Color,
    secondaryTextColor: Color,
    accentColor: Color,
    innerGlassColor: Color,
    innerGlassBorder: Color,
    isDarkTheme: Boolean,
    atBottom: Boolean,
    onCollapse: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onPrevAyah: () -> Unit,
    onNextAyah: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onOpenSurah: () -> Unit,
    onStop: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        // Minimal Header
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier.size(26.dp),
                contentAlignment = Alignment.Center
            ) {
                if (audioState.isBuffering) {
                    CircularProgressIndicator(
                        color = accentColor,
                        strokeWidth = 1.8.dp,
                        modifier = Modifier.size(14.dp)
                    )
                } else {
                    MinimalEqualizerBars(isPlaying = audioState.isPlaying, barColor = accentColor)
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = "QS. ${audioState.currentSurahName} • Ayat $activeAyah",
                color = primaryTextColor,
                fontFamily = PlusJakartaFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )

            IconButton(
                onClick = onCollapse
            ) {
                Icon(
                    imageVector = if (atBottom) Icons.Rounded.KeyboardArrowDown else Icons.Rounded.KeyboardArrowUp,
                    contentDescription = "Perkecil Dynamic Island",
                    tint = secondaryTextColor,
                    modifier = Modifier.size(19.dp)
                )
            }

            IconButton(
                onClick = onStop,
                modifier = Modifier.testTag("dynamic_island_close")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Hentikan pemutaran",
                    tint = secondaryTextColor,
                    modifier = Modifier.size(17.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Frosted Glass Arabic-Only Lyric Stage
        Surface(
            color = innerGlassColor,
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(0.7.dp, innerGlassBorder),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("dynamic_island_lyrics_box")
        ) {
            val lyricKey = "${audioState.currentSurahNumber}-$activeAyah-${audioState.lyricArabic}"
            AnimatedContent(
                targetState = lyricKey,
                transitionSpec = {
                    (fadeIn(tween(240)) + slideInVertically(tween(240)) { it / 6 }) togetherWith
                        (fadeOut(tween(160)) + slideOutVertically(tween(160)) { -it / 6 })
                },
                label = "arabic_lyric_transition",
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
            ) { _ ->
                if (audioState.lyricArabic.isBlank()) {
                    Text(
                        text = if (audioState.isBuffering) "•••" else "QS. ${audioState.currentSurahName}",
                        color = secondaryTextColor,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    Text(
                        text = audioState.lyricArabic,
                        color = primaryTextColor,
                        fontFamily = AmiriFontFamily,
                        fontSize = 21.sp,
                        lineHeight = 36.sp,
                        textAlign = TextAlign.Center,
                        maxLines = 4,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Slim Scrub Bar
        val duration = audioState.durationMs.coerceAtLeast(1L)
        val progress = (audioState.positionMs.toFloat() / duration.toFloat()).coerceIn(0f, 1f)

        Slider(
            value = progress,
            onValueChange = { frac ->
                if (audioState.durationMs > 0L) {
                    onSeekTo((frac * audioState.durationMs).toLong())
                }
            },
            colors = SliderDefaults.colors(
                thumbColor = accentColor,
                activeTrackColor = accentColor,
                inactiveTrackColor = secondaryTextColor.copy(alpha = 0.22f)
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(22.dp)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = formatTimeMs(audioState.positionMs),
                color = secondaryTextColor,
                fontSize = 10.sp
            )
            Text(
                text = if (audioState.durationMs > 0L) formatTimeMs(audioState.durationMs) else "--:--",
                color = secondaryTextColor,
                fontSize = 10.sp
            )
        }

        // Minimalist Controls Row
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            IconButton(
                onClick = onOpenSurah,
                modifier = Modifier.testTag("dynamic_island_open_surah")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                    contentDescription = "Buka surat",
                    tint = accentColor,
                    modifier = Modifier.size(20.dp)
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(
                    onClick = onPrevAyah,
                    modifier = Modifier.testTag("dynamic_island_prev")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SkipPrevious,
                        contentDescription = "Ayat sebelumnya",
                        tint = primaryTextColor,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(accentColor.copy(alpha = if (isDarkTheme) 0.24f else 0.14f))
                        .clickable { onTogglePlayPause() }
                        .testTag("dynamic_island_toggle"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (audioState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = if (audioState.isPlaying) "Jeda murottal" else "Putar murottal",
                        tint = accentColor,
                        modifier = Modifier.size(24.dp)
                    )
                }

                IconButton(
                    onClick = onNextAyah,
                    modifier = Modifier.testTag("dynamic_island_next")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SkipNext,
                        contentDescription = "Ayat berikutnya",
                        tint = primaryTextColor,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.size(48.dp))
        }
    }
}

@Composable
private fun MinimalEqualizerBars(isPlaying: Boolean, barColor: Color) {
    if (!isPlaying) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            listOf(5.dp, 9.dp, 6.dp).forEach { barHeight ->
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .height(barHeight)
                        .clip(RoundedCornerShape(2.dp))
                        .background(barColor.copy(alpha = 0.65f))
                )
            }
        }
        return
    }

    val transition = rememberInfiniteTransition(label = "eq_transition")
    val h1 by transition.animateFloat(
        initialValue = 4f,
        targetValue = 12f,
        animationSpec = infiniteRepeatable(
            animation = tween(420, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bar1"
    )
    val h2 by transition.animateFloat(
        initialValue = 12f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(
            animation = tween(520, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bar2"
    )
    val h3 by transition.animateFloat(
        initialValue = 5f,
        targetValue = 11f,
        animationSpec = infiniteRepeatable(
            animation = tween(380, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bar3"
    )

    Row(
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        listOf(h1, h2, h3).forEach { barH ->
            Box(
                modifier = Modifier
                    .width(2.dp)
                    .height(barH.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(barColor)
            )
        }
    }
}

private fun formatTimeMs(ms: Long): String {
    val totalSec = (ms / 1000L).coerceAtLeast(0L)
    val mins = totalSec / 60L
    val secs = totalSec % 60L
    return "%02d:%02d".format(mins, secs)
}
