#!/bin/bash
# Build script for Plonky3 prover library for Android
# This script cross-compiles the Rust library for Android architectures

set -e

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_DIR="$(dirname "$SCRIPT_DIR")"
OUTPUT_DIR="$PROJECT_DIR/app/src/main/jniLibs"

# Android target architectures
TARGETS=(
    "aarch64-linux-android"      # arm64-v8a
    "armv7-linux-androideabi"    # armeabi-v7a
    "x86_64-linux-android"       # x86_64
    "i686-linux-android"         # x86
)

# Map Rust targets to Android ABI names
declare -A ABI_MAP
ABI_MAP["aarch64-linux-android"]="arm64-v8a"
ABI_MAP["armv7-linux-androideabi"]="armeabi-v7a"
ABI_MAP["x86_64-linux-android"]="x86_64"
ABI_MAP["i686-linux-android"]="x86"

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

echo -e "${GREEN}========================================${NC}"
echo -e "${GREEN} Plonky3 Prover - Android Build Script ${NC}"
echo -e "${GREEN}========================================${NC}"

# Check for required tools
check_requirements() {
    echo -e "\n${YELLOW}Checking requirements...${NC}"
    
    if ! command -v rustup &> /dev/null; then
        echo -e "${RED}Error: rustup is not installed${NC}"
        echo "Install with: curl --proto '=https' --tlsv1.2 -sSf https://sh.rustup.rs | sh"
        exit 1
    fi
    
    if ! command -v cargo &> /dev/null; then
        echo -e "${RED}Error: cargo is not installed${NC}"
        exit 1
    fi
    
    # Check for Android NDK
    if [ -z "$ANDROID_NDK_HOME" ]; then
        # Try common locations
        if [ -d "$HOME/Android/Sdk/ndk" ]; then
            # Find the latest NDK version
            ANDROID_NDK_HOME=$(ls -d "$HOME/Android/Sdk/ndk"/*/ 2>/dev/null | sort -V | tail -1 | sed 's:/*$::')
        elif [ -d "$ANDROID_HOME/ndk" ]; then
            ANDROID_NDK_HOME=$(ls -d "$ANDROID_HOME/ndk"/*/ 2>/dev/null | sort -V | tail -1 | sed 's:/*$::')
        fi
    fi
    
    if [ -z "$ANDROID_NDK_HOME" ] || [ ! -d "$ANDROID_NDK_HOME" ]; then
        echo -e "${RED}Error: Android NDK not found${NC}"
        echo "Please set ANDROID_NDK_HOME or install NDK via Android Studio SDK Manager"
        echo "Expected path: ~/Android/Sdk/ndk/<version>"
        exit 1
    fi
    
    echo -e "${GREEN}Found Android NDK: $ANDROID_NDK_HOME${NC}"
    
    # Check/install cargo-ndk
    if ! command -v cargo-ndk &> /dev/null; then
        echo -e "${YELLOW}Installing cargo-ndk...${NC}"
        cargo install cargo-ndk
    fi
    
    echo -e "${GREEN}All requirements satisfied!${NC}"
}

# Install Rust targets for Android
install_targets() {
    echo -e "\n${YELLOW}Installing Rust targets for Android...${NC}"
    
    for target in "${TARGETS[@]}"; do
        echo "Adding target: $target"
        rustup target add "$target" || true
    done
    
    echo -e "${GREEN}Targets installed!${NC}"
}

# Build for all targets
build_all() {
    echo -e "\n${YELLOW}Building for all Android architectures...${NC}"
    
    cd "$SCRIPT_DIR"
    
    # Create output directories
    for target in "${TARGETS[@]}"; do
        abi="${ABI_MAP[$target]}"
        mkdir -p "$OUTPUT_DIR/$abi"
    done
    
    # Build using cargo-ndk
    for target in "${TARGETS[@]}"; do
        abi="${ABI_MAP[$target]}"
        echo -e "\n${YELLOW}Building for $abi ($target)...${NC}"
        
        ANDROID_NDK_HOME="$ANDROID_NDK_HOME" cargo ndk \
            --target "$target" \
            --platform 26 \
            build --release
        
        # Copy the library
        cp "target/$target/release/libplonky3_prover.so" "$OUTPUT_DIR/$abi/"
        
        echo -e "${GREEN}Built: $OUTPUT_DIR/$abi/libplonky3_prover.so${NC}"
    done
    
    echo -e "\n${GREEN}========================================${NC}"
    echo -e "${GREEN} Build complete!${NC}"
    echo -e "${GREEN}========================================${NC}"
    echo -e "Libraries copied to: ${OUTPUT_DIR}"
    
    # Show sizes
    echo -e "\n${YELLOW}Library sizes:${NC}"
    for target in "${TARGETS[@]}"; do
        abi="${ABI_MAP[$target]}"
        if [ -f "$OUTPUT_DIR/$abi/libplonky3_prover.so" ]; then
            size=$(du -h "$OUTPUT_DIR/$abi/libplonky3_prover.so" | cut -f1)
            echo "  $abi: $size"
        fi
    done
}

# Build for a single target (faster for testing)
build_single() {
    local target="${1:-aarch64-linux-android}"
    local abi="${ABI_MAP[$target]}"
    
    echo -e "\n${YELLOW}Building for $abi ($target) only...${NC}"
    
    cd "$SCRIPT_DIR"
    mkdir -p "$OUTPUT_DIR/$abi"
    
    ANDROID_NDK_HOME="$ANDROID_NDK_HOME" cargo ndk \
        --target "$target" \
        --platform 26 \
        build --release
    
    cp "target/$target/release/libplonky3_prover.so" "$OUTPUT_DIR/$abi/"
    
    echo -e "${GREEN}Built: $OUTPUT_DIR/$abi/libplonky3_prover.so${NC}"
}

# Clean build artifacts
clean() {
    echo -e "${YELLOW}Cleaning build artifacts...${NC}"
    cd "$SCRIPT_DIR"
    cargo clean
    rm -rf "$OUTPUT_DIR"
    echo -e "${GREEN}Clean complete!${NC}"
}

# Run tests
test_lib() {
    echo -e "${YELLOW}Running tests...${NC}"
    cd "$SCRIPT_DIR"
    cargo test
    echo -e "${GREEN}Tests complete!${NC}"
}

# Main
case "${1:-build}" in
    "check")
        check_requirements
        ;;
    "install")
        check_requirements
        install_targets
        ;;
    "build")
        check_requirements
        install_targets
        build_all
        ;;
    "build-arm64")
        check_requirements
        install_targets
        build_single "aarch64-linux-android"
        ;;
    "test")
        test_lib
        ;;
    "clean")
        clean
        ;;
    *)
        echo "Usage: $0 {check|install|build|build-arm64|test|clean}"
        echo ""
        echo "Commands:"
        echo "  check      - Check if all requirements are installed"
        echo "  install    - Install Rust targets for Android"
        echo "  build      - Build for all Android architectures"
        echo "  build-arm64 - Build for arm64-v8a only (faster)"
        echo "  test       - Run unit tests"
        echo "  clean      - Clean build artifacts"
        exit 1
        ;;
esac
