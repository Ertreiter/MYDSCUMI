#!/bin/bash

echo "🚀 DSCUMI Community System Deployment Script"
echo "=============================================="

# Check if we're in the right directory
if [ ! -f "gradlew" ]; then
    echo "❌ Error: This script must be run from the project root directory"
    exit 1
fi

echo "✅ Directory check passed"

# Clean previous builds
echo "🧹 Cleaning previous builds..."
./gradlew clean

if [ $? -ne 0 ]; then
    echo "❌ Error during clean step"
    exit 1
fi

echo "✅ Clean completed"

# Build the debug APK
echo "🔨 Building debug APK..."
./gradlew app:assembleDebug

if [ $? -ne 0 ]; then
    echo "❌ Error during build step"
    exit 1
fi

echo "✅ Build completed"

# Check if APK was created
APK_PATH="app/build/outputs/apk/debug/app-debug.apk"
if [ -f "$APK_PATH" ]; then
    echo "✅ APK built successfully: $APK_PATH"
    echo "📦 File size: $(du -h "$APK_PATH" | cut -f1)"
    echo ""
    echo "📱 To install on device: adb install $APK_PATH"
    echo "📱 Or scan the QR code to download on your Android device"
    echo ""
    echo "🌐 Smart Contract Addresses:"
    echo "   Identity Contract: 0x95882869DeD6D33629B5CfC29A69503E9D4b55C2"
    echo "   Community NFT Contract: 0x823C7de79b09738b3AC04e31A7afB61F9d94EA55"
    echo ""
    echo "🔐 Founder Wallet: 0x503Be0019c7B02040c0CEBB1037C2393d14AC8bB"
    echo "👤 Founder Name: Muh. Rafianto"
    echo ""
    echo "🎉 Deployment completed successfully!"
    echo "📈 Your DSCUMI Community System is ready for deployment!"
else
    echo "❌ APK was not created"
    exit 1
fi