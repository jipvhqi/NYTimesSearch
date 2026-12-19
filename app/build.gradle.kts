import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
}

// The NYT API key is read from (in order) -PNYT_API_KEY, the NYT_API_KEY environment
// variable, or NYT_API_KEY in the untracked local.properties file.
val localProperties = Properties().apply {
    val file = rootProject.file("local.properties")
    if (file.exists()) file.inputStream().use(::load)
}
val nytApiKey: String = providers.gradleProperty("NYT_API_KEY")
    .orElse(providers.environmentVariable("NYT_API_KEY"))
    .orNull
    ?: localProperties.getProperty("NYT_API_KEY", "")

// Gradle itself runs on the JDK pinned in gradle/gradle-daemon-jvm.properties; the app's
// sources are compiled with JDK 27.
java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(27)
    }
}

android {
    namespace = "example.oath.com.nytimessearch"
    compileSdk = 37

    defaultConfig {
        applicationId = "example.oath.com.nytimessearch"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        buildConfigField("String", "NYT_API_KEY", "\"$nytApiKey\"")
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_25
        targetCompatibility = JavaVersion.VERSION_25
        isCoreLibraryDesugaringEnabled = true
    }

    buildFeatures {
        buildConfig = true
        viewBinding = true
    }
}

dependencies {
    implementation(libs.androidx.activity)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.browser)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.fragment)
    implementation(libs.androidx.lifecycle.livedata)
    implementation(libs.androidx.lifecycle.viewmodel)
    implementation(libs.androidx.recyclerview)
    implementation(libs.glide)
    implementation(libs.gson)
    implementation(libs.material)
    implementation(libs.okhttp)
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.gson)

    coreLibraryDesugaring(libs.desugar.jdk.libs)

    testImplementation(libs.junit)

    androidTestImplementation(libs.androidx.test.espresso)
    androidTestImplementation(libs.androidx.test.junit)
}
