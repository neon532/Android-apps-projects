plugins {
    // PLUGINY: KONFIGURACJA_APLIKACJI_I_KOTLINA
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
}

android {
    // IDENTYFIKATOR: PRZESTRZEŃ_NAZW_PROJEKTU
    namespace = "com.rafalgutkowski.rescuetheball"
    // WERSJA: SDK_KOMPILACJI
    compileSdk = 35

    defaultConfig {
        // IDENTYFIKATOR: UNIKALNA_NAZWA_PAKIETU
        applicationId = "com.rafalgutkowski.rescuetheball"
        // WERSJA: SDK_MINIMALNE
        minSdk = 29
        // WERSJA: SDK_DOCELOWE
        targetSdk = 35
        // WARTOŚĆ: UNIKALNY_KOD_WERSJI_DLA_GOOGLE_PLAY
        versionCode = 5
        // NAZWA: WERSJA_WIDOCZNA_DLA_UŻYTKOWNIKA
        versionName = "1.0.2"

        // TESTY: KONFIGURACJA_INSTRUMENTACJI
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    // KONFIGURACJA: ZASOBY_ANDROID
    androidResources {
        // FUNKCJA: GENEROWANIE_KONFIGURACJI_LOKALIZACJI
        generateLocaleConfig = true
    }

    buildTypes {
        release {
            // STATUS: WŁĄCZENIE_ZACIEMNIANIA_KODU_R8
            isMinifyEnabled = false
            // STATUS: OPTYMALIZACJA_ZASOBÓW
            isShrinkResources = false
            // DEFINICJA: PLIKI_ZASAD_PROGUARD
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )

            // KONFIGURACJA: SYMBOLE_DEBUGOWANIA_NATIVE_KODU
            ndk {
                debugSymbolLevel = "FULL"
            }
        }
    }

    // SEKCJA: FUNKCJE_BUDOWANIA
    buildFeatures {
        // STATUS: AKTYWACJA_FUNKCJI_BUDOWANIA
    }

    compileOptions {
        // WERSJA: ZGODNOŚĆ_JAVA_11
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    kotlinOptions {
        // CEL: JVM_11
        jvmTarget = "11"
    }
}

dependencies {
    // SEKCJA: BIBLIOTEKI_STANDARDOWE_ANDROIDX
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.constraintlayout)

    // KOMPONENTY: RETROFIT_I_KOMUNIKACJA_SIECIOWA
    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    implementation("com.squareup.retrofit2:converter-gson:2.9.0")

    // KOMPONENTY: ASYNCHRONICZNOŚĆ_KOTLIN_I_LIFECYCLE
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.1")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.6.2")

    // KOMPONENT: OBSŁUGA_AUTENTYKACJI_GOOGLE
    implementation("com.google.android.gms:play-services-auth:21.0.0")

    // KOMPONENT: HARMONOGRAM_ZADAŃ_WORK_MANAGER
    implementation("androidx.work:work-runtime-ktx:2.9.0")

    // KOMPONENT: EKRAN_POWITALNY_SYSTEMOWY
    implementation("androidx.core:core-splashscreen:1.0.1")

    // KOMPONENT: USŁUGI_GOOGLE_PLAY_GAMES_V2
    implementation("com.google.android.gms:play-services-games-v2:20.1.2")

    // SEKCJA: TESTY_JEDNOSTKOWE_I_INSTRUMENTALNE
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
}