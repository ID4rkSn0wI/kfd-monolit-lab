package analyzer

import java.nio.file.Files
import java.nio.file.Path
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

class CliTest {
    @TempDir
    lateinit var root: Path

    private fun write(path: String, content: String): Path {
        val file = root.resolve(path)
        Files.createDirectories(file.parent)
        Files.writeString(file, content)
        return file
    }

    @Test
    fun printsBothReportsForFourFiles() {
        write("src/A.kt", "package sample\nclass A")
        write("src/B.kt", "package sample\nclass B\n")
        write("README.md", "")
        write("notes.txt", "ignored")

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
