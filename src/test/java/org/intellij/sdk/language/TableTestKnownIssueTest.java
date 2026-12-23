package org.intellij.sdk.language;

import com.intellij.codeInsight.daemon.impl.HighlightInfo;
import com.intellij.lang.annotation.HighlightSeverity;

import java.util.List;

public class TableTestKnownIssueTest extends TableTestFormatterTestCase {

    private static final String MARKER = "TABLE_TEST_KNOWN_ISSUE_MARKER";
    private static final String ROW = "TABLE_TEST_KNOWN_ISSUE_ROW";

    public void testHighlightsTheMarkerAndItsRow() {
        myFixture.configureByText(
            "test.table", """
                Scenario | Value | Rounded?
                Below    | 12    | 10
                // @known-issue: a five rounds down
                Middle   | 15    | 20
                Above    | 17    | 20
                """
        );
        assertEquals(List.of("@known-issue"), highlighted(MARKER));
        assertEquals(List.of("Middle   | 15    | 20"), highlighted(ROW));
        assertEquals(List.of(), misplaced());
    }

    public void testAcceptsAMarkerWithNoReasonColonOrSpace() {
        myFixture.configureByText(
            "test.table", """
                a | b
                //@known-issue
                1 | 2
                // @known-issue no colon
                3 | 4
                """
        );
        assertEquals(List.of("@known-issue", "@known-issue"), highlighted(MARKER));
        assertEquals(List.of("1 | 2", "3 | 4"), highlighted(ROW));
    }

    public void testLeavesAnOrdinaryCommentAlone() {
        myFixture.configureByText(
            "test.table", """
                a | b
                // @known-issues
                1 | 2
                // see @known-issue
                3 | 4
                """
        );
        assertEquals(List.of(), highlighted(MARKER));
        assertEquals(List.of(), highlighted(ROW));
        assertEquals(List.of(), misplaced());
    }

    public void testReportsAMisplacedMarker() {
        myFixture.configureByText(
            "test.table", """
                // @known-issue: above the header
                a | b
                // @known-issue: above a blank line

                1 | 2
                // @known-issue: above a comment
                // comment
                3 | 4
                // @known-issue: at the end
                """
        );
        assertEquals(4, misplaced().size());
        assertEquals(List.of(), highlighted(MARKER));
        assertEquals(List.of(), highlighted(ROW));
    }

    public void testHighlightsInJavaTextBlock() {
        myFixture.configureByText(
            "Test.java", """
                public class Test {
                    //language=tabletest
                    @TableTest(\"""
                        a | b
                        // @known-issue: reason
                        1 | 2
                        \""")
                    void test() {}
                }
                """
        );
        assertEquals(List.of("@known-issue"), highlighted(MARKER));
        assertEquals(List.of("1 | 2"), highlighted(ROW));
    }

    public void testHighlightsInJavaStringArray() {
        myFixture.addClass("package org.tabletest.junit; public @interface TableTest { String[] value(); }");
        myFixture.configureByText(
            "Test.java", """
                import org.tabletest.junit.TableTest;

                public class Test {
                    @TableTest({
                        "a | b",
                        "// @known-issue: reason",
                        "1 | 2"
                    })
                    void test() {}
                }
                """
        );
        assertEquals(List.of("@known-issue"), highlighted(MARKER));
        assertEquals(List.of("1 | 2"), highlighted(ROW));
    }

    public void testHighlightsInKotlinRawString() {
        myFixture.configureByText(
            "Test.kt", """
                class Test {
                    //language=tabletest
                    @TableTest(\"""
                        a | b
                        // @known-issue: reason
                        1 | 2
                        \""")
                    fun test() {}
                }
                """
        );
        assertEquals(List.of("@known-issue"), highlighted(MARKER));
        assertEquals(List.of("1 | 2"), highlighted(ROW));
    }

    public void testFormatterKeepsAMarkerAboveItsRow() {
        format(
            "test.table", """
                a|b
                1|2
                // @known-issue: reason
                long value|3
                """
        );
        myFixture.checkResult("""
            a          | b
            1          | 2
            // @known-issue: reason
            long value | 3
            """);
    }

    public void testFormatterLeavesATableWithAMisplacedMarkerUnchanged() {
        String table = """
            a|b
            // @known-issue: reason

            long value|3
            """;
        format("test.table", table);
        myFixture.checkResult(table);
    }

    private List<String> highlighted(String key) {
        return myFixture.doHighlighting().stream()
            .filter(info -> info.forcedTextAttributesKey != null)
            .filter(info -> info.forcedTextAttributesKey.getExternalName().equals(key))
            .map(HighlightInfo::getText)
            .toList();
    }

    private List<String> misplaced() {
        return myFixture.doHighlighting(HighlightSeverity.ERROR).stream()
            .map(HighlightInfo::getDescription)
            .filter("A @known-issue marker must be on the line directly above a data row"::equals)
            .toList();
    }
}
