# TableTest Plugin Changelog

## [Unreleased]

## [0.5.1] - 2026-12-23

### Added

- A known-issue marker (`// @known-issue: reason`) and the row it marks are highlighted. The colours are on the TableTest colour settings page.
- A known-issue marker that is not directly above a data row is reported as an error, and the formatter leaves such a table unchanged.
- A repeated map key, a row with another number of cells than the header row, and `[ ]` or `{ }` with a space inside are reported as errors. The formatter leaves such a table unchanged.

### Fixed

- A map key with a space (`[first name: Ada]`), a quoted header (`'a|b'`), and a table that ends at the closing `"""` no longer show an error, and the table is formatted.
- Formatting no longer adds spaces to the rows of a Java string array when its table has an error.
- Moving a row up or down takes its known-issue marker with it. Previously the marker stayed behind and marked another row.
- The colour of comments can be changed on the TableTest colour settings page.

## [0.4.2] - 2026-07-18

### Changed

- Removed support for escaped quotes (`\"`, `\'`) and backslashes (`\\`) in quoted strings and map keys, reversing the 0.4.1 feature. The TableTest format has no escape sequences: quote characters cannot be escaped inside quoted values, and backslashes are ordinary characters. The plugin now matches the core parser.

### Fixed

- An unclosed quote no longer swallows the rest of the row: the lenient literal now stops at the next pipe, and cells split the same way as the core parser. Inside lists, sets, and maps an unclosed quote is now highlighted as an error, matching the core parser's rejection.
- Fixed a crash in the "Unused declaration" suppressor when the Kotlin plugin is disabled: Kotlin-aware suppression now loads only when the Kotlin plugin is available.

## [0.4.1] - 2026-03-15

### Added

- Support for leading comments (comments at the very beginning of a table).
- Support for escaped quotes (`\"`, `\'`) and backslashes (`\\`) in quoted strings and map keys.
- Methods annotated with `@TableTest` are now recognized as entry points, suppressing "Unused declaration" inspections.

### Changed

- Upgraded `tabletest-parser` to 1.2.0.
- Upgraded IntelliJ Platform Gradle Plugin to 2.13.0.

### Fixed

- Table formatting is now disabled for files with syntax errors to prevent accidental code corruption.
- Map keys only require quotes if they contain spaces or commas.
- Improved parsing of rows at the end of a file without a trailing newline.
- Resolved a compatibility warning for IntelliJ 2026.1.

## [0.4.0] - 2026-03-12

### Added

- Support for single and double quoted map keys in TableTest maps.
- TableTest Code Style settings page under `Settings > Editor > Code Style > TableTest` with value spacing controls for commas, colons, and bracket/brace interiors.

## [0.3.1] - 2026-03-09

### Fixed

- Kotlin plugin mode compatibility declaration is now loaded from the main plugin descriptor, removing K2 compatibility warnings in plugin verification.
- Expected header styling now inherits from language defaults (`Static method`) by default.

## [0.3.0] - 2026-03-08

### Added

- Support Java `@TableTest` static string-array values for TableTest injection and table formatting.
- Align closing quotes in Java `@TableTest` string arrays by normalising row lengths after formatting.

### Changed

- Expected header default fallback style is now `Classes -> Static method`.

### Fixed

- Fix Kotlin mode compatibility by aligning minimum build; keep Java implicit-usage when Kotlin plugin is disabled.
- Prevent zero-length `COMMENT` token matches in the lexer (avoids potential non-termination warnings).

## [0.2.2] - 2026-02-21

### Changed

- Upgraded dependencies intellij-platform, grammarkit and kotlin

### Fixed

- Added Kotlin plugin compatibility declaration

## [0.2.1] - 2026-02-05

### Added

- Support `org.tabletest.junit.TableTest` annotations
- Treat `@TypeConverter` methods as used in both Java and Kotlin by the unused declaration/symbol inspections

## [0.2.0] - 2026-01-17

### Changed

- Expected header columns are now bold by default
- Data rows now align with header row position in Kotlin tables, allowing manual control of table indentation

### Fixed

- Quoted strings containing delimiters (commas, brackets, braces) inside compound structures were incorrectly parsed
- Comments now align with header and data rows in Kotlin raw strings (previously comments lost their indentation)
- Data rows following comments now re-align correctly in Java text blocks (previously rows with extra indentation stayed misaligned)
- Lines with varying input indentation now normalize to a consistent alignment position

