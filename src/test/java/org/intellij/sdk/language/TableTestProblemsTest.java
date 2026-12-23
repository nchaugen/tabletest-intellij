package org.intellij.sdk.language;

import com.intellij.codeInsight.daemon.impl.HighlightInfo;
import com.intellij.lang.annotation.HighlightSeverity;

import java.util.List;

public class TableTestProblemsTest extends TableTestFormatterTestCase {

    public void testReportsARowWithTooFewCells() {
        assertProblem("a | b\n1\n3 | 4\n", "1", "This row has 1 cell, but the table has 2 columns");
    }

    public void testReportsARowWithTooManyCells() {
        assertProblem("a | b\n1 | 2 | 3  \n", "1 | 2 | 3", "This row has 3 cells, but the table has 2 columns");
    }

    public void testReportsTheSecondUseOfAMapKey() {
        assertProblem("a | b\n1 | [k: 1, x: 2, 'k': 3]\n", "'k'", "The map has the key 'k' already");
    }

    public void testAcceptsTheSameKeyInTwoMaps() {
        assertEquals(List.of(), problems("a | b\n1 | [k: [k: 1], l: [k: 2]]\n"));
    }

    public void testReportsSpacesInAnEmptyCollection() {
        String message = "An element cannot be blank; write [] or {} with no space for an empty collection";
        assertProblem("a | b\n1 | [ ]\n", "[ ]", message);
        assertProblem("a | b\n1 | { }\n", "{ }", message);
    }

    public void testDoesNotCountTheCellsOfARowWithAnError() {
        assertEquals(1, problems("a | b\n[x\n").size());
    }

    public void testAcceptsACommentThatEndsAtTheClosingQuotes() {
        myFixture.addClass("package org.tabletest.junit; public @interface TableTest { String[] value(); }");
        myFixture.configureByText("Test.java", """
            import org.tabletest.junit.TableTest;
            class Test {
                @TableTest(\"""
                    a | b
                    1 | 2
                    // 3 | 4\""")
                void test() {}
            }
            """);
        assertEquals(List.of(), errors());
    }

    public void testLeavesAStringArrayWithAProblemUnchanged() {
        myFixture.addClass("package org.tabletest.junit; public @interface TableTest { String[] value(); }");
        String source = """
            import org.tabletest.junit.TableTest;

            class Test {
                @TableTest({
                    "a|b",
                    "[x, y|3",
                    "a longer row|4<caret>"
                })
                void test() {}
            }
            """;
        format("Test.java", source);
        checkResultInTopLevelFile(source.replace("<caret>", ""));
    }

    private void assertProblem(String table, String text, String message) {
        assertEquals(List.of(text + ": " + message), problems(table));
    }

    private List<String> problems(String table) {
        myFixture.configureByText("test.table", table);
        return errors();
    }

    private List<String> errors() {
        return myFixture.doHighlighting(HighlightSeverity.ERROR).stream()
            .map(this::describe)
            .toList();
    }

    private String describe(HighlightInfo info) {
        return info.getText() + ": " + info.getDescription();
    }
}
