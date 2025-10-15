#!/bin/bash

# Shivas Strategic Finance Navigator - Build Script

echo "🏗️  Building Shivas Strategic Finance Navigator..."

# Check if Android SDK is available
if [ -z "$ANDROID_HOME" ]; then
    echo "❌ ANDROID_HOME is not set. Please set your Android SDK path."
    echo "   Example: export ANDROID_HOME=/path/to/android/sdk"
    exit 1
fi

# Check if local.properties exists
if [ ! -f "local.properties" ]; then
    echo "📝 Creating local.properties from template..."
    cp local.properties.template local.properties
    echo "⚠️  Please update local.properties with your Android SDK path"
    echo "   Edit local.properties and set: sdk.dir=/path/to/your/android/sdk"
    exit 1
fi

# Clean and build
echo "🧹 Cleaning project..."
./gradlew clean

echo "🔨 Building project..."
./gradlew build

if [ $? -eq 0 ]; then
    echo "✅ Build successful!"
    echo "📱 You can now install the app with: ./gradlew installDebug"
else
    echo "❌ Build failed. Please check the error messages above."
    exit 1
fi