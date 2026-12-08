package com.example.util

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Address
import android.location.Geocoder
import android.net.Uri
import android.os.Build
import androidx.core.content.ContextCompat
import com.example.data.model.YemenCity
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.util.Locale
import kotlin.coroutines.resume
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

data class DetectedLocation(
    val latitude: Double,
    val longitude: Double,
    val cityTitle: String,
    val addressLabel: String
)

object LocationHelper {

    fun hasLocationPermission(context: Context): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
    }

    @SuppressLint("MissingPermission")
    suspend fun fetchCurrentLocation(context: Context): Result<DetectedLocation> {
        if (!hasLocationPermission(context)) {
            return Result.failure(SecurityException("صلاحية الموقع الجغرافي غير مفعلة"))
        }

        val fusedClient = LocationServices.getFusedLocationProviderClient(context)
        val location = suspendCancellableCoroutine<android.location.Location?> { cont ->
            val cts = CancellationTokenSource()
            cont.invokeOnCancellation { cts.cancel() }
            fusedClient.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, cts.token)
                .addOnSuccessListener { currentLoc ->
                    if (currentLoc != null) {
                        if (cont.isActive) cont.resume(currentLoc)
                    } else {
                        fusedClient.lastLocation
                            .addOnSuccessListener { lastLoc -> if (cont.isActive) cont.resume(lastLoc) }
                            .addOnFailureListener { if (cont.isActive) cont.resume(null) }
                    }
                }
                .addOnFailureListener {
                    fusedClient.lastLocation
                        .addOnSuccessListener { lastLoc -> if (cont.isActive) cont.resume(lastLoc) }
                        .addOnFailureListener { if (cont.isActive) cont.resume(null) }
                }
        }

        if (location == null) {
            return Result.failure(IllegalStateException("تعذر التقاط الإحداثيات الحالية، يرجى اختيار المدينة والحي يدوياً"))
        }

        val lat = location.latitude
        val lng = location.longitude
        val nearestCity = findNearestYemenCity(lat, lng)
        val geocoded = reverseGeocodeAddress(context, lat, lng)
            ?: "${nearestCity.titleAr} - إحداثيات GPS (${String.format(Locale.US, "%.4f", lat)}, ${String.format(Locale.US, "%.4f", lng)})"

        return Result.success(
            DetectedLocation(
                latitude = lat,
                longitude = lng,
                cityTitle = nearestCity.titleAr,
                addressLabel = geocoded
            )
        )
    }

    private suspend fun reverseGeocodeAddress(context: Context, lat: Double, lng: Double): String? =
        withContext(Dispatchers.IO) {
            try {
                if (!Geocoder.isPresent()) return@withContext null
                val geocoder = Geocoder(context, Locale("ar", "YE"))
                @Suppress("DEPRECATION")
                val results: List<Address>? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    suspendCancellableCoroutine<List<Address>?> { cont ->
                        geocoder.getFromLocation(lat, lng, 1) { list ->
                            if (cont.isActive) cont.resume(list)
                        }
                    }
                } else {
                    geocoder.getFromLocation(lat, lng, 1)
                }
                val address = results?.firstOrNull() ?: return@withContext null
                listOfNotNull(
                    address.locality ?: address.subAdminArea ?: address.adminArea,
                    address.thoroughfare ?: address.subLocality
                ).distinct().joinToString(" - ").ifBlank { null }
            } catch (_: Exception) {
                null
            }
        }

    fun findNearestYemenCity(lat: Double, lng: Double): YemenCity {
        return YemenCity.entries.minByOrNull { city ->
            distanceKm(lat, lng, city.latitude, city.longitude)
        } ?: YemenCity.SANAA
    }

    fun distanceKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val r = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2).pow(2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
            sin(dLon / 2).pow(2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return r * c
    }

    fun openInMaps(context: Context, latitude: Double, longitude: Double, label: String) {
        val encodedLabel = Uri.encode(label)
        val geoUri = Uri.parse("geo:$latitude,$longitude?q=$latitude,$longitude($encodedLabel)")
        val intent = Intent(Intent.ACTION_VIEW, geoUri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(intent)
        } catch (_: Exception) {
            val webUri = Uri.parse("https://maps.google.com/?q=$latitude,$longitude")
            val fallback = Intent(Intent.ACTION_VIEW, webUri).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            try {
                context.startActivity(fallback)
            } catch (_: Exception) {
                // No maps/browser app available
            }
        }
    }
}
