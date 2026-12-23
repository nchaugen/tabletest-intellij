# AGENTS.md

This is the canonical guidance file for all coding agents working in this repository.
Agent-specific instruction files should reference this file instead of duplicating content.

## Project Overview

IntelliJ Platform plugin providing language support for TableTest – a data-driven testing format for JUnit. The plugin adds syntax highlighting, auto-formatting of table columns, and language injection into `@TableTest` annotations in Java and Kotlin files.

## Build Commands

```bash
./gradlew build                    # Build the plugin
./gradlew test                     # Run all tests
./gradlew test --tests "TableTestCodeInsightTest.testFormatter"  # Run single test
./gradlew runIde                   # Launch IDE sandbox with plugin
./gradlew buildPlugin              # Create distribution JAR
```

## Architecture

### Grammar & Parser (GrammarKit + JFlex)

- `src/main/kotlin/.../TableTest.bnf` - BNF grammar defining table syntax (headers, rows, elements)
- `src/main/kotlin/.../TableTest.flex` - JFlex lexer with token definitions
- `src/main/gen/` - Auto-generated parser and PSI classes (regenerated on build)

### Core Components

| Component                              | Purpose                              |
|----------------------------------------|--------------------------------------|
| `TableTestLanguage.kt`                 | Language singleton (ID: "TableTest") |
| `TableTestFileType.kt`                 | Registers `.table` file extension    |
| `TableTestParserDefinition.kt`         | Connects lexer, parser, PSI          |
| `TableTestFormattingModelBuilder.kt`   | Entry point for formatting           |
| `TableTestBlock/RowBlock/CellBlock.kt` | Pipe alignment and spacing           |
| `TableTestProblems.kt`                 | Rules that the grammar cannot express |
| `TableTestSyntaxHighlighter.kt`        | Token-to-color mapping               |

### Language Injection

- `META-INF/injections.xml` - Injects TableTest into `@TableTest` annotation values
- Uses `injector-id="java"` pattern matching on annotation FQNs `io.github.nchaugen.tabletest.junit.TableTest` and `org.tabletest.junit.TableTest`
- Kotlin code imports and uses this same Java annotation, so auto-injection works in both languages
- The `//language=tabletest` hint can also be used and is useful during development before the tabletest library is on the classpath

### Formatting Logic

The formatter handles four concerns: indentation, row alignment, column alignment, and value formatting. See [FEATURES.md](FEATURES.md) for details.

Key implementation points:
- Pipe alignment uses `Alignment.createAlignment(true)` shared across rows
- Indentation is delegated to host formatter via `InjectedFormattingOptionsProvider`
- First column alignment ensures header and data rows align

## Test Structure

See [TEST-STRATEGY.md](TEST-STRATEGY.md) for the full testing strategy.

**Key principle**: Context-independent logic (lexer, parser, alignment, spacing) is tested once with `.table` files. Context-dependent logic (indentation, boundary handling) has targeted tests per context.

Test data in `src/test/testData/` - pairs of input files and expected outputs.

`src/test/testData/spec` is a copy of the fixtures of `tabletest-spec`, which decide what is valid and how a table formats. Copy them again with `scripts/sync-fixtures.sh`; before a release, `scripts/sync-fixtures.sh --check` must pass. `TableTestSpecFixturesTest` lists the cases that the plugin leaves by choice.

**Known test framework bug**: `CodeStyleManager.reformat()` corrupts output when injected content has inconsistent indentation. Tests use `reformatText()` as a workaround. See the [JetBrains bug report](https://platform.jetbrains.com/t/codestylemanager-reformat-produces-corrupted-output-for-injected-content-with-inconsistent-indentation/3504) for details.

## Plugin Configuration

Main config: `src/main/resources/META-INF/plugin.xml`
- Dependencies: `com.intellij.modules.platform`, `org.intellij.intelliLang` (optional)
- Platform: IntelliJ 2025.2+ (build 242+)
