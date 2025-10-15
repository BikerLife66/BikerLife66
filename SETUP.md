# Setup Guide for Shivas Strategic Finance Navigator

## Prerequisites

1. **Android Studio** (latest version recommended)
2. **Android SDK** (API level 24 or higher)
3. **Java 8** or higher
4. **Marketaux API Key** (get from [marketaux.com](https://marketaux.com))

## Step-by-Step Setup

### 1. Clone/Download the Project
```bash
# If using git
git clone <repository-url>
cd shivas-finance-navigator

# Or extract the downloaded files to a folder
```

### 2. Configure Android SDK
Create `local.properties` file in the project root:
```properties
sdk.dir=/path/to/your/android/sdk
```

**Find your Android SDK path:**
- **Windows**: Usually `C:\Users\[username]\AppData\Local\Android\Sdk`
- **macOS**: Usually `~/Library/Android/sdk`
- **Linux**: Usually `~/Android/Sdk`

### 3. Get Marketaux API Key
1. Go to [marketaux.com](https://marketaux.com)
2. Sign up for a free account
3. Get your API token
4. Open `app/src/main/java/com/shivas/finance/navigator/data/repository/NewsRepository.kt`
5. Replace `YOUR_MARKETAUX_API_TOKEN` with your actual API token

### 4. Build the Project

#### Option A: Using Android Studio
1. Open Android Studio
2. Select "Open an existing project"
3. Navigate to the project folder and select it
4. Wait for Gradle sync to complete
5. Click "Build" → "Make Project" or press `Ctrl+F9`

#### Option B: Using Command Line
```bash
# Make the build script executable (if not already)
chmod +x build.sh

# Run the build script
./build.sh

# Or build manually
./gradlew clean
./gradlew build
```

### 5. Install on Device/Emulator

#### Using Android Studio
1. Connect your Android device or start an emulator
2. Click the "Run" button (green play icon) or press `Shift+F10`

#### Using Command Line
```bash
./gradlew installDebug
```

## Troubleshooting

### Common Issues

#### 1. "SDK location not found"
- Make sure `local.properties` exists and has the correct SDK path
- Verify the Android SDK is installed

#### 2. "Gradle sync failed"
- Check your internet connection
- Try "File" → "Invalidate Caches and Restart" in Android Studio
- Update Android Studio to the latest version

#### 3. "API token not working"
- Verify your Marketaux API token is correct
- Check if you have API credits remaining
- Ensure the token is properly set in `NewsRepository.kt`

#### 4. "Build failed with errors"
- Check the error messages in the "Build" tab
- Make sure all dependencies are properly resolved
- Try cleaning and rebuilding the project

### Build Requirements

- **Minimum SDK**: 24 (Android 7.0)
- **Target SDK**: 34 (Android 14)
- **Compile SDK**: 34
- **Gradle**: 8.1.2
- **Kotlin**: 1.9.10

## Project Structure

```
app/
├── src/main/java/com/shivas/finance/navigator/
│   ├── data/           # Data layer (API, database, models)
│   ├── domain/         # Business logic
│   ├── ui/             # UI components and screens
│   ├── worker/         # Background workers
│   ├── service/        # Scheduling service
│   └── notification/   # Notification helpers
├── src/main/res/       # Resources (layouts, strings, etc.)
└── src/main/AndroidManifest.xml
```

## Features After Setup

Once successfully built and installed, the app will:

1. **Automatically fetch news** at scheduled times:
   - 8:15 AM, 8:30 AM, 8:45 AM
   - 11:00 AM, 11:15 AM, 11:45 AM
   - 3:00 PM, 3:15 PM, 3:30 PM

2. **Analyze news sentiment** and generate stock predictions

3. **Send notifications** for new predictions

4. **Track performance** with win/loss statistics

## Next Steps

1. **Test the app** by running it on a device/emulator
2. **Monitor the logs** to see news fetching and analysis
3. **Check notifications** for prediction alerts
4. **View statistics** in the app to track performance

## Support

If you encounter issues:
1. Check the Android Studio "Build" tab for error details
2. Verify all prerequisites are installed
3. Ensure the API token is correctly configured
4. Try cleaning and rebuilding the project

The app is designed to work out of the box once properly configured!