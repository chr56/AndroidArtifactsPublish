/*
 * Copyright (c) 2022~2026 chr_56
 */

package tools.release

import com.android.build.api.artifact.SingleArtifact
import com.android.build.api.variant.ApplicationVariant
import com.android.build.api.variant.BuiltArtifact
import com.android.build.api.variant.BuiltArtifacts
import org.gradle.api.DefaultTask
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.provider.ListProperty
import org.gradle.api.provider.Property
import org.gradle.api.provider.Provider
import org.gradle.api.provider.SetProperty
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.Internal
import org.gradle.api.tasks.Nested
import org.gradle.api.tasks.TaskAction
import tools.release.file.assureDir
import tools.release.file.hashValidationFile
import tools.release.git.getGitHash
import tools.release.text.NameGenerator
import tools.release.text.NameSegment
import tools.release.text.canonicalName
import tools.release.text.commonPrefix
import tools.release.zip.gzip
import java.io.File

abstract class PublishArtifactsTask : DefaultTask() {

    init {
        description = "Publish Artifacts to target directory"
    }

    @get:Input
    abstract val artifactName: Property<String>

    @get:Input
    abstract val hashAlgorithm: SetProperty<String>

    @get:Internal
    abstract val outputDirectory: DirectoryProperty

    @get:Internal
    abstract val nameStyle: ListProperty<NameSegment>

    @get:Nested
    abstract val variantMetadata: Property<VariantMetadata>

    @TaskAction
    fun publish() {
        val metadata = variantMetadata.get()

        val builtApkArtifacts: BuiltArtifacts? = metadata.builtArtifactsLoader.get().load(metadata.apkDirectory.get())
        if (builtApkArtifacts == null) {
            println("No apks generated!")
            return
        }

        val variantName: String = metadata.variantName.get()
        val destinationDir: File = File(outputDirectory.asFile.get(), variantName).assureDir()
        val variantVersionName = metadata.variantVersionName

        val mappingFile = metadata.mappingFile.orNull?.asFile
        val builtArtifacts = builtApkArtifacts.elements
        exportArtifact(
            variantName,
            variantVersionName,
            builtArtifacts,
            mappingFile,
            artifactName.get(),
            nameStyle.get(),
            destinationDir,
            hashAlgorithm.get(),
        )
    }

    companion object {

        fun configuration(
            task: PublishArtifactsTask,
            extension: AndroidArtifactsPublishExtension?,
            artifactName: String,
            variant: ApplicationVariant,
        ) = with(task.project) {
            val outputDirectoryPath = extension?.outputDir ?: Constants.DEFAULT_PRODUCTS_DIR
            task.artifactName.set(artifactName)
            task.outputDirectory.set(
                File(rootDir, outputDirectoryPath)
            )
            task.hashAlgorithm.convention(
                extension?.hashAlgorithm?.takeIf { it.isNotEmpty() } ?: Default.HashAlgorithm
            )
            task.nameStyle.convention(
                extension?.nameStyle?.takeIf { it.isNotEmpty() }
                    ?: Default.nameStyle(variant.buildType == "debug") { providers.getGitHash(true) }
            )
            task.variantMetadata.set(
                objects.newInstance(VariantMetadata::class.java).apply {
                    variantName.set(variant.canonicalName)
                    applicationId.set(variant.applicationId)
                    namespace.set(variant.namespace)

                    val variantVersionNames = objects.listProperty(String::class.java).empty()
                    for (output in variant.outputs) {
                        // to avoid breaking Gradle Configuration Cache for devived lazy providers
                        variantVersionNames.addAll(
                            output.versionName.map { listOf(it) }.orElse(emptyList())
                        )
                    }
                    variantVersionName.set(variantVersionNames.map { it.commonPrefix() })

                    builtArtifactsLoader.set(variant.artifacts.getBuiltArtifactsLoader())
                    apkDirectory.set(variant.artifacts.get(SingleArtifact.APK))
                    mappingFile.set(variant.artifacts.get(SingleArtifact.OBFUSCATION_MAPPING_FILE))
                }
            )
        }

        private fun exportArtifact(
            variantName: String,
            variantVersionName: Provider<String>,
            artifacts: Collection<BuiltArtifact>,
            mapping: File?,
            artifactName: String,
            nameStyle: List<NameSegment>,
            destinationDir: File,
            enabledHashAlgorithm: Collection<String>,
            overwrite: Boolean = true,
        ) {

            for (artifact in artifacts) {
                val apkName = NameGenerator.generateApkName(artifactName, variantName, variantVersionName, artifact, nameStyle)
                val destination = File(destinationDir, "$apkName.apk")
                val file = File(artifact.outputFile)
                file.copyTo(destination, overwrite)
                for (algorithm in enabledHashAlgorithm) {
                    destination.hashValidationFile(algorithm)
                }
                notify(destination)
            }

            if (mapping != null && mapping.exists()) {
                val mappingName = NameGenerator.generateMappingName(artifactName, variantName, variantVersionName, nameStyle)
                val destination = File(destinationDir, "$mappingName.txt.gz")
                val file = mapping.gzip()
                file.copyTo(destination, overwrite)
                notify(destination)
            }
        }

        private fun notify(file: File) {
            val osName = System.getProperty("os.name").lowercase()
            val location =
                if (osName.contains("windows")) {
                    file.toURI().toString().replace("file:/", "file:///")
                } else {
                    file.toURI().toString()
                }
            println("Copied! $location")
        }
    }


}