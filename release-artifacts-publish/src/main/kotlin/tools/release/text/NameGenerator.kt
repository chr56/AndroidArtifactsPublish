/*
 *  Copyright (c) 2022~2026 chr_56
 */

package tools.release.text

import com.android.build.api.variant.BuiltArtifact
import org.gradle.api.provider.ListProperty
import org.gradle.api.provider.Property
import org.gradle.api.provider.Provider
import tools.release.Constants


class NameGenerator(
    val artifactName: Property<String>,
    val segments: ListProperty<NameSegment>,
    val variantName: Provider<String>,
    val variantVersionName: Provider<String>,
) {

    internal fun generateApkName(artifact: BuiltArtifact): String =
        "${artifactName.get()}_${generate(artifact)}"

    internal fun generateNameFor(type: String): String =
        when (type) {
            Constants.ARTIFACT_AAR -> "${artifactName.get()}_${generate(null)}.aar"
            Constants.ARTIFACT_MAPPING -> "${artifactName.get()}_mapping_${generate(null)}.txt"
            Constants.ARTIFACT_BUNDLE -> "${artifactName.get()}_${generate(null)}.aab"
            else -> "${artifactName.get()}.$type"
        }

    private fun generate(artifact: BuiltArtifact? = null): String {
        return segments.get().mapNotNull {
            it.produce(variantName.get(), artifact) { variantVersionName.orNull }
        }.joinToString("_")
    }
}