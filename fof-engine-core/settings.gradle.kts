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
rootProject.name = "fof-engine-core"
// Optional composite builds (if you unzip sibling projects side-by-side)
val parent = settingsDir.parentFile
listOf(
    "fof-engine-spec",
    "fof-engine-runtime",
    "fof-engine-navigation",
    "fof-engine-analytics",
    "fof-engine-data",
    "fof-network-api"
).forEach { name ->
    val f = File(parent, name)
    if (f.exists()) {
        includeBuild(f)
    }
}
