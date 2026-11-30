plugins {
    kotlin("jvm") version "2.4.21"
    kotlin("plugin.serialization") version "2.4.21"
}

subprojects {
    apply(plugin = "kotlin")
    apply(plugin = "org.jetbrains.kotlin.plugin.serialization")

    sourceSets {
        main {
            kotlin.srcDir("src")
        }
    }

    dependencies {
        implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.13.0")
        implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.11.0")
        implementation("tools.aqua:z3-turnkey:5.3.3")

        if (project.name != "common")
            implementation(project(":common"))
    }
}

tasks {
    wrapper {
        gradleVersion = "9.1.0"
    }
}
