# Repository Analyzer

## Modular Application

The analyzer is a Kotlin command-line application split into two Gradle modules:

- `:core` handles file traversal, counting, and sorting.
- `:cli` handles arguments, output, and exit codes, and depends on `:core` via `implementation(project(":core"))`.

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
bash ./gradlew :cli:run --args="." --console=plain
```

On Windows:

```powershell
.\gradlew.bat :cli:run --args="." --console=plain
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
invalid paths, and a missing CLI argument. Calculation tests run independently with `:core:test`.

## Repository Links

- [Monolith commit](https://github.com/ID4rkSn0wI/kfd-monolit-lab/commit/8a62fab3778102d939f06df16069e32abf1f6f59)
- [Modules commit](https://github.com/ID4rkSn0wI/kfd-monolit-lab/commit/a76440d48f4ae914afbaf5b0204501ebea8c69a7)
- [`hw/repo-analyzer` branch](https://github.com/ID4rkSn0wI/kfd-monolit-lab/tree/hw/repo-analyzer)
- [GitHub CI pipelines for this branch](https://github.com/ID4rkSn0wI/kfd-monolit-lab/actions/runs/)

## Incremental Build Experiment

The implementation of `summarize()` in `:core` was changed from `sumOf` to `fold` 
without modifying its public API or behavior.

Both builds were performed using `gradlew build --console=plain`, without running `clean` between them.

| Compilation task | Prediction after the change | Actual result |
| --- | --- | --- |
| `:core:compileKotlin` | Re-executed (not `UP-TO-DATE`) | Re-executed |
| `:cli:compileKotlin` | `UP-TO-DATE` because the public API remains unchanged | `UP-TO-DATE` |

Both predictions were confirmed. Gradle re-executed the compilation of `:core` because its implementation changed, 
while the compilation of `:cli` remained `UP-TO-DATE` because the public API of `:core` was unchanged. 
Tests in both modules were executed successfully to verify that the updated implementation 
preserved the application's behavior.
