package org.intellij.sdk.language;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.intellij.lang.annotation.HighlightSeverity;
import com.intellij.psi.tree.TokenSet;
import com.intellij.psi.util.PsiTreeUtil;
import io.github.nchaugen.tabletest.language.psi.TableTestRow;
import io.github.nchaugen.tabletest.language.psi.TableTestTypes;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.Predicate;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

import static java.util.stream.Collectors.joining;

/**
 * Runs the parse and format fixtures of tabletest-spec against the plugin. The plugin leaves the
 * listed cases by choice; the test also fails when it follows one of them, so the lists stay true.
 */
public class TableTestSpecFixturesTest extends TableTestFormatterTestCase {

    private static final Set<String> PARSE_DIFFERENCES = Set.of(
        // The document of an editor has no carriage return: the platform makes it a line feed.
        "table-structure: A lone carriage return does not end a line"
    );

    private static final Set<String> FORMAT_DIFFERENCES = Set.of(
        // The platform removes spaces at the end of the last row, but not a tab.
        "layout: Removes whitespace at the end of a row",
        // An editor aligns comments with the table, and removes the whitespace of a blank line.
        "lines: Keeps the whitespace before a comment",
        "lines: Keeps the whitespace of a blank line",
        "unformattable: Leaves blank input unchanged",
        // The platform aligns by the number of characters, not by their width.
        "width: Adds the widths of the characters in a text",
        "width: Counts a Hangul syllable as two columns",
        "width: Counts a Tangut ideograph as two columns",
        "width: Counts a fullwidth letter as two columns",
        "width: Counts a joined emoji sequence as two columns",
        "width: Counts a keycap as two columns",
        "width: Counts a letter and a combining accent as one column",
        "width: Counts a soft hyphen as zero columns",
        "width: Counts a syllable of joined Hangul letters as two columns",
        "width: Counts a tab inside a value as zero columns",
        "width: Counts an emoji as two columns"
    );

    private static final TokenSet PIPE = TokenSet.create(TableTestTypes.PIPE);

    public void testParsesAsTheSpecSays() throws IOException {
        assertDifferences(PARSE_DIFFERENCES, "parse", this::parsesAsExpected);
    }

    public void testFormatsAsTheSpecSays() throws IOException {
        assertDifferences(FORMAT_DIFFERENCES, "format", this::formatsAsExpected);
    }

    private boolean parsesAsExpected(JsonObject fixture) {
        myFixture.configureByText("spec.table", inputOf(fixture));
        boolean accepted = myFixture.doHighlighting(HighlightSeverity.ERROR).isEmpty();
        JsonObject expected = fixture.getAsJsonObject("expect");
        return isRefused(expected) ? !accepted : accepted && cellCounts().equals(cellCountsOf(expected));
    }

    private boolean formatsAsExpected(JsonObject fixture) {
        String input = inputOf(fixture);
        JsonElement expected = fixture.get("expect");
        format("spec.table", input);
        return myFixture.getEditor().getDocument().getText()
            .equals(expected.isJsonPrimitive() ? input : textOf(expected.getAsJsonObject().getAsJsonArray("output")));
    }

    /** A runner also refuses a row of another width than the header row (SPEC.md 3.2). */
    private static boolean isRefused(JsonObject expected) {
        return expected.has("error")
            || cellCountsOf(expected).stream().anyMatch(count -> count != expected.getAsJsonArray("headers").size());
    }

    private static List<Integer> cellCountsOf(JsonObject expected) {
        return elements(expected.getAsJsonArray("rows")).map(row -> row.getAsJsonArray().size()).toList();
    }

    private List<Integer> cellCounts() {
        return PsiTreeUtil.findChildrenOfType(myFixture.getFile(), TableTestRow.class).stream()
            .filter(row -> !row.getText().isBlank())
            .map(row -> row.getNode().getChildren(PIPE).length + 1)
            .toList();
    }

    private void assertDifferences(Set<String> listed, String kind, Predicate<JsonObject> followsSpec) throws IOException {
        Set<String> found = new TreeSet<>();
        for (Path file : fixtureFiles(kind)) {
            String name = file.getFileName().toString().replace(".json", "");
            elements(JsonParser.parseString(Files.readString(file)).getAsJsonArray())
                .map(JsonElement::getAsJsonObject)
                .filter(followsSpec.negate())
                .map(fixture -> name + ": " + fixture.get("name").getAsString())
                .forEach(found::add);
        }
        assertEquals(String.join("\n", new TreeSet<>(listed)), String.join("\n", found));
    }

    private static List<Path> fixtureFiles(String kind) throws IOException {
        try (Stream<Path> files = Files.list(Path.of("src/test/testData/spec", kind))) {
            return files.sorted().toList();
        }
    }

    /** The document of an editor ends each line with a line feed only. */
    private static String inputOf(JsonObject fixture) {
        return textOf(fixture.getAsJsonArray("input"));
    }

    private static String textOf(JsonArray lines) {
        return elements(lines).map(JsonElement::getAsString).collect(joining("\n"))
            .replace("\r\n", "\n")
            .replace("\r", "\n");
    }

    private static Stream<JsonElement> elements(JsonArray array) {
        return StreamSupport.stream(array.spliterator(), false);
    }
}
