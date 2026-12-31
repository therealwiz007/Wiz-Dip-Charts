plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.wizlabs.wizdipcharts"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.wizlabs.wizdipcharts"
        minSdk = 24
        targetSdk = 36
        versionCode = 15
        versionName = "2.3.0"
        // Ship only the translated languages (drops dozens of unused library translations).
        resourceConfigurations += listOf("en", "hi", "bn", "mr", "te", "ta", "gu", "ur", "kn", "ml", "pa")
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        create("release") {
            val storePath = System.getenv("KEYSTORE_FILE")
            if (!storePath.isNullOrBlank()) {
                storeFile = file(storePath)
                storePassword = System.getenv("KEYSTORE_PASSWORD")
                keyAlias = System.getenv("KEY_ALIAS")
                keyPassword = System.getenv("KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        debug { isPseudoLocalesEnabled = true }  // en-XA / ar-XB for the S4 pseudo-locale check
        release {
            // CI provides KEYSTORE_FILE; without it (local builds) the release APK is left unsigned.
            if (!System.getenv("KEYSTORE_FILE").isNullOrBlank()) signingConfig = signingConfigs.getByName("release")
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
    buildFeatures { compose = true; buildConfig = true }
    testOptions { unitTests.isReturnDefaultValues = true }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2025.02.00")
    implementation(composeBom)
    // Installs bundled baseline profiles on sideloaded installs too: faster start, smoother first scrolls.
    implementation("androidx.profileinstaller:profileinstaller:1.4.0")
    implementation("androidx.activity:activity-compose:1.10.1")
    // Play vitals: transitive fragment 1.1.0 is flagged outdated; pin a current one.
    implementation("androidx.fragment:fragment:1.8.6")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-core")
    // Play In-App Updates and In-App Review (Java artifacts, used by com.wizlabs.update).
    implementation("com.google.android.play:app-update:2.1.0")
    implementation("com.google.android.play:review:2.0.2")
    testImplementation("junit:junit:4.13.2")
}
