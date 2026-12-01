package tools.release

import com.android.build.api.variant.BuiltArtifactsLoader
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.Internal

abstract class VariantArtifactMetadata {

    @get:Internal
    abstract val linkedVariantName: Property<String>

    @get:Internal
    abstract val builtArtifactsLoader: Property<BuiltArtifactsLoader>

    @get:Internal
    abstract val apkDirectory: DirectoryProperty

    @get:Internal
    abstract val mappingFile: RegularFileProperty

    @get:Internal
    abstract val bundleFile: RegularFileProperty

    @get:Internal
    abstract val aarFile: RegularFileProperty
}