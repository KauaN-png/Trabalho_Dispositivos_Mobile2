plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.example.trabalho1"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.example.trabalho1"
        minSdk = 24
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        // Configuração do Back4App
        buildConfigField("String", "PARSE_APP_ID", "\"AbFLPEqRHcD5s8HgkjMXBqLSDNkyLoplbOkVuEOF\"")
        buildConfigField("String", "PARSE_CLIENT_KEY", "\"4wZELMIXFBoObEWHGkAGnhSGFajADO8nQB0jajTY\"")
        buildConfigField("String", "PARSE_SERVER_URL", "\"https://parseapi.back4app.com\"")

        javaCompileOptions {
            annotationProcessorOptions {
                arguments["room.schemaLocation"] = "$projectDir/schemas"
            }
        }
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
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    buildFeatures {
        viewBinding = true
        buildConfig = true
    }
}

dependencies {
    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)

    // Room dependencies
    implementation(libs.room.runtime)
    implementation(libs.room.common)
    annotationProcessor(libs.room.compiler)

    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)

    // Parse SDK
    implementation(libs.parse.android) {
        exclude(group = "com.android.support", module = "support-compat")
    }
    // Navigation
    implementation(libs.navigation.fragment)
    implementation(libs.navigation.ui)
    // SwipeRefreshLayout
    implementation(libs.swiperefreshlayout)
    // RecyclerView
    implementation(libs.recyclerview)
    // Legacy Support
    implementation(libs.legacy.support.v4)
    // CardView
    implementation("androidx.cardview:cardview:1.0.0")
}
