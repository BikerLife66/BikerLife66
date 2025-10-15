# Shivas Strategic Finance Navigator

An Android application that analyzes financial news from Marketaux API and provides stock buy/sell recommendations based on sentiment analysis.

## Features

- **Automated News Analysis**: Fetches financial news at scheduled times (8:15 AM, 8:30 AM, 8:45 AM, 11:00 AM, 11:15 AM, 11:45 AM, 3:00 PM, 3:15 PM, 3:30 PM)
- **Stock Predictions**: AI-powered sentiment analysis to determine BUY/SELL/HOLD recommendations
- **Performance Tracking**: Win/loss ratio tracking and performance statistics
- **Real-time Notifications**: Push notifications for new predictions and high-confidence alerts
- **Modern UI**: Built with Jetpack Compose and Material Design 3

## Architecture

- **MVVM Pattern**: Clean architecture with ViewModels and StateFlow
- **Dependency Injection**: Hilt for dependency management
- **Database**: Room for local data persistence
- **Networking**: Retrofit for API calls
- **Background Work**: WorkManager for scheduled tasks
- **UI**: Jetpack Compose with Material Design 3

## Setup Instructions

1. **Get Marketaux API Key**:
   - Sign up at [Marketaux](https://marketaux.com/)
   - Get your API token
   - Replace `YOUR_MARKETAUX_API_TOKEN` in `NewsRepository.kt`

2. **Build the Project**:
   ```bash
   ./gradlew build
   ```

3. **Install on Device**:
   ```bash
   ./gradlew installDebug
   ```

## Project Structure

```
app/src/main/java/com/shivas/finance/navigator/
├── data/
│   ├── api/                    # API service interfaces
│   ├── database/               # Room database and DAOs
│   ├── model/                  # Data models
│   └── repository/             # Repository implementations
├── domain/
│   └── analyzer/               # Stock analysis logic
├── ui/
│   ├── components/             # Reusable UI components
│   ├── screens/                # Screen composables
│   ├── theme/                  # App theming
│   └── viewmodel/              # ViewModels
├── worker/                     # Background workers
├── service/                    # Scheduling service
├── notification/               # Notification helpers
└── di/                        # Dependency injection modules
```

## Key Components

### Data Models
- `NewsArticle`: Represents news articles from Marketaux
- `StockPrediction`: Contains buy/sell recommendations
- `WinLossRecord`: Tracks performance statistics

### Services
- `MarketauxApiService`: Fetches financial news
- `StockAnalyzer`: Analyzes news sentiment and generates predictions
- `SchedulingService`: Manages scheduled news analysis

### UI Screens
- `HomeScreen`: Main dashboard with active predictions
- `PredictionsScreen`: All predictions history
- `StatsScreen`: Performance statistics and analytics

## Configuration

### API Configuration
Update the API token in `NewsRepository.kt`:
```kotlin
private const val API_TOKEN = "YOUR_ACTUAL_API_TOKEN"
```

### Scheduling
The app automatically schedules news analysis at the specified times. To modify the schedule, update `SCHEDULED_TIMES` in `SchedulingService.kt`.

## Dependencies

- **UI**: Jetpack Compose, Material Design 3
- **Architecture**: ViewModel, StateFlow, Hilt
- **Database**: Room
- **Networking**: Retrofit, OkHttp
- **Background Work**: WorkManager
- **Date/Time**: Kotlinx DateTime

## Permissions

- `INTERNET`: For API calls
- `ACCESS_NETWORK_STATE`: For connectivity checks
- `WAKE_LOCK`: For background work
- `POST_NOTIFICATIONS`: For push notifications (Android 13+)
- `VIBRATE`: For notification vibration

## License

This project is for educational and personal use only.