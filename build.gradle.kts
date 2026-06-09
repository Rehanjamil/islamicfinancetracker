import org.jetbrains.kotlin.gradle.targets.js.yarn.yarn

import org.gradle.api.Action
import org.jetbrains.kotlin.gradle.targets.js.nodejs.NodeJsRootPlugin
import org.jetbrains.kotlin.gradle.targets.js.npm.NpmExtension
import org.jetbrains.kotlin.gradle.targets.js.npm.PackageJson
import org.jetbrains.kotlin.gradle.targets.js.npm.tasks.KotlinPackageJsonTask

plugins {
    // this is necessary to avoid the plugins to be loaded multiple times
    // in each subproject's classloader
    alias(libs.plugins.androidApplication) apply false
    alias(libs.plugins.androidMultiplatformLibrary) apply false
    alias(libs.plugins.composeMultiplatform) apply false
    alias(libs.plugins.composeCompiler) apply false
    alias(libs.plugins.kotlinJvm) apply false
    alias(libs.plugins.kotlinMultiplatform) apply false
    alias(libs.plugins.sqlDelight) apply false
}

val jsJodaOverrideVersion = "6.0.1"

rootProject.plugins.withType(NodeJsRootPlugin::class.java) {
    rootProject.extensions.configure(NpmExtension::class.java) {
        override("@js-joda/core", jsJodaOverrideVersion)
    }
}

subprojects {
    tasks.withType(KotlinPackageJsonTask::class.java).configureEach {
        packageJsonHandlers.add(
            object : Action<PackageJson> {
                override fun execute(packageJson: PackageJson) {
                    packageJson.overrides = mapOf("@js-joda/core" to jsJodaOverrideVersion)
                    packageJson.customField("resolutions", mapOf("@js-joda/core" to jsJodaOverrideVersion))
                }
            }
        )
    }
}

yarn.resolution("@js-joda/core", "6.0.1")
