plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.aboutlibraries)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
    alias(libs.plugins.kover)
    alias(libs.plugins.androidx.room)
}

room {
    schemaDirectory("$projectDir/schemas")
}

// La release passe sa version (-PversionApp=0.1.0) ; en local l'app reste en « dev »
val versionApp: String? = providers.gradleProperty("versionApp").orNull

// 0.1.0 -> 100, 1.13.4 -> 11304 : chaque version publiée a un code plus grand que la précédente
fun codeDeVersion(version: String): Int {
    val (majeure, mineure, correctif) = version.split(".").map(String::toInt)
    return majeure * 10_000 + mineure * 100 + correctif
}

// Le keystore n'existe que dans la CI de release, décodé depuis les secrets
val keystore: String? = providers.environmentVariable("KEYSTORE_PATH").orNull

android {
    namespace = "com.example.m1_android_project"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.m1_android_project"
        minSdk = 26
        targetSdk = 37
        versionCode = versionApp?.let(::codeDeVersion) ?: 1
        versionName = versionApp ?: "dev"

        testInstrumentationRunner = "com.example.m1_android_project.HiltTestRunner"
    }

    signingConfigs {
        if (keystore != null) {
            create("release") {
                storeFile = file(keystore)
                storePassword = providers.environmentVariable("KEYSTORE_PASSWORD").get()
                keyAlias = providers.environmentVariable("KEY_ALIAS").get()
                keyPassword = providers.environmentVariable("KEY_PASSWORD").get()
            }
        }
    }

    buildTypes {
        release {
            signingConfig = signingConfigs.findByName("release")
            optimization {
                enable = true
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.core.splashscreen)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.androidx.hilt.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.startup.runtime)
    implementation(libs.coil.compose)
    implementation(libs.coil.network.okhttp)
    implementation(libs.hilt.android)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.okhttp)
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.kotlinx.serialization)
    implementation(libs.rive.android)
    ksp(libs.androidx.room.compiler)
    ksp(libs.hilt.compiler)
    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.mockk)
    testImplementation(libs.turbine)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.room.testing)
    androidTestImplementation(libs.hilt.android.testing)
    kspAndroidTest(libs.hilt.compiler)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}

kover {
    reports {
        filters {
            excludes {
                // Composables
                annotatedBy("androidx.compose.runtime.Composable")
                classes("*.ComposableSingletons$*")

                // Code généré par Hilt
                annotatedBy(
                    "dagger.internal.DaggerGenerated",
                    "dagger.hilt.codegen.OriginatingElement",
                )
                packages("hilt_aggregated_deps", "dagger.hilt.internal")
                classes(
                    "*.Hilt_*",
                    "*_HiltModules*",
                    "*_*Factory\$InstanceHolder",
                )

                // Code généré par Room
                classes("*_Impl", "*_Impl$*")
            }
        }

        // La CI échoue sous 70 % des lignes
        verify {
            rule {
                minBound(70)
            }
        }
    }
}
