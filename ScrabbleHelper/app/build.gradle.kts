plugins {
    // Wtyczka aplikacji Android
    id("com.android.application")
    // Wtyczka języka Kotlin dla Androida
    id("org.jetbrains.kotlin.android")
    // Wtyczka do przetwarzania adnotacji dla bazy danych Room
    id("kotlin-kapt")
}

android {
    // Przestrzeń nazw projektu
    namespace = "com.rafalgutkowski.scrabblehelper"
    // Wersja zestawu narzędzi kompilacji
    compileSdk = 35

    defaultConfig {
        // Unikalny identyfikator aplikacji
        applicationId = "com.rafalgutkowski.scrabblehelper"
        // Minimalna obsługiwana wersja systemu
        minSdk = 24
        // Docelowa wersja systemu zgodna z wymogami Google Play
        targetSdk = 35
        // Kod wersji aplikacji
        versionCode = 1
        // Nazwa wersji aplikacji
        versionName = "1.0"

        // Konfiguracja środowiska testowego
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        // Konfiguracja wersji produkcyjnej
        getByName("release") {
            // Blokada optymalizacji kodu
            isMinifyEnabled = false
            // Definicja reguł Proguard
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    // Konfiguracja sprawdzania błędów analizatora Lint
    lint {
        // Wyłączenie sprawdzania błędów przy budowaniu wersji release
        checkReleaseBuilds = false
        // Kontynuacja procesu budowania mimo błędów
        abortOnError = false
    }

    compileOptions {
        // Zgodność źródłowa języka Java
        sourceCompatibility = JavaVersion.VERSION_11
        // Zgodność docelowa języka Java
        targetCompatibility = JavaVersion.VERSION_11
    }

    kotlinOptions {
        // Cel maszyny wirtualnej JVM
        jvmTarget = "11"
    }
}

dependencies {
    // Biblioteki podstawowe interfejsu AndroidX
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("com.google.android.material:material:1.12.0")
    implementation("androidx.activity:activity-ktx:1.9.3")
    implementation("androidx.constraintlayout:constraintlayout:2.2.0")

    // Biblioteki obsługi zapytań sieciowych Retrofit
    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.retrofit2:converter-gson:2.11.0")

    // Biblioteka planowania zadań w tle WorkManager
    implementation("androidx.work:work-runtime-ktx:2.9.1")

    // Biblioteki asynchroniczności Coroutines
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.1")

    // Konfiguracja biblioteki bazy danych Room
    val roomVersion = "2.6.1"
    implementation("androidx.room:room-runtime:$roomVersion")
    implementation("androidx.room:room-ktx:$roomVersion")
    // Procesor adnotacji Room
    kapt("androidx.room:room-compiler:$roomVersion")

    // Zależności do testów jednostkowych
    testImplementation("junit:junit:4.13.2")
    // Zależności do testów instrumentalnych
    androidTestImplementation("androidx.test.ext:junit:1.2.1")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.6.1")
}