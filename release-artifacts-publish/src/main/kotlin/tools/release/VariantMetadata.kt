package tools.release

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

}