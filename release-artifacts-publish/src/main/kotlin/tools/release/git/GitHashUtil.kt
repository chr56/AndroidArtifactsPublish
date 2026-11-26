/*
 * Copyright (c) 2022~2026 chr_56
 */

package tools.release.git

import org.gradle.api.Project
import org.gradle.api.provider.ProviderFactory
import org.gradle.process.ExecSpec

@Deprecated(
    "Use `ProviderFactory.getGitHash`",
    ReplaceWith("providers.getGitHash(shortHash)")
)
fun Project.getGitHash(shortHash: Boolean, rev: String = "HEAD"): String? =
    providers.exec {
        runGitRevParse(shortHash, rev)
    }.standardOutput.asText?.get()

fun ProviderFactory.getGitHash(shortHash: Boolean, rev: String = "HEAD"): String? =
    exec {
        runGitRevParse(shortHash, rev)
    }.standardOutput.asText?.get()

internal fun ExecSpec.runGitRevParse(shortHash: Boolean, rev: String = "HEAD") {
    if (shortHash) {
        commandLine("git", "rev-parse", "--short", rev)
    } else {
        commandLine("git", "rev-parse", rev)
    }
}