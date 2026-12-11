plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.campofresco.app"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.campofresco.app"
        minSdk = 24
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"

        // Clave de Google Maps: se define aquí para no escribirla a mano en el Manifest.
        // Reemplaza el valor por TU API KEY (ver PASO_A_PASO_FIREBASE_Y_GOOGLE_MAPS.txt)
        manifestPlaceholders["MAPS_API_KEY"] = "AIzaSyCfihX5NP7FP0d3Wx2XHzypML6_vpZjC4o"
    }

    buildFeatures {
        viewBinding = true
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
    }
    kotlinOptions {
        jvmTarget = "1.8"
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("com.google.android.material:material:1.12.0")
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")
    implementation("androidx.recyclerview:recyclerview:1.3.2")
    implementation("androidx.cardview:cardview:1.0.0")

    // Google Maps y ubicación (GPS)
    implementation("com.google.android.gms:play-services-maps:18.2.0")
    implementation("com.google.android.gms:play-services-location:21.3.0")

    // Firebase (BoM: maneja las versiones automáticamente)
    implementation(platform("com.google.firebase:firebase-bom:33.1.2"))
    implementation("com.google.firebase:firebase-analytics")
    implementation("com.google.firebase:firebase-auth")
    implementation("com.google.firebase:firebase-database")
}

// El plugin de Google Services SOLO se aplica cuando el archivo
// google-services.json ya fue descargado en la carpeta app/.
// Así el proyecto compila aunque todavía no conectes Firebase.
if (file("google-services.json").exists()) {
    apply(plugin = "com.google.gms.google-services")
}
