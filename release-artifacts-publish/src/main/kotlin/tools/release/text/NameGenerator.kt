/*
 *  Copyright (c) 2022~2024 chr_56
 */

package tools.release.text

import com.android.build.api.variant.BuiltArtifact
import org.gradle.api.provider.Provider

object NameGenerator {

    internal fun generateApkName(
        name: String,
        variantName: String,
        versionName: Provider<String>,
        artifact: BuiltArtifact,
        style: List<NameSegment>,
    ): String = "${name}_${generate(style, variantName, versionName, artifact)}"

    internal fun generateMappingName(
        name: String,
        variantName: String,
        versionName: Provider<String>,
        style: List<NameSegment>,
    ): String = "${name}_mapping_${generate(style, variantName, versionName)}"

    private fun generate(
        style: List<NameSegment>,
        variantName: String,
        versionName: Provider<String>,
        artifact: BuiltArtifact? = null,
    ): String = style.mapNotNull { it.produce(variantName, artifact) { versionName.orNull } }.joinToString("_")
}