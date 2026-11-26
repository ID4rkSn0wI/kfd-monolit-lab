# Repository Analyzer — Monolith

## Monolithic Application

The tool recursively scans regular UTF-8 text files with the `.kt`, `.kts`, and `.md` extensions.

It skips the `.git`, `.gradle`, and `build` directories and symbolic links. It produces two reports:

- **By extension:** the number of files and the total number of lines, sorted alphabetically by extension.
- **Top 3 files:** the files with the most lines, sorted by descending line count and then by relative path.

An empty file contributes zero lines. A final line without a trailing newline is still counted. If there are fewer
than three matching files, all matching files are shown. If no files match, both reports are empty.
Invalid input causes the CLI to print an error and return a nonzero exit code.

## Running the Analyzer

From the repository root on Linux or macOS:

```bash
bash ./gradlew run --args="." --console=plain
```

On Windows:

```powershell
.\gradlew.bat run --args="." --console=plain
```

Replace `.` with the path to the directory you want to analyze. The program accepts exactly one argument.

## Example: Four Files

The test `RepositoryAnalyzerTest.reportsBothSummariesForFourFiles` creates this directory structure:

| Path | Contents |
| --- | --- |
| `src/A.kt` | `package sample\nclass A` |
| `src/B.kt` | `package sample\nclass B\n` |
| `README.md` | Empty file |
| `notes.txt` | `ignored` |

Expected output when analyzing that directory:

```text
By extension:
kt: 2 files, 4 lines
md: 1 file, 0 lines
Top 3 files:
src/A.kt: 2 lines
src/B.kt: 2 lines
README.md: 0 lines
```

The `.txt` file is ignored because its extension is not included in the supported set.

## Tests and Build

Run the complete build:

```bash
bash ./gradlew build --console=plain
```

On Windows:

```powershell
.\gradlew.bat build --console=plain
```

The tests cover both reports for the four-file example, an empty directory, all three supported extensions,
ignored directories and extensions, selection of the top three among four matching files, symbolic links,
invalid paths, and a missing CLI argument.

## Repository Links(ToDo)

- [Monolith commit]()
- [`hw/repo-analyzer` branch]()
- [GitHub CI pipelines for this branch]()

## Expected results

| Compilation task | Prediction after the change |
| --- | --- |
| `:core:compileKotlin` | Re-executed (not `UP-TO-DATE`) |
| `:cli:compileKotlin` | `UP-TO-DATE` cause public API won't change |

The `:core` source changed, so Gradle is expected to recompile it.
Because the edit does not change the public API seen by `:cli`, its Kotlin compilation may remain `UP-TO-DATE`.

## Next Stage

The next stage will split the project into `:core` (file traversal, counting, and sorting) and
`:cli` (arguments, output, and exit codes).
