/*
 *  Copyright (c) 2022~2026 chr_56
 */

package tools.release

import tools.release.text.NameSegment

object Default {

    val HashAlgorithm: Set<String> get() = setOf("SHA-1", "SHA-256")

    internal fun nameStyle(debugRelease: Boolean, gitHash: () -> String?): List<NameSegment> =
        if (!debugRelease) {
            listOf(NameSegment.VersionName)
        } else {
            listOf(NameSegment.VersionName, NameSegment.GitHash(gitHash()?.trim() ?: "na"), NameSegment.Time)
        }
}