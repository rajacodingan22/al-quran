package com.example.ui.screens

import android.content.Intent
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
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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
import com.example.data.model.DoaItem
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.MintSageContainer
import com.example.ui.theme.PlayfairFontFamily
import com.example.ui.theme.SoftSageTint

private data class DzikirPhrase(
    val title: String,
    val arabic: String,
    val meaning: String,
    val timing: String
)

private val dzikirPresets = listOf(
    DzikirPhrase("Subhanallah", "سُبْحَانَ اللَّهِ", "Maha Suci Allah", "Tasbih (33x)"),
    DzikirPhrase("Alhamdulillah", "اَلْحَمْدُ لِلَّهِ", "Segala puji bagi Allah", "Tahmid (33x)"),
    DzikirPhrase("Allahu Akbar", "اَللَّهُ أَكْبَرُ", "Allah Maha Besar", "Takbir (33x)"),
    DzikirPhrase("Istighfar", "أَسْتَغْفِرُ اللَّهَ الْعَظِيمَ", "Aku memohon ampun kepada Allah Yang Maha Agung", "Pagi & Petang"),
    DzikirPhrase("Tahlil", "لَا إِلَٰهَ إِلَّا اللَّهُ", "Tiada Tuhan yang berhak disembah selain Allah", "Setiap Saat"),
    DzikirPhrase("Shalawat", "اَللَّهُمَّ صَلِّ عَلَى مُحَمَّدٍ", "Ya Allah, limpahkan shalawat kepada Nabi Muhammad", "Jumat & Harian")
)

@Composable
fun DoaHarianScreen(
    doas: List<DoaItem>,
    onBack: () -> Unit,
    onDzikirTargetReached: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var activeSection by remember { mutableIntStateOf(0) } // 0 = Doa Harian, 1 = Tasbih & Dzikir
    val categories = remember(doas) { listOf("Semua") + doas.map { it.category }.distinct() }
    var selectedCategory by remember { mutableStateOf("Semua") }
    val filtered = remember(doas, selectedCategory) {
        if (selectedCategory == "Semua") doas else doas.filter { it.category == selectedCategory }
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
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 2.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(bottom = 10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 8.dp)
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("doa_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Kembali",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (activeSection == 0) "Doa Harian" else "Tasbih & Dzikir",
                                fontFamily = PlayfairFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (activeSection == 0) {
                                    "Kumpulan doa harian dari Al-Qur'an & Hadits shahih"
                                } else {
                                    "Tasbih digital dengan getar lembut & dzikir harian"
                                },
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    // Primary 2-tab switch
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(horizontal = 16.dp)
                    ) {
                        FilterChip(
                            selected = activeSection == 0,
                            onClick = { activeSection = 0 },
                            label = { Text("Doa Harian", fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = Color.White
                            ),
                            modifier = Modifier.testTag("tab_doa_harian")
                        )
                        FilterChip(
                            selected = activeSection == 1,
                            onClick = { activeSection = 1 },
                            label = { Text("Tasbih & Dzikir", fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = Color.White
                            ),
                            modifier = Modifier.testTag("tab_tasbih_dzikir")
                        )
                    }

                    if (activeSection == 0) {
                        Spacer(modifier = Modifier.height(6.dp))
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(categories) { category ->
                                FilterChip(
                                    selected = category == selectedCategory,
                                    onClick = { selectedCategory = category },
                                    label = { Text(category, fontSize = 11.5.sp) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MintSageContainer,
                                        selectedLabelColor = ForestGreen
                                    )
                                )
                            }
                        }
                    }
                }
            }

            if (activeSection == 1) {
                TasbihAndDzikirContent(
                    onDzikirTargetReached = onDzikirTargetReached,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(filtered, key = { it.id }) { doa ->
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface,
                            shadowElevation = 2.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("doa_card_${doa.id}")
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = MintSageContainer
                                    ) {
                                        Text(
                                            text = doa.category,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.weight(1f))
                                    IconButton(
                                        onClick = {
                                            val shareText = "${doa.title}\n\n${doa.arabicText}\n\n${doa.latinText}\n\n\"${doa.translationId}\"\n(${doa.source})"
                                            val intent = Intent(Intent.ACTION_SEND).apply {
                                                type = "text/plain"
                                                putExtra(Intent.EXTRA_TEXT, shareText)
                                            }
                                            context.startActivity(Intent.createChooser(intent, "Bagikan Doa"))
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Share,
                                            contentDescription = "Bagikan doa",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }

                                Text(
                                    text = doa.title,
                                    fontFamily = PlayfairFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 17.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                Text(
                                    text = doa.arabicText,
                                    fontFamily = AmiriFontFamily,
                                    fontSize = 24.sp,
                                    lineHeight = 40.sp,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.End,
                                    modifier = Modifier.fillMaxWidth()
                                )

                                Spacer(modifier = Modifier.height(10.dp))

                                Text(
                                    text = doa.latinText,
                                    fontSize = 13.sp,
                                    fontStyle = FontStyle.Italic,
                                    color = MaterialTheme.colorScheme.primary,
                                    lineHeight = 19.sp
                                )

                                Spacer(modifier = Modifier.height(6.dp))

                                Text(
                                    text = doa.translationId,
                                    fontSize = 13.5.sp,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.88f),
                                    lineHeight = 20.sp
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                Text(
                                    text = "Sumber: ${doa.source}",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TasbihAndDzikirContent(
    onDzikirTargetReached: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    var selectedPhraseIndex by remember { mutableIntStateOf(0) }
    var targetCount by remember { mutableIntStateOf(33) } // 33, 99, or 0 for Bebas
    var count by remember { mutableIntStateOf(0) }
    var totalSessionCount by remember { mutableIntStateOf(0) }
    var loggedThisCycle by remember { mutableStateOf(false) }

    val activePhrase = dzikirPresets[selectedPhraseIndex]
    val progress = if (targetCount > 0) (count.toFloat() / targetCount.toFloat()).coerceIn(0f, 1f) else 1f
    val primaryColor = MaterialTheme.colorScheme.primary

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = modifier
    ) {
        // Phrase selector chips
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(dzikirPresets.size) { idx ->
                    val phrase = dzikirPresets[idx]
                    FilterChip(
                        selected = idx == selectedPhraseIndex,
                        onClick = {
                            selectedPhraseIndex = idx
                            count = 0
                            loggedThisCycle = false
                        },
                        label = { Text(phrase.title, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ForestGreen,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }
        }

        // Main Minimalist Tasbih Card
        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 3.dp,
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
                        color = ForestGreen,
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

                    // Circular Tapper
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
                                color = SoftSageTint,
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
                                    tint = ForestGreen,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (targetCount > 0 && count >= targetCount) "Tercapai!" else "Ketuk",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = ForestGreen
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    // Target Chips + Reset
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
                                    selectedContainerColor = MintSageContainer,
                                    selectedLabelColor = ForestGreen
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

        // Compact Dzikir Pagi / Petang reference cards
        item {
            Text(
                text = "Bacaan Dzikir Pilihan",
                fontFamily = PlayfairFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        items(dzikirPresets.size) { idx ->
            val phrase = dzikirPresets[idx]
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 1.5.dp,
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
                        color = ForestGreen
                    )
                }
            }
        }
    }
}

