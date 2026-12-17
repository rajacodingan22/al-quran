package com.example.ui.screens

import android.Manifest
import android.app.AlarmManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.RadioButtonChecked
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.StopCircle
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.data.model.PrayerName
import com.example.data.model.PrayerReminderMode
import com.example.data.model.PrayerSchedule
import com.example.data.model.PrayerTimeItem
import com.example.data.model.UserPreferences
import com.example.data.prayer.PrayerTimeCalculator
import com.example.prayer.LocationDetector
import com.example.ui.NextPrayerInfo
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.MintSageContainer
import com.example.ui.theme.PlayfairFontFamily
import com.example.ui.theme.SoftSageTint
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

@Composable
fun JadwalSholatScreen(
    schedule: PrayerSchedule,
    nextPrayer: NextPrayerInfo?,
    preferences: UserPreferences,
    activeAdzanPrayer: String?,
    onBack: () -> Unit,
    onSelectCity: (String) -> Unit,
    onTogglePrayerReminder: (PrayerName, Boolean) -> Unit,
    onToggleAdzanSound: (Boolean) -> Unit,
    onSelectAdzanVoice: (String) -> Unit,
    onTestAdzan: () -> Unit,
    onStopAdzan: () -> Unit,
    isDetectingLocation: Boolean = false,
    onDetectLocation: () -> Unit = {},
    onSelectPrayerMode: (PrayerName, PrayerReminderMode) -> Unit = { prayer, mode ->
        onTogglePrayerReminder(prayer, mode != PrayerReminderMode.OFF)
    },
    onRefreshAlarms: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var showCityDialog by remember { mutableStateOf(false) }
    var selectedSection by remember { mutableIntStateOf(0) } // 0 = Jadwal, 1 = Arah Kiblat
    var modePickerItem by remember { mutableStateOf<PrayerTimeItem?>(null) }
    val hairlineBorder = BorderStroke(0.9.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))

    var hasNotifPermission by remember {
        mutableStateOf(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
            } else {
                true
            }
        )
    }

    val notifPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotifPermission = granted
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onDetectLocation()
        }
    }

    val triggerAutoLocation: () -> Unit = {
        if (LocationDetector.hasLocationPermission(context)) {
            onDetectLocation()
        } else {
            locationPermissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
        }
    }

    var canScheduleExactAlarms by remember {
        mutableStateOf(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val am = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager
                am?.canScheduleExactAlarms() ?: true
            } else {
                true
            }
        )
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    hasNotifPermission = ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.POST_NOTIFICATIONS
                    ) == PackageManager.PERMISSION_GRANTED
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    val am = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager
                    val exactNow = am?.canScheduleExactAlarms() ?: true
                    if (exactNow && !canScheduleExactAlarms) {
                        onRefreshAlarms()
                    }
                    canScheduleExactAlarms = exactNow
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    modePickerItem?.let { targetItem ->
        AlertDialog(
            onDismissRequest = { modePickerItem = null },
            title = {
                Text(
                    text = "Pengingat Sholat ${targetItem.prayer.displayName}",
                    fontFamily = PlayfairFontFamily,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    PrayerReminderMode.entries.forEach { mode ->
                        val isSelected = targetItem.reminderMode == mode
                        val modeIcon = when (mode) {
                            PrayerReminderMode.ADZAN -> Icons.Rounded.VolumeUp
                            PrayerReminderMode.NOTIFICATION -> Icons.Rounded.NotificationsActive
                            PrayerReminderMode.OFF -> Icons.Rounded.NotificationsOff
                        }
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                            },
                            border = if (isSelected) {
                                BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary)
                            } else {
                                null
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    if (mode != PrayerReminderMode.OFF &&
                                        !hasNotifPermission &&
                                        Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                                    ) {
                                        notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    }
                                    onSelectPrayerMode(targetItem.prayer, mode)
                                    modePickerItem = null
                                }
                                .testTag("mode_option_${targetItem.prayer.name}_${mode.name}")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(12.dp)
                            ) {
                                Icon(
                                    imageVector = modeIcon,
                                    contentDescription = null,
                                    tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = mode.label,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 14.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = mode.description,
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        lineHeight = 15.sp
                                    )
                                }
                                Icon(
                                    imageVector = if (isSelected) Icons.Rounded.RadioButtonChecked else Icons.Rounded.RadioButtonUnchecked,
                                    contentDescription = null,
                                    tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { modePickerItem = null }) {
                    Text("Tutup")
                }
            }
        )
    }

    if (showCityDialog) {
        var cityQuery by remember { mutableStateOf("") }
        val filteredCities = remember(cityQuery) {
            if (cityQuery.isBlank()) PrayerTimeCalculator.indonesianCities
            else PrayerTimeCalculator.indonesianCities.filter {
                it.name.contains(cityQuery, ignoreCase = true) ||
                    it.province.contains(cityQuery, ignoreCase = true)
            }
        }
        AlertDialog(
            onDismissRequest = { showCityDialog = false },
            title = {
                Text(
                    text = "Pilih Lokasi Jadwal",
                    fontFamily = PlayfairFontFamily,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(modifier = Modifier.height(380.dp)) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(enabled = !isDetectingLocation) {
                                triggerAutoLocation()
                                showCityDialog = false
                            }
                            .testTag("dialog_detect_gps_button")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                        ) {
                            if (isDetectingLocation) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.MyLocation,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Deteksi Lokasi Otomatis (GPS)",
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "Sesuaikan jadwal sholat & kiblat dengan posisi Anda",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = cityQuery,
                        onValueChange = { cityQuery = it },
                        placeholder = { Text("Cari kota Indonesia...") },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        items(filteredCities, key = { it.name }) { city ->
                            val isSelected = !schedule.isAutoDetectedLocation &&
                                city.name.equals(schedule.city.name, ignoreCase = true)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isSelected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent)
                                    .clickable {
                                        onSelectCity(city.name)
                                        showCityDialog = false
                                    }
                                    .padding(horizontal = 12.dp, vertical = 10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.LocationOn,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = city.name,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 14.sp
                                    )
                                    Text(
                                        text = city.province,
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showCityDialog = false }) {
                    Text("Tutup")
                }
            }
        )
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
            // Top Bar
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
                            modifier = Modifier.testTag("jadwal_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Kembali",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (selectedSection == 0) "Jadwal Sholat" else "Arah Kiblat",
                                fontFamily = PlayfairFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${schedule.city.name} • ${if (schedule.isAutoDetectedLocation) "GPS Otomatis" else "Kemenag RI"}",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(
                            onClick = triggerAutoLocation,
                            enabled = !isDetectingLocation,
                            modifier = Modifier.testTag("gps_detect_button")
                        ) {
                            if (isDetectingLocation) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.MyLocation,
                                    contentDescription = "Deteksi lokasi GPS otomatis",
                                    tint = if (schedule.isAutoDetectedLocation) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { showCityDialog = true }
                                .testTag("pick_city_button")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.LocationOn,
                                    contentDescription = "Pilih kota",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = schedule.city.name,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(horizontal = 16.dp)
                    ) {
                        FilterChip(
                            selected = selectedSection == 0,
                            onClick = { selectedSection = 0 },
                            leadingIcon = {
                                Icon(
                                    Icons.Rounded.Schedule,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            label = { Text("Jadwal Sholat", fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = Color.White,
                                selectedLeadingIconColor = Color.White
                            ),
                            modifier = Modifier.testTag("tab_jadwal_sholat")
                        )
                        FilterChip(
                            selected = selectedSection == 1,
                            onClick = { selectedSection = 1 },
                            leadingIcon = {
                                Icon(
                                    Icons.Rounded.Explore,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            label = { Text("Arah Kiblat", fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = Color.White,
                                selectedLeadingIconColor = Color.White
                            ),
                            modifier = Modifier.testTag("tab_arah_kiblat")
                        )
                    }
                }
            }

            if (selectedSection == 1) {
                QiblaCompassSection(
                    cityName = schedule.city.name,
                    province = schedule.city.province,
                    latitude = schedule.city.latitude,
                    longitude = schedule.city.longitude,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                // Active Adzan Stop Banner
                if (activeAdzanPrayer != null) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = Color(0xFF133320),
                            shadowElevation = 4.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(14.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.VolumeUp,
                                    contentDescription = null,
                                    tint = MintSageContainer,
                                    modifier = Modifier.size(28.dp)
                                )
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(horizontal = 12.dp)
                                ) {
                                    Text(
                                        text = "Adzan $activeAdzanPrayer Sedang Berkumandang",
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        fontSize = 14.sp
                                    )
                                    Text(
                                        text = "Ketuk Hentikan untuk mematikan suara adzan",
                                        color = Color.White.copy(alpha = 0.8f),
                                        fontSize = 11.sp
                                    )
                                }
                                Button(
                                    onClick = onStopAdzan,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color.White,
                                        contentColor = ForestGreen
                                    ),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.testTag("stop_adzan_button")
                                ) {
                                    Icon(Icons.Rounded.StopCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Hentikan", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                // Exact Alarm Banner on Android 12+ if restricted
                if (!canScheduleExactAlarms && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = hairlineBorder,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(14.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Alarm,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(horizontal = 10.dp)
                                ) {
                                    Text(
                                        text = "Aktifkan Alarm Tepat Waktu",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Agar adzan tepat waktu meski aplikasi ditutup.",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                OutlinedButton(
                                    onClick = {
                                        val intent = Intent(
                                            Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                                            Uri.parse("package:${context.packageName}")
                                        )
                                        runCatching { context.startActivity(intent) }
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text("Izinkan", fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }

                // Notification Permission Banner if denied on Android 13+
                if (!hasNotifPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(14.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.NotificationsActive,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(horizontal = 10.dp)
                                ) {
                                    Text(
                                        text = "Izinkan Notifikasi Pengingat",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = "Agar notifikasi dan suara adzan muncul tepat waktu.",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                                Button(
                                    onClick = {
                                        notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text("Izinkan", fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }

                // Hero Next Prayer Countdown Card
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
                                        colors = listOf(ForestGreen, Color(0xFF285F3F))
                                    )
                                )
                                .padding(20.dp)
                        ) {
                            Column {
                                Text(
                                    text = schedule.dateDisplay + if (schedule.hijriDateDisplay.isNotBlank()) " • ${schedule.hijriDateDisplay}" else "",
                                    fontSize = 12.sp,
                                    color = Color.White.copy(alpha = 0.84f)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                if (nextPrayer != null) {
                                    Text(
                                        text = "Menuju Sholat ${nextPrayer.prayer.displayName}${if (nextPrayer.isTomorrow) " (Besok)" else ""}",
                                        fontFamily = PlayfairFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 22.sp,
                                        color = Color.White
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Row(verticalAlignment = Alignment.Bottom) {
                                        Text(
                                            text = nextPrayer.countdownText,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 32.sp,
                                            color = MintSageContainer
                                        )
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Text(
                                            text = "Pukul ${nextPrayer.time24}",
                                            fontSize = 14.sp,
                                            color = Color.White.copy(alpha = 0.9f),
                                            modifier = Modifier.padding(bottom = 6.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(14.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Button(
                                        onClick = {
                                            if (!hasNotifPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                                notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                            }
                                            onTestAdzan()
                                        },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = Color.White,
                                            contentColor = ForestGreen
                                        ),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.testTag("test_adzan_button")
                                    ) {
                                        Icon(Icons.Rounded.VolumeUp, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Uji Suara Adzan & Pengingat", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }
                        }
                    }
                }

                // Prayer Times List
                items(schedule.times, key = { it.prayer.name }) { item ->
                    val isNext = nextPrayer?.prayer == item.prayer
                    val mode = item.reminderMode
                    val modeIcon = when (mode) {
                        PrayerReminderMode.ADZAN -> Icons.Rounded.VolumeUp
                        PrayerReminderMode.NOTIFICATION -> Icons.Rounded.NotificationsActive
                        PrayerReminderMode.OFF -> Icons.Rounded.NotificationsOff
                    }
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (isNext) {
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f)
                        } else {
                            MaterialTheme.colorScheme.surface
                        },
                        border = if (isNext) {
                            BorderStroke(1.1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.6f))
                        } else {
                            hairlineBorder
                        },
                        shadowElevation = if (isNext) 2.dp else 1.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .then(
                                if (item.isReminderSupported) {
                                    Modifier.clickable { modePickerItem = item }
                                } else {
                                    Modifier
                                }
                            )
                            .testTag("prayer_row_${item.prayer.name}")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isNext) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.primaryContainer
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (item.prayer == PrayerName.TERBIT) Icons.Rounded.WbSunny else Icons.Rounded.Schedule,
                                    contentDescription = null,
                                    tint = if (isNext) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(horizontal = 12.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = item.prayer.displayName,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = item.prayer.arabicName,
                                        fontFamily = AmiriFontFamily,
                                        fontSize = 16.sp,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Text(
                                    text = when {
                                        !item.isReminderSupported -> "Waktu matahari terbit"
                                        mode == PrayerReminderMode.ADZAN -> "Adzan penuh aktif"
                                        mode == PrayerReminderMode.NOTIFICATION -> "Notifikasi & getar saja"
                                        else -> "Pengingat nonaktif"
                                    },
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Text(
                                text = item.time24,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = if (isNext) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(end = 8.dp)
                            )

                            if (item.isReminderSupported) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = when (mode) {
                                        PrayerReminderMode.ADZAN -> MaterialTheme.colorScheme.primary
                                        PrayerReminderMode.NOTIFICATION -> MaterialTheme.colorScheme.primaryContainer
                                        PrayerReminderMode.OFF -> MaterialTheme.colorScheme.surfaceVariant
                                    },
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { modePickerItem = item }
                                        .testTag("toggle_prayer_${item.prayer.name}")
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                                    ) {
                                        Icon(
                                            imageVector = modeIcon,
                                            contentDescription = "Ubah mode pengingat ${item.prayer.displayName}",
                                            tint = when (mode) {
                                                PrayerReminderMode.ADZAN -> MaterialTheme.colorScheme.onPrimary
                                                PrayerReminderMode.NOTIFICATION -> MaterialTheme.colorScheme.primary
                                                PrayerReminderMode.OFF -> MaterialTheme.colorScheme.onSurfaceVariant
                                            },
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = mode.shortLabel,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = when (mode) {
                                                PrayerReminderMode.ADZAN -> MaterialTheme.colorScheme.onPrimary
                                                PrayerReminderMode.NOTIFICATION -> MaterialTheme.colorScheme.primary
                                                PrayerReminderMode.OFF -> MaterialTheme.colorScheme.onSurfaceVariant
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Adzan Sound Settings Card
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        shadowElevation = 2.dp,
                        border = hairlineBorder,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Suara Adzan Otomatis",
                                        fontFamily = PlayfairFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 17.sp
                                    )
                                    Text(
                                        text = "Diputar lewat jalur Alarm tepat waktu (tetap terdengar walau media senyap)",
                                        fontSize = 11.5.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Switch(
                                    checked = preferences.adzanSoundEnabled,
                                    onCheckedChange = onToggleAdzanSound,
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = Color.White,
                                        checkedTrackColor = MaterialTheme.colorScheme.primary
                                    )
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "Pilihan Suara Adzan",
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(6.dp))

                            PrayerTimeCalculator.adzanVoices.forEach { voice ->
                                val selected = voice.id == preferences.selectedAdzanId
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { onSelectAdzanVoice(voice.id) }
                                        .padding(vertical = 8.dp, horizontal = 4.dp)
                                ) {
                                    Icon(
                                        imageVector = if (selected) Icons.Rounded.RadioButtonChecked else Icons.Rounded.RadioButtonUnchecked,
                                        contentDescription = null,
                                        tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(voice.name, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                                        Text(voice.origin, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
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

@Composable
private fun QiblaCompassSection(
    cityName: String,
    province: String,
    latitude: Double,
    longitude: Double,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current

    val qiblaBearing = remember(latitude, longitude) {
        calculateQiblaBearing(latitude, longitude)
    }
    val distanceKm = remember(latitude, longitude) {
        calculateDistanceToKaabahKm(latitude, longitude)
    }

    var smoothedAzimuth by remember { mutableFloatStateOf(0f) }
    var sensorAvailable by remember { mutableStateOf(true) }
    var wasAligned by remember { mutableStateOf(false) }

    DisposableEffect(context) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val rotationSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        val accelSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val magSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)

        if (sensorManager == null || (rotationSensor == null && (accelSensor == null || magSensor == null))) {
            sensorAvailable = false
            onDispose { }
        } else {
            val gravity = FloatArray(3)
            val geomagnetic = FloatArray(3)
            var hasGravity = false
            var hasGeo = false
            var smoothSin = 0.0
            var smoothCos = 1.0
            var initialized = false

            val listener = object : SensorEventListener {
                override fun onSensorChanged(event: SensorEvent) {
                    val azimuthRad: Float? = when (event.sensor.type) {
                        Sensor.TYPE_ROTATION_VECTOR -> {
                            val rotMatrix = FloatArray(9)
                            val orientation = FloatArray(3)
                            SensorManager.getRotationMatrixFromVector(rotMatrix, event.values)
                            SensorManager.getOrientation(rotMatrix, orientation)
                            orientation[0]
                        }
                        Sensor.TYPE_ACCELEROMETER -> {
                            System.arraycopy(event.values, 0, gravity, 0, 3)
                            hasGravity = true
                            if (hasGeo) {
                                val r = FloatArray(9)
                                val i = FloatArray(9)
                                val orientation = FloatArray(3)
                                if (SensorManager.getRotationMatrix(r, i, gravity, geomagnetic)) {
                                    SensorManager.getOrientation(r, orientation)
                                    orientation[0]
                                } else null
                            } else null
                        }
                        Sensor.TYPE_MAGNETIC_FIELD -> {
                            System.arraycopy(event.values, 0, geomagnetic, 0, 3)
                            hasGeo = true
                            if (hasGravity) {
                                val r = FloatArray(9)
                                val i = FloatArray(9)
                                val orientation = FloatArray(3)
                                if (SensorManager.getRotationMatrix(r, i, gravity, geomagnetic)) {
                                    SensorManager.getOrientation(r, orientation)
                                    orientation[0]
                                } else null
                            } else null
                        }
                        else -> null
                    }

                    if (azimuthRad != null) {
                        val s = sin(azimuthRad.toDouble())
                        val c = cos(azimuthRad.toDouble())
                        if (!initialized) {
                            smoothSin = s
                            smoothCos = c
                            initialized = true
                        } else {
                            val alpha = 0.16
                            smoothSin += alpha * (s - smoothSin)
                            smoothCos += alpha * (c - smoothCos)
                        }
                        val deg = ((Math.toDegrees(atan2(smoothSin, smoothCos)) + 360.0) % 360.0).toFloat()
                        smoothedAzimuth = deg
                    }
                }

                override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
            }

            if (rotationSensor != null) {
                sensorManager.registerListener(listener, rotationSensor, SensorManager.SENSOR_DELAY_UI)
            } else {
                sensorManager.registerListener(listener, accelSensor, SensorManager.SENSOR_DELAY_UI)
                sensorManager.registerListener(listener, magSensor, SensorManager.SENSOR_DELAY_UI)
            }

            onDispose {
                sensorManager.unregisterListener(listener)
            }
        }
    }

    val rawDiff = ((qiblaBearing - smoothedAzimuth + 540f) % 360f) - 180f
    val isAligned = sensorAvailable && abs(rawDiff) <= 5f

    LaunchedEffect(isAligned) {
        if (isAligned && !wasAligned) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        }
        wasAligned = isAligned
    }

    val primaryColor = MaterialTheme.colorScheme.primary
    val surfaceColor = MaterialTheme.colorScheme.surface
    val mutedColor = MaterialTheme.colorScheme.onSurfaceVariant

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = surfaceColor,
                shadowElevation = 2.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("qibla_compass_card")
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(20.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isAligned) ForestGreen else MintSageContainer
                    ) {
                        Text(
                            text = when {
                                !sensorAvailable -> "Sensor kompas tidak tersedia — Kiblat ${qiblaBearing.roundToInt()}° dari Utara"
                                isAligned -> "Menghadap Kiblat • Lurus ke Ka'bah"
                                rawDiff > 0f -> "Putar ke kanan ${abs(rawDiff).roundToInt()}°"
                                else -> "Putar ke kiri ${abs(rawDiff).roundToInt()}°"
                            },
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isAligned) Color.White else ForestGreen,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(22.dp))

                    Box(
                        modifier = Modifier.size(240.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val cx = size.width / 2f
                            val cy = size.height / 2f
                            val radius = size.minDimension / 2f - 10f

                            // Outer ring
                            drawCircle(
                                color = if (isAligned) ForestGreen else primaryColor.copy(alpha = 0.25f),
                                radius = radius,
                                style = Stroke(width = if (isAligned) 6f else 3f)
                            )
                            drawCircle(
                                color = SoftSageTint.copy(alpha = 0.45f),
                                radius = radius - 16f
                            )

                            // Rotating compass rose + Qibla needle
                            val dialRotation = if (sensorAvailable) -smoothedAzimuth else 0f
                            rotate(degrees = dialRotation, pivot = Offset(cx, cy)) {
                                // Tick marks every 30 degrees
                                for (deg in 0 until 360 step 30) {
                                    rotate(degrees = deg.toFloat(), pivot = Offset(cx, cy)) {
                                        val isNorth = deg == 0
                                        drawLine(
                                            color = if (isNorth) Color(0xFFC6453D) else primaryColor.copy(alpha = 0.45f),
                                            start = Offset(cx, cy - radius + 6f),
                                            end = Offset(cx, cy - radius + if (isNorth) 22f else 15f),
                                            strokeWidth = if (isNorth) 5f else 2.5f,
                                            cap = StrokeCap.Round
                                        )
                                    }
                                }

                                // Qibla pointer at qiblaBearing
                                rotate(degrees = qiblaBearing, pivot = Offset(cx, cy)) {
                                    drawLine(
                                        color = ForestGreen,
                                        start = Offset(cx, cy + 28f),
                                        end = Offset(cx, cy - radius + 24f),
                                        strokeWidth = 8f,
                                        cap = StrokeCap.Round
                                    )
                                    val arrowHead = Path().apply {
                                        moveTo(cx, cy - radius + 12f)
                                        lineTo(cx - 14f, cy - radius + 40f)
                                        lineTo(cx + 14f, cy - radius + 40f)
                                        close()
                                    }
                                    drawPath(arrowHead, color = ForestGreen)
                                }
                            }

                            // Center Ka'bah dot
                            drawCircle(
                                color = if (isAligned) ForestGreen else Color(0xFF1F2A22),
                                radius = 12f,
                                center = Offset(cx, cy)
                            )
                            drawCircle(
                                color = Color(0xFFD6B25E),
                                radius = 6f,
                                center = Offset(cx, cy)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = SoftSageTint.copy(alpha = 0.65f),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(12.dp)
                            ) {
                                Text("Sudut Kiblat", fontSize = 11.sp, color = mutedColor)
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "${qiblaBearing.roundToInt()}° Barat Laut",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = ForestGreen
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = SoftSageTint.copy(alpha = 0.65f),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(12.dp)
                            ) {
                                Text("Jarak ke Ka'bah", fontSize = 11.sp, color = mutedColor)
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "${distanceKm.roundToInt()} km",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = ForestGreen
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "$cityName, $province • Pegang ponsel datar jauh dari logam/magnet",
                        fontSize = 11.sp,
                        color = mutedColor,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

private fun calculateQiblaBearing(latDeg: Double, lonDeg: Double): Float {
    val kaabahLat = Math.toRadians(21.422487)
    val kaabahLon = Math.toRadians(39.826206)
    val lat = Math.toRadians(latDeg)
    val lon = Math.toRadians(lonDeg)
    val dLon = kaabahLon - lon
    val y = sin(dLon)
    val x = cos(lat) * tan(kaabahLat) - sin(lat) * cos(dLon)
    val bearing = (Math.toDegrees(atan2(y, x)) + 360.0) % 360.0
    return bearing.toFloat()
}

private fun calculateDistanceToKaabahKm(latDeg: Double, lonDeg: Double): Double {
    val earthRadiusKm = 6371.0
    val dLat = Math.toRadians(21.422487 - latDeg)
    val dLon = Math.toRadians(39.826206 - lonDeg)
    val a = sin(dLat / 2) * sin(dLat / 2) +
        cos(Math.toRadians(latDeg)) * cos(Math.toRadians(21.422487)) *
        sin(dLon / 2) * sin(dLon / 2)
    val c = 2 * atan2(sqrt(a), sqrt(1 - a))
    return earthRadiusKm * c
}

