// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false
    id("org.jetbrains.kotlin.plugin.serialization") version "2.2.10" apply false
    alias(libs.plugins.detekt) apply false
}

tasks.register("detektAll") {
    group = "verification"
    description = "Run Detekt static analysis for app module"
    dependsOn(":app:detekt")
}

tasks.register("lintAll") {
    group = "verification"
    description = "Run Kotlin style lint (ktlint) and Android lint for app module"
    dependsOn(":app:ktlintCheck", ":app:lint")
}

tasks.register("formatAll") {
    group = "formatting"
    description = "Format Kotlin code with ktlint in app module"
    dependsOn(":app:ktlintFormat")
}
