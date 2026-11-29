package tools.release

import com.android.build.api.variant.BuiltArtifactsLoader
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.provider.ListProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.Internal

abstract class VariantMetadata {

    @get:Internal
    abstract val variantName: Property<String>

    @get:Internal
    abstract val applicationId: Property<String>

    @get:Internal
    abstract val namespace: Property<String>

    @get:Internal
    abstract val variantVersionName: Property<String>

    @get:Internal
    abstract val builtArtifactsLoader: Property<BuiltArtifactsLoader>

    @get:Internal
    abstract val apkDirectory: DirectoryProperty

    @get:Internal
    abstract val mappingFile: RegularFileProperty
}