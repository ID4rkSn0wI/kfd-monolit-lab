package analyzer

import java.io.File
import java.nio.file.Files

data class RepositoryAnalysis(
    val byExtension: Map<String, Summary>,
    val topFiles: List<FileStat>
)

fun analyzeDirectory(root: File): RepositoryAnalysis {
    require(root.isDirectory && !Files.isSymbolicLink(root.toPath())) {
        "Not a directory: $root"
    }

    val ignoredDirectories = setOf(".git", ".gradle", "build")
    val allowedExtensions = setOf("kt", "kts", "md")

    // Skip excluded directories before descending into them.
    val files = root.walkTopDown()
        .onEnter { directory ->
            (directory == root || directory.name !in ignoredDirectories) &&
                !Files.isSymbolicLink(directory.toPath())
        }
        .filter { file ->
            file.isFile &&
                !Files.isSymbolicLink(file.toPath()) &&
                file.extension in allowedExtensions
        }
        .map { file ->
            // Read each matching file once and keep its path relative to the root.
            FileStat(
                path = file.relativeTo(root).invariantSeparatorsPath,
                lines = file.useLines { lines -> lines.count() }
            )
        }
        .toList()

    // Reuse the existing summary function for each extension group.
    val byExtension = files
        .groupBy { File(it.path).extension }
        .toSortedMap()
        .mapValues { (_, group) -> summarize(group) }

    // Break line-count ties by relative path for deterministic results.
    val topFiles = files
        .sortedWith(
            compareByDescending<FileStat> { it.lines }.thenBy { it.path }
        )
        .take(3)

    return RepositoryAnalysis(byExtension, topFiles)
}
