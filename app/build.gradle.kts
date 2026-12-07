import java.io.FileInputStream
import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
    id("com.google.devtools.ksp")
    id("com.google.dagger.hilt.android")
}


/*
 * =========================================================
 * RELEASE SIGNING
 * =========================================================
 */

val keystoreProperties =
    Properties()

val keystorePropertiesFile =
    rootProject.file(
        "keystore.properties"
    )

if (
    keystorePropertiesFile.exists()
) {

    FileInputStream(
        keystorePropertiesFile
    ).use { inputStream ->

        keystoreProperties.load(
            inputStream
        )
    }
}


android {

    namespace =
        "com.muneebdev.statussaver"

    compileSdk =
        36


    defaultConfig {

        applicationId =
            "com.muneebdev.statussaver"

        minSdk =
            26

        targetSdk =
            36

        versionCode =
            2

        versionName =
            "1.0.1"

        testInstrumentationRunner =
            "androidx.test.runner.AndroidJUnitRunner"
    }


    /*
     * =====================================================
     * SIGNING CONFIG
     * =====================================================
     */

    signingConfigs {

        create(
            "release"
        ) {

            if (
                !keystorePropertiesFile.exists()
            ) {

                throw GradleException(
                    "keystore.properties not found in project root."
                )
            }


            storeFile =
                rootProject.file(
                    keystoreProperties
                        .getProperty(
                            "storeFile"
                        )
                )


            storePassword =
                keystoreProperties
                    .getProperty(
                        "storePassword"
                    )


            keyAlias =
                keystoreProperties
                    .getProperty(
                        "keyAlias"
                    )


            keyPassword =
                keystoreProperties
                    .getProperty(
                        "keyPassword"
                    )
        }
    }


    /*
     * =====================================================
     * BUILD TYPES
     * =====================================================
     */

    buildTypes {

        debug {

            isMinifyEnabled =
                false
        }


        release {

            isMinifyEnabled =
                true

            isShrinkResources =
                true


            signingConfig =
                signingConfigs
                    .getByName(
                        "release"
                    )


            proguardFiles(

                getDefaultProguardFile(
                    "proguard-android-optimize.txt"
                ),

                "proguard-rules.pro"
            )
        }
    }


    /*
     * =====================================================
     * JAVA
     * =====================================================
     */

    compileOptions {

        sourceCompatibility =
            JavaVersion.VERSION_17

        targetCompatibility =
            JavaVersion.VERSION_17
    }


    /*
     * =====================================================
     * FEATURES
     * =====================================================
     */

    buildFeatures {

        compose =
            true

        buildConfig =
            true
    }


    /*
     * =====================================================
     * PACKAGING
     * =====================================================
     */

    packaging {

        resources {

            excludes +=
                "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}


dependencies {

    // =====================================================
    // Android Core
    // =====================================================

    implementation(
        "androidx.core:core-ktx:1.18.0"
    )

    implementation(
        "androidx.activity:activity-compose:1.13.0"
    )


    // =====================================================
    // Jetpack Compose
    // =====================================================

    val composeBom =
        platform(
            "androidx.compose:compose-bom:2026.02.01"
        )

    implementation(
        composeBom
    )

    androidTestImplementation(
        composeBom
    )


    implementation(
        "androidx.compose.ui:ui"
    )

    implementation(
        "androidx.compose.ui:ui-graphics"
    )

    implementation(
        "androidx.compose.ui:ui-tooling-preview"
    )

    implementation(
        "androidx.compose.foundation:foundation"
    )

    implementation(
        "androidx.compose.material3:material3"
    )

    implementation(
        "androidx.compose.material:material-icons-extended"
    )


    debugImplementation(
        "androidx.compose.ui:ui-tooling"
    )

    debugImplementation(
        "androidx.compose.ui:ui-test-manifest"
    )


    // =====================================================
    // Lifecycle / ViewModel
    // =====================================================

    implementation(
        "androidx.lifecycle:lifecycle-runtime-ktx:2.10.0"
    )

    implementation(
        "androidx.lifecycle:lifecycle-runtime-compose:2.10.0"
    )

    implementation(
        "androidx.lifecycle:lifecycle-viewmodel-compose:2.10.0"
    )


    // =====================================================
    // Navigation
    // =====================================================

    implementation(
        "androidx.navigation:navigation-compose:2.9.8"
    )


    // =====================================================
    // Hilt
    // =====================================================

    implementation(
        "com.google.dagger:hilt-android:2.60.1"
    )

    ksp(
        "com.google.dagger:hilt-android-compiler:2.60.1"
    )

    implementation(
        "androidx.hilt:hilt-navigation-compose:1.3.0"
    )


    // =====================================================
    // Room Database
    // =====================================================

    val roomVersion =
        "2.8.4"

    implementation(
        "androidx.room:room-runtime:$roomVersion"
    )

    implementation(
        "androidx.room:room-ktx:$roomVersion"
    )

    ksp(
        "androidx.room:room-compiler:$roomVersion"
    )


    // =====================================================
    // Coroutines
    // =====================================================

    implementation(
        "org.jetbrains.kotlinx:kotlinx-coroutines-android:1.10.2"
    )


    // =====================================================
    // Storage Access Framework
    // =====================================================

    implementation(
        "androidx.documentfile:documentfile:1.1.0"
    )


    // =====================================================
    // Coil
    // =====================================================

    implementation(
        "io.coil-kt.coil3:coil-compose:3.3.0"
    )

    implementation(
        "io.coil-kt.coil3:coil-network-okhttp:3.3.0"
    )


    // =====================================================
    // Media3 / ExoPlayer
    // =====================================================

    val media3Version =
        "1.11.0"

    implementation(
        "androidx.media3:media3-exoplayer:$media3Version"
    )

    implementation(
        "androidx.media3:media3-ui:$media3Version"
    )


    // =====================================================
    // DataStore
    // =====================================================

    implementation(
        "androidx.datastore:datastore-preferences:1.2.0"
    )


    // =====================================================
    // Google Play Billing
    // =====================================================

    implementation(
        "com.android.billingclient:billing-ktx:9.1.0"
    )


    // =====================================================
    // Google AdMob
    // =====================================================

    implementation(
        "com.google.android.gms:play-services-ads:25.4.0"
    )


    // =====================================================
    // Google UMP
    // =====================================================

    implementation(
        "com.google.android.ump:user-messaging-platform:4.0.0"
    )


    // =====================================================
    // Unit Tests
    // =====================================================

    testImplementation(
        "junit:junit:4.13.2"
    )

    testImplementation(
        "org.jetbrains.kotlinx:kotlinx-coroutines-test:1.10.2"
    )


    // =====================================================
    // Instrumentation Tests
    // =====================================================

    androidTestImplementation(
        "androidx.test.ext:junit:1.3.0"
    )

    androidTestImplementation(
        "androidx.test.espresso:espresso-core:3.7.0"
    )

    androidTestImplementation(
        "androidx.compose.ui:ui-test-junit4"
    )
}