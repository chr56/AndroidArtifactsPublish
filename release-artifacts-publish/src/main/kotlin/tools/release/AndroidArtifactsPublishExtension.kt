package tools.release

import tools.release.text.NameSegment


abstract class AndroidArtifactsPublishExtension {

    /**
     * target output directory path
     */
    abstract var outputDir: String?

    /**
     * hash methods
     * @see [tools.release.file.HashAlgorithm]
     */
    abstract var hashAlgorithm: Set<String>?


    /**
     * style of naming
     * @see [NameSegment]
     */
    abstract var nameStyle: List<NameSegment>?

}