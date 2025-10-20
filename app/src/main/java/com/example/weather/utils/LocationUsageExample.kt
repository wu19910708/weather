package com.example.weather.utils

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

/**
 * LocationUtils usage example
 * Shows how to call location utility class in Compose UI
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LocationUsageExample() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    
    // State management
    var locationUtils by remember { mutableStateOf<LocationUtils?>(null) }
    var currentLocation by remember { mutableStateOf<LocationData?>(null) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var hasPermission by remember { mutableStateOf(false) }

    // Function to get current location
    fun getCurrentLocation(
        utils: LocationUtils?,
        currentLoc: LocationData?,
        loading: Boolean,
        error: String?
    ) {
        if (utils == null) return

        scope.launch {
            isLoading = true
            errorMessage = null

            when (val result = utils.getCurrentLocation()) {
                is LocationResult.Success -> {
                    currentLocation = result.location
                    errorMessage = null
                }
                is LocationResult.Error -> {
                    errorMessage = result.message
                }
                is LocationResult.PermissionDenied -> {
                    errorMessage = "Location permission denied"
                }
                is LocationResult.LocationDisabled -> {
                    errorMessage = "Location services not enabled"
                }
            }
            isLoading = false
        }
    }

    // Initialize LocationUtils
    LaunchedEffect(context) {
        locationUtils = LocationUtils(context)
        hasPermission = locationUtils?.hasLocationPermission() ?: false
    }

    // Permission request launcher
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        hasPermission = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        
        if (hasPermission) {
            // Automatically get location after permission is granted
            scope.launch {
                getCurrentLocation(utils = locationUtils,
                    currentLoc = currentLocation,
                    loading = isLoading,
                    error = errorMessage)
            }
        }
    }

    // Get last known location
    fun getLastKnownLocation() {
        val lastLocation = locationUtils?.getLastKnownLocation()
        if (lastLocation != null) {
            currentLocation = lastLocation
            errorMessage = null
        } else {
            errorMessage = "No last known location"
        }
    }

    // Request location permission
    fun requestLocationPermission() {
        permissionLauncher.launch(
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Location Getting Example",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        // Permission status display
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = if (hasPermission) 
                    MaterialTheme.colorScheme.primaryContainer 
                else 
                    MaterialTheme.colorScheme.errorContainer
            )
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = "Permission Status",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (hasPermission) "✅ Authorized" else "❌ Not Authorized",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        // Location information display
        if (currentLocation != null) {
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "Current Location",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Latitude: ${currentLocation!!.latitude}")
                    Text("Longitude: ${currentLocation!!.longitude}")
                    Text("Accuracy: ${currentLocation!!.accuracy}m")
                    Text("Provider: ${currentLocation!!.provider}")
                    Text("Formatted: ${locationUtils?.formatCoordinates(
                        currentLocation!!.latitude, 
                        currentLocation!!.longitude
                    )}")
                }
            }
        }

        // Error message display
        if (errorMessage != null) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer
                )
            ) {
                Text(
                    text = "Error: $errorMessage",
                    modifier = Modifier.padding(16.dp),
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
            }
        }

        // Button group
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (!hasPermission) {
                Button(
                    onClick = { requestLocationPermission() },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Request Location Permission")
                }
            } else {
                Button(
                    onClick = { 
                        getCurrentLocation(locationUtils, currentLocation, isLoading, errorMessage)
                    },
                    enabled = !isLoading,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    Text(if (isLoading) "Getting..." else "Get Current Location")
                }

                OutlinedButton(
                    onClick = { getLastKnownLocation() },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Get Last Known Location")
                }
            }
        }
    }
}

/**
 * Example of continuously monitoring location changes
 */
@Composable
fun LocationTrackingExample() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    
    var locationUtils by remember { mutableStateOf<LocationUtils?>(null) }
    var isTracking by remember { mutableStateOf(false) }
    var trackedLocation by remember { mutableStateOf<LocationData?>(null) }
    var trackingError by remember { mutableStateOf<String?>(null) }

    // Initialize
    LaunchedEffect(context) {
        locationUtils = LocationUtils(context)
    }

    // Start/stop tracking
    fun toggleTracking() {
        if (isTracking) {
            isTracking = false
        } else {
            isTracking = true
            scope.launch {
                locationUtils?.getLocationUpdates()?.collect { result ->
                    when (result) {
                        is LocationResult.Success -> {
                            trackedLocation = result.location
                            trackingError = null
                        }
                        is LocationResult.Error -> {
                            trackingError = result.message
                            isTracking = false
                        }
                        is LocationResult.PermissionDenied -> {
                            trackingError = "Permission denied"
                            isTracking = false
                        }
                        is LocationResult.LocationDisabled -> {
                            trackingError = "Location services not enabled"
                            isTracking = false
                        }
                    }
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Location Tracking Example",
            style = MaterialTheme.typography.headlineMedium
        )

        // Tracking status
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = if (isTracking) 
                    MaterialTheme.colorScheme.primaryContainer 
                else 
                    MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            Text(
                text = if (isTracking) "🟢 Tracking location" else "⏸️ Tracking stopped",
                modifier = Modifier.padding(16.dp),
                style = MaterialTheme.typography.titleMedium
            )
        }

        // Tracked location
        if (trackedLocation != null) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Tracked Location",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Latitude: ${trackedLocation!!.latitude}")
                    Text("Longitude: ${trackedLocation!!.longitude}")
                    Text("Accuracy: ${trackedLocation!!.accuracy}m")
                }
            }
        }

        // Error message
        if (trackingError != null) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer
                )
            ) {
                Text(
                    text = "Error: $trackingError",
                    modifier = Modifier.padding(16.dp),
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
            }
        }

        // Control button
        Button(
            onClick = { toggleTracking() },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isTracking) 
                    MaterialTheme.colorScheme.error 
                else 
                    MaterialTheme.colorScheme.primary
            )
        ) {
            Text(if (isTracking) "Stop Tracking" else "Start Tracking")
        }
    }
}