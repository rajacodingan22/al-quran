package com.example.prayer

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Address
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import android.os.Build
import androidx.core.content.ContextCompat
import androidx.core.location.LocationManagerCompat
import androidx.core.os.CancellationSignal
import com.example.data.prayer.PrayerTimeCalculator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale
import java.util.TimeZone
import kotlin.coroutines.resume

data class DetectedLocationResult(
    val label: String,
    val nearestCityName: String,
    val latitude: Double,
    val longitude: Double,
    val utcOffsetHours: Int
)

object LocationDetector {

    fun hasLocationPermission(context: Context): Boolean {
        val coarse = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val fine = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        return coarse || fine
    }

    @SuppressLint("MissingPermission")
    suspend fun detectCurrentLocation(context: Context): Result<DetectedLocationResult> =
        withContext(Dispatchers.IO) {
            if (!hasLocationPermission(context)) {
                return@withContext Result.failure(
                    SecurityException("Izin lokasi belum diberikan.")
                )
            }

            val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
                ?: return@withContext Result.failure(IllegalStateException("Layanan lokasi tidak tersedia."))

            val bestLastKnown = getBestLastKnownLocation(lm)
            val freshLocation = withTimeoutOrNull(8000L) {
                fetchSingleLocation(context, lm)
            }

            val location = freshLocation ?: bestLastKnown
                ?: return@withContext Result.failure(
                    IllegalStateException("Lokasi tidak ditemukan. Pastikan GPS atau Lokasi perangkat aktif.")
                )

            val nearestCity = PrayerTimeCalculator.findNearestCity(location.latitude, location.longitude)
            val geocodedName = reverseGeocodeCityName(context, location.latitude, location.longitude)
            val label = geocodedName?.takeIf { it.isNotBlank() } ?: nearestCity.name
            val rawOffsetHours = (TimeZone.getDefault().getOffset(System.currentTimeMillis()) / 3_600_000)
            val utcOffset = if (rawOffsetHours in 7..9) rawOffsetHours else nearestCity.utcOffsetHours

            Result.success(
                DetectedLocationResult(
                    label = label,
                    nearestCityName = nearestCity.name,
                    latitude = location.latitude,
                    longitude = location.longitude,
                    utcOffsetHours = utcOffset
                )
            )
        }

    @SuppressLint("MissingPermission")
    private fun getBestLastKnownLocation(lm: LocationManager): Location? {
        val providers = listOf(
            LocationManager.NETWORK_PROVIDER,
            LocationManager.GPS_PROVIDER,
            LocationManager.PASSIVE_PROVIDER
        )
        var best: Location? = null
        for (provider in providers) {
            val loc = runCatching {
                if (lm.isProviderEnabled(provider)) lm.getLastKnownLocation(provider) else null
            }.getOrNull() ?: continue
            if (best == null || loc.time > best.time) {
                best = loc
            }
        }
        return best
    }

    @SuppressLint("MissingPermission")
    private suspend fun fetchSingleLocation(
        context: Context,
        lm: LocationManager
    ): Location? {
        val provider = when {
            runCatching { lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER) }.getOrDefault(false) ->
                LocationManager.NETWORK_PROVIDER
            runCatching { lm.isProviderEnabled(LocationManager.GPS_PROVIDER) }.getOrDefault(false) ->
                LocationManager.GPS_PROVIDER
            else -> return null
        }

        return suspendCancellableCoroutine { cont ->
            val cancellationSignal = CancellationSignal()
            cont.invokeOnCancellation { cancellationSignal.cancel() }
            try {
                LocationManagerCompat.getCurrentLocation(
                    lm,
                    provider,
                    cancellationSignal,
                    ContextCompat.getMainExecutor(context)
                ) { location ->
                    if (cont.isActive) {
                        cont.resume(location)
                    }
                }
            } catch (_: Exception) {
                if (cont.isActive) cont.resume(null)
            }
        }
    }

    private suspend fun reverseGeocodeCityName(
        context: Context,
        latitude: Double,
        longitude: Double
    ): String? {
        if (!Geocoder.isPresent()) return null
        val geocoder = Geocoder(context, Locale("id", "ID"))

        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            withTimeoutOrNull(3000L) {
                suspendCancellableCoroutine { cont ->
                    try {
                        geocoder.getFromLocation(latitude, longitude, 1, object : Geocoder.GeocodeListener {
                            override fun onGeocode(addresses: MutableList<Address>) {
                                val name = extractCityLabel(addresses.firstOrNull())
                                if (cont.isActive) cont.resume(name)
                            }

                            override fun onError(errorMessage: String?) {
                                if (cont.isActive) cont.resume(null)
                            }
                        })
                    } catch (_: Exception) {
                        if (cont.isActive) cont.resume(null)
                    }
                }
            }
        } else {
            runCatching {
                @Suppress("DEPRECATION")
                val addresses = geocoder.getFromLocation(latitude, longitude, 1)
                extractCityLabel(addresses?.firstOrNull())
            }.getOrNull()
        }
    }

    private fun extractCityLabel(address: Address?): String? {
        if (address == null) return null
        val raw = address.subAdminArea
            ?: address.locality
            ?: address.adminArea
            ?: return null
        return raw
            .replace("Kota ", "", ignoreCase = true)
            .replace("Kabupaten ", "", ignoreCase = true)
            .trim()
            .ifBlank { null }
    }
}
