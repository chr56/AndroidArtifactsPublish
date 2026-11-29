/*
 *  Copyright (c) 2022~2024 chr_56
 */

package tools.release.text

import com.android.build.api.variant.BuiltArtifact
import com.android.build.api.variant.FilterConfiguration

sealed class NameSegment(val code: Char) {

    internal abstract fun produce(variantName: String, artifact: BuiltArtifact?, variantVersionName: () -> String?): CharSequence?

    data object VersionName : NameSegment('V') {
        override fun produce(variantName: String, artifact: BuiltArtifact?, variantVersionName: () -> String?): CharSequence? =
            artifact?.versionName ?: variantVersionName()
    }

    data object Abi : NameSegment('A') {
        override fun produce(variantName: String, artifact: BuiltArtifact?, variantVersionName: () -> String?): CharSequence? {
            if (artifact == null) return null
            val abiList =
                artifact.filters
                    .filter { it.filterType == FilterConfiguration.FilterType.ABI }
                    .takeIf { it.isNotEmpty() }
            return abiList?.joinToString(separator = "-") ?: "universal"
        }
    }

    data object Favor : NameSegment('F') {

        override fun produce(variantName: String, artifact: BuiltArtifact?, variantVersionName: () -> String?): CharSequence =
            variantName
    }

    data object Time : NameSegment('T') {

        override fun produce(variantName: String, artifact: BuiltArtifact?, variantVersionName: () -> String?): CharSequence =
            currentTimeString
    }

    class GitHash(val hash: String) : NameSegment('h') {

        override fun produce(variantName: String, artifact: BuiltArtifact?, variantVersionName: () -> String?): CharSequence =
            hash
    }
}