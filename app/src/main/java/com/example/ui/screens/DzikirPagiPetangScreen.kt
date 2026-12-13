package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.seed.DzikirPagiPetangData
import com.example.data.seed.DzikirPagiPetangItem
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.PlayfairFontFamily
import java.util.Calendar

private data class TasbihPhrase(
    val title: String,
    val arabic: String,
    val meaning: String,
    val timing: String
)

private val tasbihPresets = listOf(
    TasbihPhrase("Subhanallah", "سُبْحَانَ اللَّهِ", "Maha Suci Allah", "Tasbih (33x)"),
    TasbihPhrase("Alhamdulillah", "اَلْحَمْدُ لِلَّهِ", "Segala puji bagi Allah", "Tahmid (33x)"),
    TasbihPhrase("Allahu Akbar", "اَللَّهُ أَكْبَرُ", "Allah Maha Besar", "Takbir (33x)"),
    TasbihPhrase("Istighfar", "أَسْتَغْفِرُ اللَّهَ الْعَظِيمَ", "Aku memohon ampun kepada Allah Yang Maha Agung", "Pagi & Petang"),
    TasbihPhrase("Tahlil", "لَا إِلَٰهَ إِلَّا اللَّهُ", "Tiada Tuhan yang berhak disembah selain Allah", "Setiap Saat"),
    TasbihPhrase("Shalawat", "اَللَّهُمَّ صَلِّ عَلَى مُحَمَّدٍ", "Ya Allah, limpahkan shalawat kepada Nabi Muhammad", "Jumat & Harian")
)

