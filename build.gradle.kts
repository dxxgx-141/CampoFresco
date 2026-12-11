// Top-level build file
plugins {
    id("com.android.application") version "8.5.2" apply false
    id("org.jetbrains.kotlin.android") version "1.9.24" apply false
    // Plugin de Google Services (Firebase). Se aplica en el módulo :app
    // SOLO si existe el archivo google-services.json (ver app/build.gradle.kts)
    id("com.google.gms.google-services") version "4.4.2" apply false
}
