/*
 * Copyright (c) 2022~2026 chr_56
 */

package tools.release

import com.android.build.api.artifact.SingleArtifact
import com.android.build.api.variant.ApplicationVariant
import com.android.build.api.variant.BuiltArtifact
import com.android.build.api.variant.BuiltArtifacts
import com.android.build.api.variant.Variant
import org.gradle.api.DefaultTask
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.provider.ListProperty
import org.gradle.api.provider.Property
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

    @get:Nested
    abstract val variantArtifactMetadata: Property<VariantArtifactMetadata>

    @TaskAction
    fun publish() {
        val metadata = variantMetadata.orNull ?: return
        val nameGenerator = NameGenerator(artifactName, nameStyle, metadata.variantName, metadata.variantVersionName)

        val artifactMetadata = variantArtifactMetadata.orNull ?: return
        val loader = artifactMetadata.builtArtifactsLoader.orNull ?: return

        val variantName: String = metadata.variantName.get()
        val destinationDir: File = File(outputDirectory.asFile.get(), variantName).assureDir()
        val enabledHashAlgorithm: Set<String> = hashAlgorithm.orNull ?: emptySet()

        val apkDirectory = artifactMetadata.apkDirectory.orNull
        if (apkDirectory != null) {
            val artifacts: BuiltArtifacts? = loader.load(apkDirectory)
            if (artifacts != null) {
                exportApks(
                    nameGenerator, destinationDir,
                    artifacts.elements,
                    enabledHashAlgorithm,
                )
            }
        }

        val mappingFile = artifactMetadata.mappingFile.orNull?.asFile
        if (mappingFile != null) {
            exportCompressedFile(
                nameGenerator, destinationDir,
                Constants.ARTIFACT_MAPPING, mappingFile,
                emptySet(),
            )
        }

        val aarFile = artifactMetadata.aarFile.orNull?.asFile
        if (aarFile != null) {
            exportFile(
                nameGenerator, destinationDir,
                Constants.ARTIFACT_AAR, aarFile,
                emptySet(),
            )
        }

//        val bundleFile = artifactMetadata.bundleFile.orNull?.asFile
//        if (bundleFile != null) {
//            exportFile(
//                nameGenerator, destinationDir,
//                Constants.ARTIFACT_BUNDLE, bundleFile,
//                enabledHashAlgorithm
//            )
//        }
    }

    companion object {

        fun configuration(
            task: PublishArtifactsTask,
            extension: AndroidArtifactsPublishExtension?,
            artifactName: String,
            variant: Variant,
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
                    namespace.set(variant.namespace)
                    if (variant is ApplicationVariant) {
                        applicationId.set(variant.applicationId)
                        val variantVersionNames = objects.listProperty(String::class.java).empty()
                        for (output in variant.outputs) {
                            // to avoid breaking Gradle Configuration Cache for devived lazy providers
                            variantVersionNames.addAll(
                                output.versionName.map { listOf(it) }.orElse(emptyList())
                            )
                        }
                        variantVersionName.set(variantVersionNames.map { it.commonPrefix() })
                    }
                }
            )
            task.variantArtifactMetadata.set(
                objects.newInstance(VariantArtifactMetadata::class.java).apply {
                    linkedVariantName.set(variant.canonicalName)
                    builtArtifactsLoader.set(variant.artifacts.getBuiltArtifactsLoader())

                    apkDirectory.set(variant.artifacts.get(SingleArtifact.APK))
                    mappingFile.set(variant.artifacts.get(SingleArtifact.OBFUSCATION_MAPPING_FILE))
                    bundleFile.set(variant.artifacts.get(SingleArtifact.BUNDLE))
                    aarFile.set(variant.artifacts.get(SingleArtifact.AAR))
                }
            )
        }

        private fun exportApks(
            generator: NameGenerator,
            destinationDir: File,
            artifacts: Collection<BuiltArtifact>,
            enabledHashAlgorithm: Collection<String>,
            overwrite: Boolean = true,
        ) {
            for (artifact in artifacts) {
                val apkName = generator.generateApkName(artifact)
                val destination = File(destinationDir, "$apkName.apk")
                val file = File(artifact.outputFile)
                file.copyTo(destination, overwrite)
                for (algorithm in enabledHashAlgorithm) {
                    destination.hashValidationFile(algorithm)
                }
                notify(destination)
            }
        }

        private fun exportFile(
            generator: NameGenerator,
            destinationDir: File,
            type: String,
            file: File,
            enabledHashAlgorithm: Collection<String>,
            overwrite: Boolean = true,
        ) {
            if (file.exists()) {
                val name = generator.generateNameFor(type)
                val destination = File(destinationDir, name)
                file.copyTo(destination, overwrite)
                for (algorithm in enabledHashAlgorithm) {
                    destination.hashValidationFile(algorithm)
                }
                notify(destination)
            }
        }

        private fun exportCompressedFile(
            generator: NameGenerator,
            destinationDir: File,
            type: String,
            file: File,
            enabledHashAlgorithm: Collection<String>,
            overwrite: Boolean = true,
        ) {
            if (file.exists()) {
                val name = generator.generateNameFor(type)
                val destination = File(destinationDir, "$name.gz")
                val compressed = file.gzip()
                compressed.copyTo(destination, overwrite)
                for (algorithm in enabledHashAlgorithm) {
                    destination.hashValidationFile(algorithm)
                }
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