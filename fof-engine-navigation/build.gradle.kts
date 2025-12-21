    plugins {
        kotlin("multiplatform") version "2.1.20"
id("com.android.library") version "8.6.1"
    }

    group = "com.fof"
    version = "0.1.0"

    kotlin {
        androidTarget()
        iosX64()
        iosArm64()
        iosSimulatorArm64()

        sourceSets {
            val commonMain by getting {
                dependencies {
                    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.10.2")
                }
            }
            val commonTest by getting {
                dependencies {
                    implementation(kotlin("test"))
                }
            }

        }
    }

    android {
        namespace = "com.fof.engine.navigation"
        compileSdk = 35

        defaultConfig {
            minSdk = 26
        }
    }
