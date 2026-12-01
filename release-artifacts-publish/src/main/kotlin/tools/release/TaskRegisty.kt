/*
 * Copyright (c) 2022~2023 chr_56
 */

package tools.release

import com.android.build.api.variant.Variant
import org.gradle.api.tasks.TaskContainer
import org.gradle.kotlin.dsl.findByType
import tools.release.text.canonicalName

/**
 * Java compatible fallback
 * @see [TaskContainer.registerPublishTask]
 */
@JvmName("RegisterPublishTask")
fun registerPublishTask(
    tasks: TaskContainer,
    name: String, variant: Variant,
) = tasks.registerPublishTask(name, variant)

/**
 * register PublishArtifactsTask for specific Variant
 * @param name generic name for artifacts. It would be the prefix of all output
 * @param variant target [Variant] that needs registering
 */
fun TaskContainer.registerPublishTask(
    name: String, variant: Variant,
) {
    val variantName: String = variant.canonicalName
    register("publish$variantName", PublishArtifactsTask::class.java) {
        val extension = project.extensions.findByType<AndroidArtifactsPublishExtension>()
        PublishArtifactsTask.configuration(this, extension, name, variant)
        dependsOn("assemble$variantName")
    }
}