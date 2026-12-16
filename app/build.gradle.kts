plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp) // musí být PŘED room a hilt
    alias(libs.plugins.room)
    alias(libs.plugins.hilt)
}

android {
    namespace = "cz.utb.meteodenik"
    compileSdk = 37

    defaultConfig {
        applicationId = "cz.utb.meteodenik"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
        buildConfig = true // bez toho neexistuje BuildConfig.DEBUG
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
}

// Room Gradle plugin. Do této složky se ukládá JSON se schématem databáze.
// Schéma commitujte do Gitu: bez něj nelze psát ani testovat migrace.
room {
    schemaDirectory("$projectDir/schemas")
}

// Room bude generovat Kotlin, ne Javu.
ksp {
    arg("room.generateKotlin", "true")
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.compose.foundation)
    implementation(libs.androidx.material3)

    implementation(libs.androidx.navigation.compose)              // NavHost, NavController
    implementation(libs.androidx.lifecycle.viewmodel.compose)     // funkce viewModel()
    implementation(libs.androidx.lifecycle.runtime.compose)       // collectAsStateWithLifecycle()

    implementation(libs.retrofit)
    implementation(libs.retrofit.kotlinx.serialization)
    implementation(libs.kotlinx.serialization.json)

    implementation(platform(libs.okhttp.bom))
    implementation(libs.okhttp)
    implementation(libs.okhttp.logging.interceptor)

    // Room
    implementation(libs.androidx.room.runtime)
    ksp(libs.androidx.room.compiler)

    // DataStore
    implementation(libs.androidx.datastore.preferences)

    // Hilt
    implementation(libs.hilt.android)
    ksp(libs.hilt.android.compiler)
    implementation(libs.androidx.hilt.lifecycle.viewmodel.compose)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test) // runTest v unit testu

    implementation(libs.androidx.work.runtime.ktx)        // WorkManager + CoroutineWorker
    implementation(libs.androidx.hilt.work)               // @HiltWorker, HiltWorkerFactory
    ksp(libs.androidx.hilt.compiler)                      // ksp()
    implementation(libs.kotlinx.coroutines.android)       // volitelné — jen kvůli kontrole nad verzí

    androidTestImplementation(libs.androidx.work.testing) // WorkManagerTestInitHelper
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.room.testing)     // test migrace
    androidTestImplementation(libs.kotlinx.coroutines.test)   // runTest v MestoDaoTest

    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(platform(libs.androidx.compose.bom))
}
