# Weather App

A modern Android weather application built with Jetpack Compose, featuring user authentication, location-based weather data, and a clean Material Design 3 interface.

## 🌟 Features

### 🔐 User Authentication
- **User Registration**: Create new accounts with username and password validation
- **User Login**: Secure authentication with error handling
- **Session Management**: Persistent login state using DataStore Preferences
- **Auto-login**: Automatic login after successful registration

### 📍 Location Services
- **GPS Location**: Get current location using GPS and network providers
- **Permission Handling**: Smart permission request flow with user-friendly prompts
- **Fallback Support**: Uses last known location when current location is unavailable
- **Location Tracking**: Continuous location monitoring capabilities
- **Error Handling**: Comprehensive error handling for location services

### 🌤️ Weather Information
- **Current Weather**: Real-time weather data for your current location
- **Weather Forecast**: 5-day weather forecast with detailed information
- **OpenWeatherMap API**: Integration with OpenWeatherMap for accurate weather data
- **Weather Icons**: Visual weather representation with SVG icons
- **Detailed Metrics**: Temperature, humidity, pressure, wind speed, and more

### 🎨 User Interface
- **Material Design 3**: Modern, accessible UI following Material Design guidelines
- **Jetpack Compose**: Fully built with Compose for smooth, declarative UI
- **Responsive Design**: Optimized for different screen sizes
- **Dark/Light Theme**: Automatic theme adaptation
- **Navigation**: Bottom navigation with tab-based interface

## 🛠️ Technical Stack

### Core Technologies
- **Kotlin**: 100% Kotlin codebase
- **Jetpack Compose**: Modern UI toolkit
- **Material Design 3**: Latest design system
- **Android SDK**: Target SDK 36, Min SDK 24

### Architecture & Patterns
- **MVVM Architecture**: Model-View-ViewModel pattern
- **Repository Pattern**: Clean data layer abstraction
- **StateFlow**: Reactive state management
- **Coroutines**: Asynchronous programming

### Key Libraries
- **Ktor Client**: HTTP client for API communication
- **Kotlinx Serialization**: JSON serialization/deserialization
- **DataStore Preferences**: Modern data storage
- **Coil**: Image loading and caching
- **Lifecycle Components**: ViewModel and LiveData

## 🚀 Getting Started

### Prerequisites
- Android Studio Hedgehog or later
- Android SDK 24 or higher
- Kotlin 2.0.21
- OpenWeatherMap API key

### Installation

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd weather
   ```

2. **Get OpenWeatherMap API Key**
   - Visit [OpenWeatherMap](https://openweathermap.org/api)
   - Sign up for a free account
   - Generate an API key

3. **Configure API Key**
   - Add your API key to the `KtorClientProvider.kt` file
   - Replace the placeholder with your actual API key

4. **Build and Run**
   ```bash
   ./gradlew assembleDebug
   ```

### Configuration

The app requires the following permissions:
- `INTERNET`: For API communication
- `ACCESS_FINE_LOCATION`: For precise location data
- `ACCESS_COARSE_LOCATION`: For approximate location data

## 📁 Project Structure

```
app/src/main/java/com/example/weather/
├── data/                          # Data models and storage
│   ├── AuthState.kt              # Authentication state
│   ├── User.kt                   # User data model
│   ├── UserPreferences.kt        # DataStore preferences
│   ├── WeatherData.kt            # Weather response models
│   └── WeatherListResponse.kt    # Forecast response models
├── network/                      # Network layer
│   ├── KtorClientProvider.kt     # HTTP client configuration
│   └── WeatherRepository.kt      # Weather API repository
├── ui/                          # UI components
│   ├── screens/                 # Screen composables
│   │   ├── LoginScreen.kt       # Login interface
│   │   ├── RegisterScreen.kt    # Registration interface
│   │   ├── WeatherScreen.kt     # Current weather display
│   │   └── WeatherListScreen.kt # Weather forecast list
│   └── theme/                   # App theming
├── utils/                       # Utility classes
│   ├── LocationUtils.kt         # Location services
│   ├── LocationHelper.kt        # Location helper functions
│   └── LocationUsageExample.kt  # Location usage examples
├── viewmodel/                   # ViewModels
│   ├── AuthViewModel.kt         # Authentication logic
│   └── WeatherViewModel.kt      # Weather data management
└── MainActivity.kt              # Main activity
```

## 🔧 Key Components

### Authentication System
- **AuthViewModel**: Manages user authentication state
- **UserPreferences**: Handles persistent user data storage
- **LoginScreen/RegisterScreen**: User interface for authentication

### Location Services
- **LocationUtils**: Core location functionality
- **LocationHelper**: Compose-friendly location utilities
- **Permission Management**: Smart permission handling

### Weather Data
- **WeatherRepository**: API communication layer
- **WeatherViewModel**: Weather data state management
- **WeatherScreen**: Current weather display
- **WeatherListScreen**: Forecast display

## 🌐 API Integration

The app integrates with OpenWeatherMap API:
- **Current Weather**: `/data/2.5/weather`
- **5-Day Forecast**: `/data/2.5/forecast`

### API Configuration
```kotlin
// In KtorClientProvider.kt
const val API_KEY = "your_api_key_here"
```

## 🔒 Security Features

- **DataStore Preferences**: Secure local data storage
- **Input Validation**: Form validation for user inputs
- **Error Handling**: Comprehensive error management
- **Permission Management**: Proper Android permission handling

## 🧪 Testing

The project includes:
- Unit tests for ViewModels
- **AuthViewModel**:`/weather/app/src/test/java/com/example/weather/viewmodel/AuthViewModelTest.kt`
- **WeatherViewModel**:`/weather/app/src/test/java/com/example/weather/viewmodel/WeatherViewModelTest.kt`



## 📋 Requirements

- **Android**: 7.0 (API 24) or higher
- **RAM**: 2GB minimum
- **Storage**: 50MB available space
- **Network**: Internet connection for weather data
- **Location**: GPS or network location services

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## 🙏 Acknowledgments

- [OpenWeatherMap](https://openweathermap.org/) for weather data API
- [Material Design](https://material.io/) for design guidelines
- [Jetpack Compose](https://developer.android.com/jetpack/compose) for modern UI toolkit
- [Ktor](https://ktor.io/) for HTTP client
- [Coil](https://coil-kt.github.io/coil/) for image loading


---

**Note**: This app requires an OpenWeatherMap API key to function. Make sure to obtain your free API key from [OpenWeatherMap](https://openweathermap.org/api) and configure it in the project.