@Composable
fun DzikirPagiPetangScreen(
    onBack: () -> Unit,
    onDzikirTargetReached: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val defaultSection = remember {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        if (hour < 15) 0 else 1
    }
    var activeSection by remember { mutableIntStateOf(defaultSection) } // 0 = Pagi, 1 = Petang, 2 = Tasbih

    val pagiList = remember { DzikirPagiPetangData.forPagi() }
    val petangList = remember { DzikirPagiPetangData.forPetang() }
    val pagiCounts = remember { mutableStateMapOf<Int, Int>() }
    val petangCounts = remember { mutableStateMapOf<Int, Int>() }
    var loggedPagiCompletion by remember { mutableStateOf(false) }
    var loggedPetangCompletion by remember { mutableStateOf(false) }

    val activeList = if (activeSection == 0) pagiList else petangList
    val activeCounts = if (activeSection == 0) pagiCounts else petangCounts
    val completedInTab = activeList.count { (activeCounts[it.id] ?: 0) >= it.repeatTarget }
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
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 0.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("dzikir_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Kembali",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (activeSection == 2) "Tasbih Digital" else "Dzikir Pagi & Petang",
                                fontFamily = PlayfairFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = when (activeSection) {
                                    0 -> "Waktu utama: setelah Subuh hingga terbit matahari"
                                    1 -> "Waktu utama: setelah Ashar hingga menjelang malam"
                                    else -> "Tasbih digital dengan getar lembut & dzikir pilihan"
                                },
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(horizontal = 16.dp)
                    ) {
                        FilterChip(
                            selected = activeSection == 0,
                            onClick = { activeSection = 0 },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.WbSunny,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            label = { Text("Pagi (${pagiList.size})", fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            modifier = Modifier.testTag("tab_dzikir_pagi")
                        )
                        FilterChip(
                            selected = activeSection == 1,
                            onClick = { activeSection = 1 },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.NightsStay,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            label = { Text("Petang (${petangList.size})", fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            modifier = Modifier.testTag("tab_dzikir_petang")
                        )
                        FilterChip(
                            selected = activeSection == 2,
                            onClick = { activeSection = 2 },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.TouchApp,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            label = { Text("Tasbih", fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            modifier = Modifier.testTag("tab_tasbih_dzikir")
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    HorizontalDivider(
                        thickness = 0.8.dp,
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                    )
                }
            }

            if (activeSection == 2) {
                TasbihDigitalContent(
                    border = hairlineBorder,
                    onDzikirTargetReached = onDzikirTargetReached,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    // Progress Banner for Pagi or Petang
                    item(key = "dzikir_progress_$activeSection") {
                        val totalItems = activeList.size.coerceAtLeast(1)
                        val progress = (completedInTab.toFloat() / totalItems.toFloat()).coerceIn(0f, 1f)
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = hairlineBorder,
                            shadowElevation = 1.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = if (activeSection == 0) "Progres Dzikir Pagi" else "Progres Dzikir Petang",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "$completedInTab dari ${activeList.size} bacaan selesai",
                                            fontSize = 11.5.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    if (activeCounts.values.any { it > 0 }) {
                                        TextButton(
                                            onClick = {
                                                activeCounts.clear()
                                                if (activeSection == 0) loggedPagiCompletion = false
                                                else loggedPetangCompletion = false
                                            }
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Refresh,
                                                contentDescription = null,
                                                modifier = Modifier.size(15.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Reset", fontSize = 12.sp)
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                LinearProgressIndicator(
                                    progress = { progress },
                                    color = MaterialTheme.colorScheme.primary,
                                    trackColor = MaterialTheme.colorScheme.primaryContainer,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                )
                            }
                        }
                    }

                    items(activeList, key = { "${activeSection}_${it.id}" }) { item ->
                        val orderNum = activeList.indexOf(item) + 1
                        val currentCount = activeCounts[item.id] ?: 0
                        val isDone = currentCount >= item.repeatTarget

                        DzikirCard(
                            orderNumber = orderNum,
                            item = item,
                            currentCount = currentCount,
                            isDone = isDone,
                            border = hairlineBorder,
                            onTapCount = {
                                if (!isDone) {
                                    val next = currentCount + 1
                                    activeCounts[item.id] = next
                                    if (next >= item.repeatTarget) {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        val nowCompletedAll = activeList.all {
                                            (activeCounts[it.id] ?: 0) >= it.repeatTarget
                                        }
                                        if (nowCompletedAll) {
                                            if (activeSection == 0 && !loggedPagiCompletion) {
                                                loggedPagiCompletion = true
                                                onDzikirTargetReached()
                                            } else if (activeSection == 1 && !loggedPetangCompletion) {
                                                loggedPetangCompletion = true
                                                onDzikirTargetReached()
                                            }
                                        }
                                    } else {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    }
                                } else {
                                    activeCounts[item.id] = 0
                                }
                            },
                            onShare = {
                                val shareText = "${item.title} (${item.repeatTarget}x)\n\n" +
                                    "${item.arabicText}\n\n" +
                                    "${item.latinText}\n\n" +
                                    "\"${item.translationId}\"\n(${item.source})"
                                val intent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, shareText)
                                }
                                context.startActivity(Intent.createChooser(intent, "Bagikan Dzikir"))
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DzikirCard(
    orderNumber: Int,
    item: DzikirPagiPetangItem,
    currentCount: Int,
    isDone: Boolean,
    border: BorderStroke,
    onTapCount: () -> Unit,
    onShare: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = if (isDone) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)
        } else {
            MaterialTheme.colorScheme.surface
        },
        border = if (isDone) {
            BorderStroke(1.1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.6f))
        } else {
            border
        },
        shadowElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("dzikir_card_${item.id}")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(
                            if (isDone) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.primaryContainer
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = orderNumber.toString(),
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = if (isDone) {
                            MaterialTheme.colorScheme.onPrimary
                        } else {
                            MaterialTheme.colorScheme.primary
                        }
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = "Dibaca ${item.repeatTarget}x",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                IconButton(onClick = onShare) {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = "Bagikan dzikir",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = item.title,
                fontFamily = PlayfairFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = item.arabicText,
                fontFamily = AmiriFontFamily,
                fontSize = 24.sp,
                lineHeight = 42.sp,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.End,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = item.latinText,
                fontSize = 13.sp,
                fontStyle = FontStyle.Italic,
                color = MaterialTheme.colorScheme.primary,
                lineHeight = 19.sp
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = item.translationId,
                fontSize = 13.5.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.88f),
                lineHeight = 20.sp
            )

            Spacer(modifier = Modifier.height(10.dp))

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Text(
                        text = item.benefitNote,
                        fontSize = 11.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 17.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = item.source,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = onTapCount,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isDone) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.primaryContainer
                    },
                    contentColor = if (isDone) {
                        MaterialTheme.colorScheme.onPrimary
                    } else {
                        MaterialTheme.colorScheme.primary
                    }
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("dzikir_tap_counter_${item.id}")
            ) {
                Icon(
                    imageVector = if (isDone) Icons.Rounded.CheckCircle else Icons.Rounded.TouchApp,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isDone) {
                        "Selesai ($currentCount/${item.repeatTarget}) • Ketuk untuk ulang"
                    } else {
                        "Hitung Bacaan: $currentCount / ${item.repeatTarget}"
                    },
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun TasbihDigitalContent(
    border: BorderStroke,
    onDzikirTargetReached: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    var selectedPhraseIndex by remember { mutableIntStateOf(0) }
    var targetCount by remember { mutableIntStateOf(33) }
    var count by remember { mutableIntStateOf(0) }
    var totalSessionCount by remember { mutableIntStateOf(0) }
    var loggedThisCycle by remember { mutableStateOf(false) }

    val activePhrase = tasbihPresets[selectedPhraseIndex]
    val progress = if (targetCount > 0) (count.toFloat() / targetCount.toFloat()).coerceIn(0f, 1f) else 1f
    val primaryColor = MaterialTheme.colorScheme.primary
    val trackBgColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = modifier
    ) {
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(tasbihPresets.size) { idx ->
                    val phrase = tasbihPresets[idx]
                    FilterChip(
                        selected = idx == selectedPhraseIndex,
                        onClick = {
                            selectedPhraseIndex = idx
                            count = 0
                            loggedThisCycle = false
                        },
                        label = { Text(phrase.title, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        )
                    )
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                border = border,
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(20.dp)
                ) {
                    Text(
                        text = activePhrase.arabic,
                        fontFamily = AmiriFontFamily,
                        fontSize = 30.sp,
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${activePhrase.title} • ${activePhrase.meaning}",
                        fontSize = 12.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    Box(
                        modifier = Modifier
                            .size(196.dp)
                            .clip(CircleShape)
                            .clickable {
                                val next = count + 1
                                totalSessionCount += 1
                                if (targetCount > 0 && next >= targetCount) {
                                    count = targetCount
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    if (!loggedThisCycle) {
                                        loggedThisCycle = true
                                        onDzikirTargetReached()
                                    }
                                } else {
                                    count = next
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                }
                            }
                            .testTag("tasbih_tap_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawArc(
                                color = trackBgColor,
                                startAngle = -90f,
                                sweepAngle = 360f,
                                useCenter = false,
                                style = Stroke(width = 12.dp.toPx(), cap = StrokeCap.Round)
                            )
                            drawArc(
                                color = primaryColor,
                                startAngle = -90f,
                                sweepAngle = 360f * progress,
                                useCenter = false,
                                style = Stroke(width = 12.dp.toPx(), cap = StrokeCap.Round)
                            )
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = count.toString(),
                                fontFamily = PlayfairFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 44.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (targetCount > 0) "dari $targetCount" else "Mode Bebas",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.TouchApp,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (targetCount > 0 && count >= targetCount) "Tercapai!" else "Ketuk",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        listOf(33 to "33x", 99 to "99x", 0 to "Bebas").forEach { (tgt, label) ->
                            FilterChip(
                                selected = targetCount == tgt,
                                onClick = {
                                    targetCount = tgt
                                    count = 0
                                    loggedThisCycle = false
                                },
                                label = { Text(label, fontSize = 12.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.primary
                                )
                            )
                        }
                        OutlinedButton(
                            onClick = {
                                count = 0
                                loggedThisCycle = false
                            },
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("tasbih_reset_button")
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = "Reset tasbih", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Reset", fontSize = 12.sp)
                        }
                    }

                    if (totalSessionCount > 0) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Total dzikir sesi ini: $totalSessionCount kali",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        item {
            Text(
                text = "Bacaan Tasbih Pilihan",
                fontFamily = PlayfairFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        items(tasbihPresets.size) { idx ->
            val phrase = tasbihPresets[idx]
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = border,
                shadowElevation = 1.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable {
                        selectedPhraseIndex = idx
                        count = 0
                        loggedThisCycle = false
                    }
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(14.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = phrase.title,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${phrase.meaning} • ${phrase.timing}",
                            fontSize = 11.5.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = phrase.arabic,
                        fontFamily = AmiriFontFamily,
                        fontSize = 20.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}
