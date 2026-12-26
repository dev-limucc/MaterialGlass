plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.compose)
    `maven-publish`
}

// JitPack passes both in when it builds a tag or a commit. Built locally, it's a snapshot.
group = providers.environmentVariable("GROUP").orElse("com.github.dev-limucc").get()
version = providers.environmentVariable("VERSION").orElse("0.1.0-SNAPSHOT").get()

android {
    // Not the packages' name: the sample app has that one as its namespace.
    namespace = "dev.supergooey.materialglass.library"
    // 37.1: Compose 1.13 (progressive blur) won't compile against less.
    compileSdk {
        version = release(37) {
            minorApiLevel = 1
        }
    }

    defaultConfig {
        minSdk = 34
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlin {
        compilerOptions {
            jvmTarget = org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_11
        }
    }
    buildFeatures {
        compose = true
    }
    // Off by default in a library. The toolbar's default FAB icon is one.
    androidResources {
        enable = true
    }
    publishing {
        singleVariant("release") {
            withSourcesJar()
        }
    }
}

dependencies {
    // In the components' signatures (Modifier, Color, Dp, SnackbarHostState,
    // FloatingToolbarColors...), so whoever uses them needs these too.
    api(platform(libs.androidx.compose.bom))
    api(libs.androidx.ui)
    api(libs.androidx.ui.graphics)
    api(libs.androidx.foundation)
    api(libs.androidx.material3)

    // BackHandler, for the menus.
    implementation(libs.androidx.activity.compose)
    // The default icons only.
    implementation(libs.androidx.material.icons.extended)

    testImplementation(libs.junit)
}

publishing {
    publications {
        register<MavenPublication>("release") {
            artifactId = "materialglass"
            afterEvaluate { from(components["release"]) }
            pom {
                name = "Material Glass"
                description = "Liquid glass components for Material 3 Expressive in Jetpack Compose. A fork of Rahkeen/MaterialGlass."
                url = "https://github.com/dev-limucc/MaterialGlass"
                licenses {
                    license {
                        name = "MIT License"
                        url = "https://github.com/dev-limucc/MaterialGlass/blob/main/LICENSE"
                    }
                }
            }
        }
    }
}
