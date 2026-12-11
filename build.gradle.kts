// Top-level build file for the FindTrack Android application.
plugins {
    // 8.12+ is required by KSP 2.3 and by androidx.browser (Clerk SDK).
    id("com.android.application") version "8.12.0" apply false
    // The Clerk SDK is built with Kotlin 2.4, so the app uses it too.
    id("org.jetbrains.kotlin.android") version "2.4.21" apply false
    id("org.jetbrains.kotlin.plugin.compose") version "2.4.21" apply false
    id("org.jetbrains.kotlin.plugin.serialization") version "2.4.21" apply false
    id("com.google.devtools.ksp") version "2.3.15" apply false
}
