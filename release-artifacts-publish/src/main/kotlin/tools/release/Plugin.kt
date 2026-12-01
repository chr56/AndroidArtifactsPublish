/*
 * Copyright (c) 2022~2023 chr_56
 */

package tools.release

import org.gradle.api.Plugin
import org.gradle.api.Project

class AndroidArtifactsPublishPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        target.plugins.findPlugin(ANDROID_GRADLE_PLUGIN_APP)
            ?: target.plugins.findPlugin(ANDROID_GRADLE_PLUGIN_LIBRARY)
            ?: throw RuntimeException("Android Gradle Plugin not found!")
        target.extensions.create(Constants.EXTENSION, AndroidArtifactsPublishExtension::class.java)
    }

    companion object {
        private const val ANDROID_GRADLE_PLUGIN_APP = "com.android.application"
        private const val ANDROID_GRADLE_PLUGIN_LIBRARY = "com.android.library"
    }
}