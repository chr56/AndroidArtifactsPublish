/*
 * Copyright (c) 2022~2023 chr_56
 */

package tools.release

import com.android.build.api.variant.ApplicationVariant
import org.gradle.api.tasks.TaskContainer
import org.gradle.kotlin.dsl.findByType
import tools.release.PublishArtifactsTask.Companion.loadConfig
import tools.release.text.canonicalName

/**
 * Java compatible fallback
 * @see [TaskContainer.registerPublishTask]
 */
@JvmName("RegisterPublishTask")
fun registerPublishTask(
    tasks: TaskContainer,
    name: String,
    variant: ApplicationVariant,
) = tasks.registerPublishTask(name, variant)

/**
 * register PublishArtifactsTask for specific ApplicationVariant
 * @param name generic name for artifacts. It would be the prefix of all output
 * @param variant target [ApplicationVariant] that needs registering
 */
fun TaskContainer.registerPublishTask(
    name: String,
    variant: ApplicationVariant,
) {
    val variantName: String = variant.canonicalName
    register(
        "publish$variantName", PublishArtifactsTask::class.java,
        name, variant
    ).configure {
        val extension = project.extensions.findByType<AndroidArtifactsPublishExtension>()
        loadConfig(this, extension, variant)
        dependsOn("assemble$variantName")
    }
}