## [0.1.0] - 2026-01-16

### Added

- Move row up/down with keyboard shortcuts (Cmd+Shift+Up/Down on Mac, Alt+Shift+Up/Down on Windows/Linux)

### Fixed

- First-line comments were incorrectly parsed as headers
- Unpaired quotes in unquoted strings were incorrectly shown as illegal

## [0.0.10] - 2025-12-08

### Security

- Bumped dependencies

## [0.0.9] - 2025-06-08

### Added

- Autoformatting of elements inside maps, sets and lists

### Fixed

- Allow comma and colon in unquoted values except when elements in a compound value

## [0.0.8] - 2025-06-01

### Fixed

- Allow first data cell to be blank
- Allow comments to be empty

## [0.0.7] - 2025-05-22

### Added

- Support set type values

### Fixed

- Allow first data cell to be a list or quoted string

## [0.0.6] - 2025-05-13

### Fixed

- Injection in `@TableTest` annotation for Java and Kotlin
- Indentation when adding data rows to a TableTest file (`*.table`)
- Improved alignment in Kotlin multi-line strings

## [0.0.5] - 2025-05-11

### Added

- Plugin icons

### Security

- Bumped dependencies

## [0.0.4] - 2025-05-11

### Fixed

- Syntax highlighting for non-comment occurrence of '//'

## [0.0.3] - 2025-05-02

### Added

- General support for empty lines anywhere in table

## [0.0.2] - 2025-04-26

### Added

- Allowing initial empty line to better support Kotlin multiline strings

## [0.0.1] - 2025-03-18

### Added

- Formatting of TableTest tables
- Syntax highlighting in TableTest tables
- Auto-injection of TableTest language for Java `@TableTest` annotations

[Unreleased]: https://github.com/nchaugen/tabletest-intellij/compare/v0.5.1...HEAD
[0.5.1]: https://github.com/nchaugen/tabletest-intellij/compare/v0.4.2...v0.5.1
[0.4.2]: https://github.com/nchaugen/tabletest-intellij/compare/v0.4.1...v0.4.2
[0.4.1]: https://github.com/nchaugen/tabletest-intellij/compare/v0.4.0...v0.4.1
[0.4.0]: https://github.com/nchaugen/tabletest-intellij/compare/v0.3.1...v0.4.0
[0.3.1]: https://github.com/nchaugen/tabletest-intellij/compare/v0.3.0...v0.3.1
[0.3.0]: https://github.com/nchaugen/tabletest-intellij/compare/v0.2.2...v0.3.0
[0.2.2]: https://github.com/nchaugen/tabletest-intellij/compare/v0.2.1...v0.2.2
[0.2.1]: https://github.com/nchaugen/tabletest-intellij/compare/v0.2.0...v0.2.1
[0.2.0]: https://github.com/nchaugen/tabletest-intellij/compare/v0.1.0...v0.2.0
[0.1.0]: https://github.com/nchaugen/tabletest-intellij/compare/v0.0.10...v0.1.0
[0.0.10]: https://github.com/nchaugen/tabletest-intellij/compare/v0.0.9...v0.0.10
[0.0.9]: https://github.com/nchaugen/tabletest-intellij/compare/v0.0.8...v0.0.9
[0.0.8]: https://github.com/nchaugen/tabletest-intellij/compare/v0.0.7...v0.0.8
[0.0.7]: https://github.com/nchaugen/tabletest-intellij/compare/v0.0.6...v0.0.7
[0.0.6]: https://github.com/nchaugen/tabletest-intellij/compare/v0.0.5...v0.0.6
[0.0.5]: https://github.com/nchaugen/tabletest-intellij/compare/v0.0.4...v0.0.5
[0.0.4]: https://github.com/nchaugen/tabletest-intellij/compare/v0.0.3...v0.0.4
[0.0.3]: https://github.com/nchaugen/tabletest-intellij/compare/v0.0.2...v0.0.3
[0.0.2]: https://github.com/nchaugen/tabletest-intellij/compare/v0.0.1...v0.0.2
[0.0.1]: https://github.com/nchaugen/tabletest-intellij/commits/v0.0.1
