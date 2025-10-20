package com.example.weather.utils

import android.content.Context
import androidx.compose.runtime.*
import kotlinx.coroutines.launch

/**
 * Location acquisition helper class
 * Simplifies location acquisition calls in Compose
 */
@Composable
fun rememberLocationHelper(context: Context): LocationHelper {
    return remember { LocationHelper(context) }
}

class LocationHelper(private val context: Context) {
    private val locationUtils = LocationUtils(context)

    /**
     * Get current location Compose state
     */
    @Composable
    fun getCurrentLocationState(): State<LocationResult?> {
        var locationResult by remember { mutableStateOf<LocationResult?>(null) }
        val scope = rememberCoroutineScope()

        LaunchedEffect(Unit) {
            if (locationUtils.hasLocationPermission() && locationUtils.isLocationEnabled()) {
                locationResult = locationUtils.getCurrentLocation()
            } else {
                locationResult = if (!locationUtils.hasLocationPermission()) {
                    LocationResult.PermissionDenied
                } else {
                    LocationResult.LocationDisabled
                }
            }
        }

        return remember { mutableStateOf(locationResult) }
    }

    /**
     * Get last known location
     */
    fun getLastKnownLocation(): LocationData? {
        return locationUtils.getLastKnownLocation()
    }

    /**
     * Check permission status
     */
    fun hasPermission(): Boolean = locationUtils.hasLocationPermission()

    /**
     * Check location service status
     */
    fun isLocationEnabled(): Boolean = locationUtils.isLocationEnabled()

    /**
     * Format coordinates
     */
    fun formatCoordinates(latitude: Double, longitude: Double): String {
        return locationUtils.formatCoordinates(latitude, longitude)
    }
}

/**
 * Example of using LocationUtils in ViewModel
 */
class WeatherLocationViewModel(private val context: Context) {
    private val locationUtils = LocationUtils(context)

    /**
     * Get current location for weather query
     */
    suspend fun getLocationForWeather(): LocationData? {
        return when (val result = locationUtils.getCurrentLocation()) {
            is LocationResult.Success -> result.location
            else -> {
                // If getting current location fails, try using last known location
                locationUtils.getLastKnownLocation()
            }
        }
    }

    /**
     * Check if location can be obtained
     */
    fun canGetLocation(): Boolean {
        return locationUtils.hasLocationPermission() && locationUtils.isLocationEnabled()
    }
}
