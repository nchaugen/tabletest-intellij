# TableTest

![Build](https://github.com/nchaugen/tabletest-intellij/workflows/Build/badge.svg)
[![Version](https://img.shields.io/jetbrains/plugin/v/27334-tabletest.svg)](https://plugins.jetbrains.com/plugin/27334-tabletest)
[![Downloads](https://img.shields.io/jetbrains/plugin/d/27334-tabletest.svg)](https://plugins.jetbrains.com/plugin/27334-tabletest)

<!-- Plugin description -->
Highlights, checks and formats [TableTest](https://tabletest.org) tables in Java and Kotlin tests, and in `.table` files.

TableTest is a JUnit extension for tests that you write as a table. Each column is an input or an expected value, and each row is a test case.

- **Format** a table with *Reformat Code*: the columns line up, and a table with an error stays as it is
- **See errors while you type**, such as a row with a missing cell or a map with the same key twice
- **Read a table quickly**: headers, expected values, map keys and known issues have their own look
- **Move a row up or down** with the usual shortcuts, and its known-issue marker moves with it
- **Adjust** the colours and the spaces inside lists, sets and maps in the settings

It works in every `@TableTest` annotation, with nothing to set up.

<!-- Plugin description end -->

## Table of Contents

- [Quick Start](#quick-start)
- [Usage Guide](#usage-guide)
  - [Writing TableTest Tables](#writing-tabletest-tables)
  - [Keyboard Shortcuts](#keyboard-shortcuts)
  - [Language Injection](#language-injection)
  - [Customizing Formatting](#customizing-formatting)
  - [Customizing Colours](#customizing-colours)
- [Installation](#installation)

## Quick Start

Here's what a TableTest looks like in your Java or Kotlin test:

```java
@TableTest("""
    a | b | sum?
    1 | 2 | 3
    5 | 3 | 8
    """)
void testAddition(int a, int b, int sum) {
    assertThat(a + b).isEqualTo(sum);
}
```

The plugin provides:

**Syntax Highlighting**: Different colours for headers (`a`, `b`, `sum?`), delimiters (`|`), and values

**Auto-Formatting**: Press `Ctrl+Alt+L` (Windows/Linux) or `Cmd+Option+L` (macOS) to align columns:

```java
// Before formatting:
a | b | sum?
1 | 2 | 3
500 | 300 | 800

// After formatting:
a   | b   | sum?
1   | 2   | 3
500 | 300 | 800
```

**Automatic Language Injection**: When you use `@TableTest` annotations, the plugin automatically provides TableTest language support. No manual configuration needed. It also recognizes these methods as test entry points to suppress "Unused declaration" warnings.

## Usage Guide

### Writing TableTest Tables

A TableTest table consists of:

- **Header row**: Column names defining test parameters
  - Add `?` suffix for expected output columns (e.g., `sum?`)
- **Data rows**: Test case values

The plugin supports various value types:
- Simple values: `1`, `true`, `hello`
- Quoted strings: `"text | with a pipe"` (no escape character: put `'` inside `"…"`, and the other way round)
- Lists: `[1, 2, 3]`
- Sets: `{a, b, c}`
- Maps: `[key: value, foo: bar]`

### Keyboard Shortcuts

| Action            | Windows/Linux     | macOS            |
|-------------------|-------------------|------------------|
| Format table      | `Ctrl+Alt+L`      | `Cmd+Option+L`   |
| Comment/uncomment | `Ctrl+/`          | `Cmd+/`          |
| Move row up       | `Ctrl+Shift+Up`   | `Cmd+Shift+Up`   |
| Move row down     | `Ctrl+Shift+Down` | `Cmd+Shift+Down` |

### Language Injection

The plugin automatically injects TableTest language support into `@TableTest` annotations. For development scenarios where the TableTest library isn't on your classpath yet, you can manually enable support using:

```java
//language=tabletest
String table = """
    a | b
    1 | 2
    """;
```

### Customizing Formatting

Adjust value spacing rules used by the TableTest formatter:

1. Go to **Settings/Preferences** > **Editor** > **Code Style** > **TableTest** > **Spaces**
2. Configure spacing around commas and colons, plus spaces within `[]` and `{}`
3. Use the preview pane to see formatting changes while keeping columns aligned

### Customizing Colours

Adjust syntax highlighting colours:

1. Go to **Settings/Preferences** > **Editor** > **Colour Scheme** > **TableTest**
2. Customise colours for headers, delimiters, values, comments, and known issues
3. Changes apply immediately

## Installation

- Using the IDE built-in plugin system:
  
  <kbd>Settings/Preferences</kbd> > <kbd>Plugins</kbd> > <kbd>Marketplace</kbd> > <kbd>Search for "tabletest"</kbd> >
  <kbd>Install</kbd>
  
- Using JetBrains Marketplace:

  Go to [JetBrains Marketplace](https://plugins.jetbrains.com/plugin/27334-tabletest) and install it by clicking the <kbd>Install to ...</kbd> button in case your IDE is running.

  You can also download the [latest release](https://plugins.jetbrains.com/plugin/27334-tabletest/versions) from JetBrains Marketplace and install it manually using
  <kbd>Settings/Preferences</kbd> > <kbd>Plugins</kbd> > <kbd>⚙️</kbd> > <kbd>Install plugin from disk...</kbd>

- Manually:

  Download the [latest release](https://github.com/nchaugen/tabletest-intellij/releases/latest) and install it manually using
  <kbd>Settings/Preferences</kbd> > <kbd>Plugins</kbd> > <kbd>⚙️</kbd> > <kbd>Install plugin from disk...</kbd>


---
Plugin based on the [IntelliJ Platform Plugin Template][template].

[template]: https://github.com/JetBrains/intellij-platform-plugin-template
[docs:plugin-description]: https://plugins.jetbrains.com/docs/intellij/plugin-user-experience.html#plugin-description-and-presentation
