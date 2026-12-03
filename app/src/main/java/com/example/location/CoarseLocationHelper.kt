package com.example.location

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import androidx.core.content.ContextCompat
import java.util.Locale

class CoarseLocationHelper(private val context: Context) {

    fun hasCoarseLocationPermission(): Boolean = ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.ACCESS_COARSE_LOCATION
    ) == PackageManager.PERMISSION_GRANTED

    @SuppressLint("MissingPermission")
    fun getApproximateLocationLabel(): String? {
        if (!hasCoarseLocationPermission()) return null
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return null

        val providers = listOf(
            LocationManager.NETWORK_PROVIDER,
            LocationManager.PASSIVE_PROVIDER,
            LocationManager.GPS_PROVIDER
        )

        var bestLocation: Location? = null
        for (provider in providers) {
            val candidate = runCatching { lm.getLastKnownLocation(provider) }.getOrNull()
            if (candidate != null && (bestLocation == null || candidate.time > bestLocation.time)) {
                bestLocation = candidate
            }
        }

        val loc = bestLocation ?: return null
        val lat = String.format(Locale.US, "%.4f", loc.latitude)
        val lon = String.format(Locale.US, "%.4f", loc.longitude)
        return "Approx location: https://maps.google.com/?q=$lat,$lon"
    }
}
