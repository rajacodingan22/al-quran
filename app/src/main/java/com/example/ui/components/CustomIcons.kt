package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AudioPlaybackState
import com.example.ui.theme.DividerSubtle
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.MintSageContainer
import com.example.ui.theme.SurfaceNavBar
import com.example.ui.theme.TextInactiveNav

@Composable
fun QuillIcon(
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val feather = Path().apply {
            moveTo(w * 0.84f, h * 0.14f)
            cubicTo(w * 0.56f, h * 0.16f, w * 0.34f, h * 0.34f, w * 0.24f, h * 0.62f)
            lineTo(w * 0.36f, h * 0.60f)
            lineTo(w * 0.28f, h * 0.72f)
            lineTo(w * 0.44f, h * 0.66f)
            cubicTo(w * 0.68f, h * 0.58f, w * 0.82f, h * 0.38f, w * 0.84f, h * 0.14f)
            close()
        }
        drawPath(path = feather, color = tint)
        // Quill shaft extending down-left
        drawLine(
            color = tint,
            start = Offset(w * 0.76f, h * 0.22f),
            end = Offset(w * 0.16f, h * 0.86f),
            strokeWidth = w * 0.08f,
            cap = StrokeCap.Round
        )
    }
}

@Composable
fun PrayingHandsIcon(
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        // Left palm
        val leftHand = Path().apply {
            moveTo(w * 0.47f, h * 0.16f)
            cubicTo(w * 0.42f, h * 0.20f, w * 0.36f, h * 0.44f, w * 0.24f, h * 0.64f)
            lineTo(w * 0.16f, h * 0.80f)
            lineTo(w * 0.34f, h * 0.86f)
            lineTo(w * 0.47f, h * 0.58f)
            close()
        }
        // Right palm
        val rightHand = Path().apply {
            moveTo(w * 0.53f, h * 0.16f)
            cubicTo(w * 0.58f, h * 0.20f, w * 0.64f, h * 0.44f, w * 0.76f, h * 0.64f)
            lineTo(w * 0.84f, h * 0.80f)
            lineTo(w * 0.66f, h * 0.86f)
            lineTo(w * 0.53f, h * 0.58f)
            close()
        }
        drawPath(leftHand, color = tint)
        drawPath(rightHand, color = tint)
        // Subtle wrist cuff line
        drawLine(
            color = tint,
            start = Offset(w * 0.15f, h * 0.84f),
            end = Offset(w * 0.35f, h * 0.90f),
            strokeWidth = w * 0.07f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = tint,
            start = Offset(w * 0.85f, h * 0.84f),
            end = Offset(w * 0.65f, h * 0.90f),
            strokeWidth = w * 0.07f,
            cap = StrokeCap.Round
        )
    }
}

enum class MainTab(val label: String, val tag: String) {
    BERANDA("Beranda", "nav_beranda"),
    BOOKMARK("Bookmark", "nav_bookmark"),
    STATISTIK("Statistik", "nav_statistik"),
    PROFIL("Profil", "nav_profil")
}

@Composable
fun AlQuranBottomBar(
    selectedTab: MainTab,
    onSelectTab: (MainTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val navBg = if (MaterialTheme.colorScheme.background == Color(0xFF101813)) {
        MaterialTheme.colorScheme.surface
    } else {
        SurfaceNavBar
    }
    Surface(
        color = navBg,
        shadowElevation = 8.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.navigationBarsPadding()) {
            HorizontalDivider(thickness = 0.8.dp, color = MaterialTheme.colorScheme.outline.copy(alpha = 0.7f))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                MainTab.entries.forEach { tab ->
                    val isSelected = tab == selectedTab
                    val activeColor = MaterialTheme.colorScheme.primary
                    val inactiveColor = TextInactiveNav
                    val tint = if (isSelected) activeColor else inactiveColor

                    val icon = when (tab) {
                        MainTab.BERANDA -> if (isSelected) Icons.Filled.Home else Icons.Outlined.Home
                        MainTab.BOOKMARK -> if (isSelected) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder
                        MainTab.STATISTIK -> if (isSelected) Icons.Filled.BarChart else Icons.Outlined.BarChart
                        MainTab.PROFIL -> if (isSelected) Icons.Filled.Person else Icons.Outlined.Person
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onSelectTab(tab) }
                            .padding(vertical = 6.dp)
                            .testTag(tab.tag)
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = tab.label,
                            tint = tint,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = tab.label,
                            fontSize = 11.sp,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                            color = tint,
                            maxLines = 1
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Box(
                            modifier = Modifier
                                .width(42.dp)
                                .height(2.5.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(if (isSelected) activeColor else Color.Transparent)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AudioMiniPlayerBar(
    audioState: AudioPlaybackState,
    onTogglePlayPause: () -> Unit,
    onOpenPlayer: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val visible = audioState.currentSurahNumber != null
    AnimatedVisibility(
        visible = visible,
        enter = slideInVertically(initialOffsetY = { it }),
        exit = slideOutVertically(targetOffsetY = { it }),
        modifier = modifier
    ) {
        Surface(
            color = MaterialTheme.colorScheme.primary,
            shape = RoundedCornerShape(16.dp),
            shadowElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 6.dp)
                .clickable { onOpenPlayer() }
                .testTag("audio_mini_player")
        ) {
            Column {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (audioState.isBuffering) {
                            CircularProgressIndicator(
                                color = Color.White,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(18.dp)
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.GraphicEq,
                                contentDescription = "Audio murattal aktif",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        val title = buildString {
                            append(audioState.currentSurahName)
                            audioState.currentAyahNumber?.let { append(" • Ayat $it") }
                        }
                        Text(
                            text = title,
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (audioState.isBuffering) "Memuat audio..." else audioState.qariName,
                            color = Color.White.copy(alpha = 0.8f),
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(
                        onClick = onTogglePlayPause,
                        modifier = Modifier.testTag("mini_player_toggle")
                    ) {
                        Icon(
                            imageVector = if (audioState.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                            contentDescription = if (audioState.isPlaying) "Jeda" else "Putar",
                            tint = Color.White
                        )
                    }
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier.testTag("mini_player_close")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Tutup pemutar",
                            tint = Color.White.copy(alpha = 0.85f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                val progress = if (audioState.durationMs > 0L) {
                    (audioState.positionMs.toFloat() / audioState.durationMs.toFloat()).coerceIn(0f, 1f)
                } else {
                    0f
                }
                LinearProgressIndicator(
                    progress = { progress },
                    color = MintSageContainer,
                    trackColor = Color.White.copy(alpha = 0.2f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(2.5.dp)
                )
            }
        }
    }
}
