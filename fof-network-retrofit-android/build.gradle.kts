plugins {
    id("maven-publish")
    id("com.android.library") version "8.6.1"
    kotlin("android") version "2.1.20"
}

group = "com.fof"
version = "0.1.0"

android {
    namespace = "com.fof.network.retrofit"
    compileSdk = 35

    defaultConfig {
        minSdk = 26
    }

    publishing {
        singleVariant("release") {
            withSourcesJar()
        }
    }
}

dependencies {
    implementation("com.fof:fof-network-api:0.1.0")
    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")
}
