import java.io.File
pluginManagement {
    repositories {
        gradlePluginPortal()
        google()
        mavenCentral()
    }
}
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
    }
}
rootProject.name = "fof-renderer-compose"

// Optional composite builds (if siblings exist)
val parent = settingsDir.parentFile
listOf(
    "fof-engine-spec",
    "fof-engine-runtime",
    "fof-engine-analytics"
).forEach { n ->
    val f = File(parent, n)
    if (f.exists()) includeBuild(f)
}
