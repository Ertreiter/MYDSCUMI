import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("kotlin-kapt")
}

// Load properties from local.properties file
val localProperties = Properties()
val localPropertiesFile = rootProject.file("local.properties")
if (localPropertiesFile.exists()) {
    localProperties.load(localPropertiesFile.inputStream())
}

android {
    namespace = "com.example.mydscumi"
    compileSdk = 36
    
    // NDK version for native Plonky3 prover library
    ndkVersion = "26.1.10909125"
    
    // Source sets for native libraries
    sourceSets {
        getByName("main") {
            jniLibs.srcDirs("src/main/jniLibs")
        }
    }

    defaultConfig {
        // Native ABI filters - include all major architectures
        ndk {
            abiFilters += listOf("arm64-v8a", "armeabi-v7a", "x86_64", "x86")
        }
        applicationId = "com.example.mydscumi"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        // Define BuildConfig fields from local.properties or use default
        val dscumiContractAddress = localProperties.getProperty("DSCUMI_CONTRACT_ADDRESS") ?: "0xF03391dE66F5EAe9a4A53350E480fB0310C5b43b"  // DSCUMIIdentity_v2 (hardware attestation ready)
        val dscumiZKPContractAddress = localProperties.getProperty("ZKP_DSCUMI_CONTRACT_ADDRESS") ?: "0x844a139660F1BAB8697Ff4F30a9bAD81E677F416"  // DSCUMIIdentityWithZKP (ZKP-enabled)
        val dscumiCommunityNftContractAddress = localProperties.getProperty("DSCUMI_COMMUNITY_NFT_CONTRACT_ADDRESS") ?: "0x823C7de79b09738b3AC04e31A7afB61F9d94EA55"  // DSCUMICommunityNFT
        val zkpVerifierContractAddress = localProperties.getProperty("ZKP_VERIFIER_CONTRACT_ADDRESS") ?: "0xFBe733e0aBbf724011700e222DfA41b0f63620fD"  // ZKPVerifier
        val chainlinkVerifierContractAddress = localProperties.getProperty("CHAINLINK_VERIFIER_CONTRACT_ADDRESS") ?: "0x0000000000000000000000000000000000000000"  // ChainlinkAttestationVerifier (placeholder)

        buildConfigField("String", "INFURA_PROJECT_ID", "\"54cecd6c49194c9bb30e26f370c808de\"")
        buildConfigField("String", "DSCUMI_CONTRACT_ADDRESS", "\"$dscumiContractAddress\"")
        buildConfigField("String", "ZKP_DSCUMI_CONTRACT_ADDRESS", "\"$dscumiZKPContractAddress\"")
        buildConfigField("String", "DSCUMI_COMMUNITY_NFT_CONTRACT_ADDRESS", "\"$dscumiCommunityNftContractAddress\"")
        buildConfigField("String", "ZKP_VERIFIER_CONTRACT_ADDRESS", "\"$zkpVerifierContractAddress\"")
        buildConfigField("String", "CHAINLINK_VERIFIER_CONTRACT_ADDRESS", "\"$chainlinkVerifierContractAddress\"")
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8

        // Enable core library desugaring
        isCoreLibraryDesugaringEnabled = true
    }

    kotlinOptions {
        jvmTarget = "1.8"
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }
    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.11"
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}



dependencies {
    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.6")
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation(platform("androidx.compose:compose-bom:2024.10.01"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.6")
    implementation("androidx.navigation:navigation-compose:2.8.4")

    // Biometric authentication
    implementation("androidx.biometric:biometric:1.1.0")

    // ViewModel
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.8.6")

    // Web3j for blockchain interaction - using Android-compatible version
    implementation("org.web3j:core:4.9.8") {
        exclude(group = "org.bouncycastle")
    }
    
    // Bouncy Castle for cryptographic operations
    implementation("org.bouncycastle:bcprov-jdk18on:1.78.1")

    // Coroutines
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.1")

    // Datastore preferences
    implementation("androidx.datastore:datastore-preferences:1.1.1")

    // Core library desugaring
    coreLibraryDesugaring("com.android.tools:desugar_jdk_libs:2.1.4")

    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test.ext:junit:1.2.1")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.6.1")
    androidTestImplementation(platform("androidx.compose:compose-bom:2024.10.01"))
    androidTestImplementation("androidx.compose.ui:ui-test-junit4")
    debugImplementation("androidx.compose.ui:ui-tooling")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
}