package analyzer

import java.io.File
import kotlin.system.exitProcess

fun runAnalyzer(
    args: Array<String>,
    output: Appendable = System.out,
    error: Appendable = System.err
): Int {
    if (args.size != 1) {
        error.appendLine("Usage: repo-analyzer <directory>")
        return 1
    }

    // Keep error reporting in the CLI; the analyzer handles only file analysis.
    val analysis = try {
        analyzeDirectory(File(args[0]))
    } catch (exception: IllegalArgumentException) {
        error.appendLine(exception.message ?: "Invalid directory")
        return 1
    }

    output.appendLine("By extension:")
    for ((extension, summary) in analysis.byExtension) {
        val fileLabel = if (summary.files == 1) "file" else "files"
        output.appendLine("${extension}: ${summary.files} $fileLabel, ${summary.totalLines} lines")
    }

    output.appendLine("Top 3 files:")
    for (file in analysis.topFiles) {
        output.appendLine("${file.path}: ${file.lines} lines")
    }

    return 0
}

fun main(args: Array<String>) {
    val status = runAnalyzer(args)
    if (status != 0) exitProcess(status)
}
