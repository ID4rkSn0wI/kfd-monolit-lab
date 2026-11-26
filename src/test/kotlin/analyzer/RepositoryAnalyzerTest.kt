package analyzer

import java.nio.file.FileSystemException
import java.nio.file.Files
import java.nio.file.Path
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

class RepositoryAnalyzerTest {
    @TempDir
    lateinit var root: Path

    private fun write(path: String, content: String): Path {
        val file = root.resolve(path)
        Files.createDirectories(file.parent)
        Files.writeString(file, content)
        return file
    }

    @Test
    fun reportsBothSummariesForFourFiles() {
        write("src/A.kt", "package sample\nclass A")
        write("src/B.kt", "package sample\nclass B\n")
        write("README.md", "")
        write("notes.txt", "ignored")

        val analysis = analyzeDirectory(root.toFile())
        assertEquals(listOf("kt", "md"), analysis.byExtension.keys.toList())
        assertEquals(
            mapOf("kt" to Summary(2, 4), "md" to Summary(1, 0)),
            analysis.byExtension
        )
        assertEquals(
            listOf(
                FileStat("src/A.kt", 2),
                FileStat("src/B.kt", 2),
                FileStat("README.md", 0)
            ),
            analysis.topFiles
        )

        val output = StringBuilder()
        val error = StringBuilder()
        assertEquals(0, runAnalyzer(arrayOf(root.toString()), output, error))
        assertEquals(
            "By extension:\n" +
                "kt: 2 files, 4 lines\n" +
                "md: 1 file, 0 lines\n" +
                "Top 3 files:\n" +
                "src/A.kt: 2 lines\n" +
                "src/B.kt: 2 lines\n" +
                "README.md: 0 lines\n",
            output.toString()
        )
        assertEquals("", error.toString())
    }

    @Test
    fun emptyDirectoryProducesEmptyReports() {
        val analysis = analyzeDirectory(root.toFile())
        assertTrue(analysis.byExtension.isEmpty())
        assertTrue(analysis.topFiles.isEmpty())
    }

    @Test
    fun skipsIgnoredDirectoriesAndLimitsTheTopThree() {
        write("src/Main.kt", "one")
        write("src/Empty.kt", "")
        write("scripts/Init.kts", "first\nsecond\n")
        write("docs/guide.md", "one\ntwo\nthree")
        write("build/Generated.kt", "not included")
        write(".git/Tracked.kt", "not included")
        write(".gradle/Cache.kts", "not included")
        write("src/notes.txt", "not included")

        val analysis = analyzeDirectory(root.toFile())
        assertEquals(listOf("kt", "kts", "md"), analysis.byExtension.keys.toList())
        assertEquals(
            mapOf(
                "kt" to Summary(2, 1),
                "kts" to Summary(1, 2),
                "md" to Summary(1, 3)
            ),
            analysis.byExtension
        )
        assertEquals(
            listOf(
                FileStat("docs/guide.md", 3),
                FileStat("scripts/Init.kts", 2),
                FileStat("src/Main.kt", 1)
            ),
            analysis.topFiles
        )
    }

    @Test
    fun skipsSymbolicLinksToFilesAndDirectories() {
        val target = write("src/Main.kt", "one")
        try {
            Files.createSymbolicLink(root.resolve("linked.kt"), target)
            Files.createSymbolicLink(root.resolve("linked-src"), target.parent)
        } catch (exception: UnsupportedOperationException) {
            assumeTrue(false, "Symbolic links are unsupported")
        } catch (exception: FileSystemException) {
            assumeTrue(false, "Symbolic links cannot be created")
        }

        val analysis = analyzeDirectory(root.toFile())
        assertEquals(mapOf("kt" to Summary(1, 1)), analysis.byExtension)
        assertEquals(listOf(FileStat("src/Main.kt", 1)), analysis.topFiles)
    }

    @Test
    fun missingOrFilePathReturnsNonzeroExitCode() {
        val file = write("single.kt", "one")
        for (path in listOf(root.resolve("missing"), file)) {
            val error = StringBuilder()
            assertEquals(1, runAnalyzer(arrayOf(path.toString()), StringBuilder(), error))
            assertTrue(error.contains("Not a directory"))
        }

        val error = StringBuilder()
        assertEquals(1, runAnalyzer(emptyArray(), StringBuilder(), error))
        assertTrue(error.contains("Usage:"))
    }
}
