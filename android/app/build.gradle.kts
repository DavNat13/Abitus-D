plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
    alias(libs.plugins.room3)
    alias(libs.plugins.detekt)
    alias(libs.plugins.ktlint)
}

android {
    namespace = "com.abitusd.app"
    compileSdk {
        version = release(37) { minorApiLevel = 1 }
    }

    defaultConfig {
        applicationId = "com.abitusd.app"
        minSdk = 29
        targetSdk = 37
        versionCode = 1
        versionName = "1.0.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    // Release key lives outside the repository. Its location and passwords come from Gradle
    // properties (~/.gradle/gradle.properties or -P), never from files in this project.
    val releaseStore = providers.gradleProperty("abitusd.storeFile").orNull
    signingConfigs {
        if (releaseStore != null) {
            create("release") {
                storeFile = file(releaseStore)
                storePassword = providers.gradleProperty("abitusd.storePassword").get()
                keyAlias = providers.gradleProperty("abitusd.keyAlias").get()
                keyPassword = providers.gradleProperty("abitusd.keyPassword").get()
            }
        }
    }

    // Free ArcGIS Location Platform key for the satellite map (abitusd.esriKey), never in the repository.
    val esriKey = providers.gradleProperty("abitusd.esriKey").orNull.orEmpty()
    require(esriKey.all { it.isLetterOrDigit() || it in "._-" }) { "abitusd.esriKey has unexpected characters" }
    defaultConfig.buildConfigField("String", "ESRI_KEY", "\"$esriKey\"")

    // Shared folder with the APK (abitusd.downloadUrl). Kept out of the public repository; without it
    // the update notice opens the release page.
    val downloadUrl = providers.gradleProperty("abitusd.downloadUrl").orNull.orEmpty()
    require(downloadUrl.all { it.isLetterOrDigit() || it in ":/._-?=&" }) { "abitusd.downloadUrl is not a plain link" }
    defaultConfig.buildConfigField("String", "DOWNLOAD_URL", "\"$downloadUrl\"")

    buildTypes {
        debug {
            // Emulator alias of the development machine; cleartext allowed only in debug.
            buildConfigField("String", "API_BASE_URL", "\"http://10.0.2.2:3000/\"")
        }
        release {
            // Production backend on Vercel (São Paulo), deployed 2026-12-06.
            buildConfigField("String", "API_BASE_URL", "\"https://abitus-d-six.vercel.app/\"")
            isMinifyEnabled = true
            isShrinkResources = true
            signingConfig = signingConfigs.findByName("release")
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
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

    testOptions {
        // android.util.Log and similar return defaults in JVM unit tests.
        unitTests.isReturnDefaultValues = true
    }

    androidResources {
        localeFilters += listOf("es", "en")
    }
}

val copyLegalResources =
    tasks.register<CopyLegalResources>("copyLegalResources") {
        legalDir.set(rootProject.layout.projectDirectory.dir("../legal"))
        creditsFile.set(rootProject.layout.projectDirectory.file("../distribution/THIRD_PARTY.md"))
        outputDir.set(layout.buildDirectory.dir("generated/legal-res"))
    }

androidComponents {
    onVariants { variant ->
        variant.sources.res?.addGeneratedSourceDirectory(copyLegalResources, CopyLegalResources::outputDir)
    }
}

room3 {
    schemaDirectory("$projectDir/schemas")
}

detekt {
    buildUponDefaultConfig = true
    config.setFrom(rootProject.file("config/detekt/detekt.yml"))
}

ktlint {
    version.set(libs.versions.ktlint)
    android.set(true)
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.biometric)
    implementation(libs.androidx.fragment)
    implementation(libs.zxing.android.embedded)
    implementation(libs.play.services.location)
    implementation(libs.maplibre.android)
    implementation(libs.health.connect)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.navigation3.runtime)
    implementation(libs.androidx.navigation3.ui)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.navigation3)
    implementation(libs.androidx.room3.runtime)
    implementation(libs.sqlcipher.android)
    ksp(libs.androidx.room3.compiler)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    implementation(libs.hilt.lifecycle.viewmodel.compose)
    implementation(libs.work.runtime)
    implementation(libs.hilt.work)
    ksp(libs.hilt.androidx.compiler)
    implementation(libs.retrofit)
    implementation(libs.retrofit.kotlinx.serialization)
    implementation(libs.okhttp)
    implementation(libs.kotlinx.serialization.json)
    debugImplementation(libs.androidx.compose.ui.tooling)
    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.okhttp.mockwebserver)
    testImplementation(libs.turbine)
}
