package com.example.weather.utils

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import androidx.core.app.ActivityCompat
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * Location Data
 */
data class LocationData(
    val latitude: Double,
    val longitude: Double,
    val accuracy: Float = 0f,
    val provider: String = ""
)

/**
 * Location Result
 */
sealed class LocationResult {
    data class Success(val location: LocationData) : LocationResult()
    data class Error(val message: String) : LocationResult()
    object PermissionDenied : LocationResult()
    object LocationDisabled : LocationResult()
}

/**
 * Location Utils
 * Provides the ability to obtain the current location of the device, supports GPS and network positioning
 */
class LocationUtils(private val context: Context) {

    private val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager

    companion object {
        private const val MIN_TIME_MS = 10000L
        private const val MIN_DISTANCE_M = 100f
    }

    /**
     * check Location Permissions
     */
    fun hasLocationPermission(): Boolean {
        return ActivityCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED ||
                ActivityCompat.checkSelfPermission(
                    context,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED
    }

    /**
     * check If Location Services Are Enabled
     */
    fun isLocationEnabled(): Boolean {
        return locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER) ||
                locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)
    }

    /**
     * get The Last Known Location
     */
    fun getLastKnownLocation(): LocationData? {
        if (!hasLocationPermission()) return null

        val providers = listOf(
            LocationManager.GPS_PROVIDER,
            LocationManager.NETWORK_PROVIDER,
            LocationManager.PASSIVE_PROVIDER
        )

        var bestLocation: Location? = null
        var bestProvider: String = ""

        for (provider in providers) {
            try {
                val location = locationManager.getLastKnownLocation(provider)
                if (location != null && (bestLocation == null || location.accuracy < bestLocation.accuracy)) {
                    bestLocation = location
                    bestProvider = provider
                }
            } catch (e: SecurityException) {
                // insufficient_permissions_ignore_this_provider
            }
        }

        return bestLocation?.let {
            LocationData(
                latitude = it.latitude,
                longitude = it.longitude,
                accuracy = it.accuracy,
                provider = bestProvider
            )
        }
    }

    /**
     * get Current Location One Time
     */
    suspend fun getCurrentLocation(): LocationResult = suspendCancellableCoroutine { continuation ->
        if (!hasLocationPermission()) {
            continuation.resume(LocationResult.PermissionDenied)
            return@suspendCancellableCoroutine
        }

        if (!isLocationEnabled()) {
            continuation.resume(LocationResult.LocationDisabled)
            return@suspendCancellableCoroutine
        }

        val locationListener = object : LocationListener {
            override fun onLocationChanged(location: Location) {
                locationManager.removeUpdates(this)
                val locationData = LocationData(
                    latitude = location.latitude,
                    longitude = location.longitude,
                    accuracy = location.accuracy,
                    provider = location.provider ?: ""
                )
                continuation.resume(LocationResult.Success(locationData))
            }

            override fun onProviderEnabled(provider: String) {}
            override fun onProviderDisabled(provider: String) {}
            override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
        }

        continuation.invokeOnCancellation {
            try {
                locationManager.removeUpdates(locationListener)
            } catch (e: SecurityException) {
                // insufficient_permissions_ignore_this_provider
            }
        }

        try {
            val lastKnownLocation = getLastKnownLocation()
            if (lastKnownLocation != null && lastKnownLocation.accuracy < 100) {
                continuation.resume(LocationResult.Success(lastKnownLocation))
                return@suspendCancellableCoroutine
            }

            val providers = listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER)
            var hasRequested = false

            for (provider in providers) {
                if (locationManager.isProviderEnabled(provider)) {
                    locationManager.requestLocationUpdates(
                        provider,
                        MIN_TIME_MS,
                        MIN_DISTANCE_M,
                        locationListener
                    )
                    hasRequested = true
                }
            }

            if (!hasRequested) {
                continuation.resume(LocationResult.Error("no_location_providers_are_available"))
            }
        } catch (e: SecurityException) {
            continuation.resume(LocationResult.PermissionDenied)
        } catch (e: Exception) {
            continuation.resume(LocationResult.Error(e.message ?: "failed_to_get_the_location"))
        }
    }

    /**
     * Continuously Listen to Position Changes (Flow Method)
     */
    fun getLocationUpdates(): Flow<LocationResult> = callbackFlow {
        if (!hasLocationPermission()) {
            trySend(LocationResult.PermissionDenied)
            close()
            return@callbackFlow
        }

        if (!isLocationEnabled()) {
            trySend(LocationResult.LocationDisabled)
            close()
            return@callbackFlow
        }

        val locationListener = object : LocationListener {
            override fun onLocationChanged(location: Location) {
                val locationData = LocationData(
                    latitude = location.latitude,
                    longitude = location.longitude,
                    accuracy = location.accuracy,
                    provider = location.provider ?: ""
                )
                trySend(LocationResult.Success(locationData))
            }

            override fun onProviderEnabled(provider: String) {}
            override fun onProviderDisabled(provider: String) {}
            override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
        }

        try {
            val providers = listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER)
            var hasRequested = false

            for (provider in providers) {
                if (locationManager.isProviderEnabled(provider)) {
                    locationManager.requestLocationUpdates(
                        provider,
                        MIN_TIME_MS,
                        MIN_DISTANCE_M,
                        locationListener
                    )
                    hasRequested = true
                }
            }

            if (!hasRequested) {
                trySend(LocationResult.Error("no_location_providers_are_available"))
                close()
            }
        } catch (e: SecurityException) {
            trySend(LocationResult.PermissionDenied)
            close()
        } catch (e: Exception) {
            trySend(LocationResult.Error(e.message ?: "failed_to_get_the_location"))
            close()
        }

        awaitClose {
            try {
                locationManager.removeUpdates(locationListener)
            } catch (e: SecurityException) {
                // Ignore permission exception
            }
        }
    }

    /**
     * Calculate the distance between two points in meters
     */
    fun calculateDistance(
        lat1: Double,
        lon1: Double,
        lat2: Double,
        lon2: Double
    ): Float {
        val results = FloatArray(1)
        Location.distanceBetween(lat1, lon1, lat2, lon2, results)
        return results[0]
    }

    /**
     * format The Coordinate Display
     */
    fun formatCoordinates(latitude: Double, longitude: Double): String {
        return String.format("%.6f, %.6f", latitude, longitude)
    }
}
