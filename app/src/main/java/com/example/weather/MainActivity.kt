package com.example.weather

import android.Manifest
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.weather.ui.theme.WeatherTheme
import com.example.weather.ui.screens.WeatherScreen
import com.example.weather.ui.screens.WeatherListScreen
import com.example.weather.ui.screens.LoginScreen
import com.example.weather.ui.screens.RegisterScreen
import com.example.weather.utils.LocationUsageExample
import com.example.weather.utils.LocationUtils
import com.example.weather.utils.LocationData
import com.example.weather.utils.LocationResult
import com.example.weather.viewmodel.AuthViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        setContent {
            WeatherTheme {
                AppContent()
            }
        }
    }
}

@Composable
fun AppContent() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    
    // Authentication state management
    val authViewModel: AuthViewModel = viewModel { AuthViewModel(context) }
    val authState by authViewModel.authState.collectAsState()
    
    // Navigation state
    var showRegisterScreen by remember { mutableStateOf(false) }
    
    // Location state management
    var isLocationReady by remember { mutableStateOf(false) }
    var currentLocation by remember { mutableStateOf<LocationData?>(null) }
    var locationError by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var hasPermission by remember { mutableStateOf(false) }
    
    // LocationUtils instance
    val locationUtils = remember { LocationUtils(context) }

    // Get location and continue loading app
    suspend fun getLocationAndProceed() {
        isLoading = true
        locationError = null

        when (val result = locationUtils.getCurrentLocation()) {
            is LocationResult.Success -> {
                currentLocation = result.location
                isLocationReady = true
                locationError = null
            }
            is LocationResult.Error -> {
                // Failed to get location, try using last known location
                val lastLocation = locationUtils.getLastKnownLocation()
                if (lastLocation != null) {
                    currentLocation = lastLocation
                    isLocationReady = true
                    locationError = "Using last known location"
                } else {
                    locationError = result.message
                    isLocationReady = true
                }
            }
            is LocationResult.PermissionDenied -> {
                locationError = "Location permission denied"
                isLocationReady = true
            }
            is LocationResult.LocationDisabled -> {
                locationError = "Location services not enabled"
                isLocationReady = true
            }
        }
        isLoading = false
    }
    
    // Permission request launcher
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        hasPermission = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        
        if (hasPermission) {
            // Permission granted, start getting location
            scope.launch {
                getLocationAndProceed()
            }
        } else {
            // Permission denied, use default location or prompt user
            locationError = "Location permission denied, will use default location"
            isLocationReady = true
            isLoading = false
        }
    }

    // Initialization check
    LaunchedEffect(Unit) {
        hasPermission = locationUtils.hasLocationPermission()
        
        if (hasPermission) {
            // Has permission, get location directly
            getLocationAndProceed()
        } else {
            // No permission, request permission
            permissionLauncher.launch(arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ))
        }
    }
    
    // Display different content based on authentication and location state
    when {
        // Not logged in state
        !authState.isLoggedIn -> {
            if (showRegisterScreen) {
                RegisterScreen(
                    onRegisterClick = { username, password ->
                        authViewModel.register(username, password)
                    },
                    onBackClick = { showRegisterScreen = false },
                    isLoading = authState.isLoading,
                    error = authState.error,
                    onErrorDismiss = { authViewModel.clearError() }
                )
            } else {
                LoginScreen(
                    onLoginClick = { username, password ->
                        authViewModel.login(username, password)
                    },
                    onRegisterClick = { showRegisterScreen = true },
                    isLoading = authState.isLoading,
                    error = authState.error,
                    onErrorDismiss = { authViewModel.clearError() }
                )
            }
        }
        
        // Logged in but location not ready
        authState.isLoggedIn && isLoading -> {
            StartupScreen(
                onRetryPermission = {
                    permissionLauncher.launch(arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    ))
                }
            )
        }
        
        // Logged in and location ready, show main app
        authState.isLoggedIn && isLocationReady -> {
            MainScreen(
                currentLocation = currentLocation,
                locationError = locationError,
            )
        }
    }
}

@Composable
fun StartupScreen(
    onRetryPermission: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            Text(
                text = "🌤️",
                style = MaterialTheme.typography.displayLarge
            )
            
            Text(
                text = "Weather App",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            
            CircularProgressIndicator(
                modifier = Modifier.size(48.dp),
                strokeWidth = 4.dp
            )
            
            Text(
                text = "Getting location information...",
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            
            Text(
                text = "Please allow location permission to get accurate weather information",
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            
            OutlinedButton(
                onClick = onRetryPermission,
                modifier = Modifier.padding(top = 16.dp)
            ) {
                Text("Request Permission Again")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    currentLocation: LocationData? = null,
    locationError: String? = null,
) {
    var selectedTabIndex by remember { mutableIntStateOf(0) }

    val tabs = listOf(
        TabItem("Current Weather", Icons.Default.Home),
        TabItem("Weather List", Icons.Default.Settings),
    )

    Scaffold(
        bottomBar = {
            NavigationBar {
                tabs.forEachIndexed { index, tab ->
                    NavigationBarItem(
                        icon = { Icon(tab.icon, contentDescription = tab.title) },
                        label = { Text(tab.title) },
                        selected = selectedTabIndex == index,
                        onClick = { selectedTabIndex = index }
                    )
                }
            }
        }
    ) { innerPadding ->
        when (selectedTabIndex) {
            0 -> WeatherScreen(
                modifier = Modifier.padding(innerPadding),
                currentLocation = currentLocation,
                locationError = locationError
            )
            1 -> WeatherListScreen(
                modifier = Modifier.padding(innerPadding),
                currentLocation = currentLocation,
            )
//            2 -> {
//                // Logout page
//                LogoutScreen(
//                    modifier = Modifier.padding(innerPadding),
//                    onLogout = onLogout
//                )
//            }
        }
    }
}

@Composable
fun LogoutScreen(
    modifier: Modifier = Modifier,
    onLogout: () -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            Text(
                text = "👋",
                style = MaterialTheme.typography.displayLarge
            )
            
            Text(
                text = "Logout",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            
            Text(
                text = "Are you sure you want to logout?",
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            
            Button(
                onClick = onLogout,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error
                )
            ) {
                Text(
                    text = "Logout",
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
    }
}

data class TabItem(
    val title: String,
    val icon: ImageVector
)

@Preview(showBackground = true)
@Composable
fun MainScreenPreview() {
    WeatherTheme {
        MainScreen()
    }
}