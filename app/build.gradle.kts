import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("com.google.devtools.ksp")
    id("org.jetbrains.kotlin.plugin.serialization")
}

val localProps = Properties().apply {
    val f = rootProject.file("local.properties")
    if (f.exists()) f.inputStream().use { load(it) }
}
val mapsApiKey: String = localProps.getProperty("maps.api.key", "")

android {
    namespace = "com.findtrack.app"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.findtrack.app"
        minSdk = 26
        targetSdk = 35
        versionCode = 16
        versionName = "1.5.7"
        vectorDrawables.useSupportLibrary = true

        manifestPlaceholders["MAPS_API_KEY"] = mapsApiKey
        buildConfigField("String", "MAPS_API_KEY", "\"$mapsApiKey\"")
        // The GitHub build can download and install its own new APK. The Play
        // build must not: Play updates the app itself. See buildTypes below.
        buildConfigField("boolean", "SELF_UPDATE", "true")
    }

    signingConfigs {
        val uploadPath = localProps.getProperty("upload.keystore.path")
        val uploadKeystore = uploadPath?.let { rootProject.file(it) }
        if (uploadKeystore != null && uploadKeystore.exists()) {
            create("release") {
                storeFile = uploadKeystore
                storePassword = localProps.getProperty("upload.keystore.password")
                keyAlias = localProps.getProperty("upload.keystore.alias")
                keyPassword = localProps.getProperty("upload.keystore.keyPassword")
            }
        }
    }

    buildTypes {
        debug {
            isMinifyEnabled = false
            versionNameSuffix = "-debug"
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            signingConfig = signingConfigs.findByName("release")
                ?: signingConfigs.getByName("debug")
            buildConfigField("boolean", "SELF_UPDATE", "true")
        }

        create("play") {
            initWith(getByName("release"))
            matchingFallbacks += listOf("release")
            buildConfigField("boolean", "SELF_UPDATE", "false")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }

    testOptions {
        unitTests.isReturnDefaultValues = true
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2024.09.03")
    implementation(composeBom)
    testImplementation(composeBom)
    androidTestImplementation(composeBom)

    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.activity:activity-compose:1.9.2")

    // Lifecycle (ViewModel, runtime-compose collection, foreground service base)
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.6")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.6")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.6")
    implementation("androidx.lifecycle:lifecycle-service:2.8.6")

    // Compose UI + Material 3 + icon set used by the approved design
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.animation:animation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")

    // Navigation between the design's screens
    implementation("androidx.navigation:navigation-compose:2.8.1")

    // Persistence: saved devices + location history (offline-first, no cloud)
    implementation("androidx.room:room-runtime:2.8.5")
    implementation("androidx.room:room-ktx:2.8.5")
    ksp("androidx.room:room-compiler:2.8.5")

    // Google Maps (real map tiles when an API key is configured) + Compose map
    implementation("com.google.android.gms:play-services-maps:18.2.0")
    implementation("com.google.maps.android:maps-compose:4.3.3")
    // OpenStreetMap street tiles, used when no Google Maps key is set.
    // No API key and no account are needed.
    implementation("org.osmdroid:osmdroid-android:6.1.18")
    // High-accuracy fused location provider (Google Play services)
    implementation("com.google.android.gms:play-services-location:21.3.0")

    // Preferences (demo mode, sound feedback)
    implementation("androidx.datastore:datastore-preferences:1.1.1")

    // No accounts and no cloud sync. All user data stays on the phone.
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.1")

    debugImplementation("androidx.compose.ui:ui-tooling")

    testImplementation("junit:junit:4.13.2")
}
