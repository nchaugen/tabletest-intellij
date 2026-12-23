package io.github.nchaugen.tabletest.language

import com.intellij.openapi.util.TextRange
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiErrorElement
import com.intellij.psi.PsiFile
import com.intellij.psi.util.PsiTreeUtil
import com.intellij.psi.util.elementType
import io.github.nchaugen.tabletest.language.psi.TableTestCommentLine
import io.github.nchaugen.tabletest.language.psi.TableTestElement
import io.github.nchaugen.tabletest.language.psi.TableTestHeaderRow
import io.github.nchaugen.tabletest.language.psi.TableTestList
import io.github.nchaugen.tabletest.language.psi.TableTestMap
import io.github.nchaugen.tabletest.language.psi.TableTestMapEntry
import io.github.nchaugen.tabletest.language.psi.TableTestRow
import io.github.nchaugen.tabletest.language.psi.TableTestSet
import io.github.nchaugen.tabletest.language.psi.TableTestTypes

/** Knows the rules of the format that the grammar cannot express, and what breaks them. */
object TableTestProblems {

    data class Problem(val range: TextRange, val message: String)

    /** Whether the table breaks any rule of the format, one of the grammar included. */
    fun existIn(file: PsiFile): Boolean =
        PsiTreeUtil.findChildOfType(file, PsiErrorElement::class.java) != null ||
            PsiTreeUtil.collectElements(file) { problemsOf(it).isNotEmpty() }.isNotEmpty()

    /** The problems of the element itself, not those of the elements in it. */
    fun problemsOf(element: PsiElement): List<Problem> = when (element) {
        is TableTestCommentLine -> misplacedMarker(element)
        is TableTestRow -> wrongCellCount(element)
        is TableTestMap -> repeatedKeys(element)
        is TableTestList, is TableTestSet -> blankElement(element)
        else -> emptyList()
    }

    private fun misplacedMarker(line: TableTestCommentLine): List<Problem> =
        listOfNotNull(TableTestKnownIssueMarkers.wordRange(line))
            .filter { TableTestKnownIssueMarkers.isMisplaced(line) }
            .map { Problem(it, "A @known-issue marker must be on the line directly above a data row") }

    /** A row with an error may divide in the wrong places, so its cells do not count. */
    private fun wrongCellCount(row: TableTestRow): List<Problem> {
        val header = PsiTreeUtil.getChildOfType(row.parent, TableTestHeaderRow::class.java) ?: return emptyList()
        if (row.text.isBlank() || hasError(row) || hasError(header)) return emptyList()

        val cells = cellCount(row)
        val columns = cellCount(header)
        if (cells == columns) return emptyList()
        val rowText = TextRange.from(row.textRange.startOffset, row.text.trimEnd().length)
        return listOf(Problem(rowText, "This row has ${cellsInWords(cells)}, but the table has ${columnsInWords(columns)}"))
    }

    private fun repeatedKeys(map: TableTestMap): List<Problem> =
        PsiTreeUtil.getChildrenOfTypeAsList(map, TableTestMapEntry::class.java)
            .map { it.firstChild }
            .groupBy { withoutQuotes(it.text) }
            .flatMap { (key, repeats) -> repeats.drop(1).map { Problem(it.textRange, "The map has the key '$key' already") } }

    private fun blankElement(collection: PsiElement): List<Problem> {
        val isEmpty = PsiTreeUtil.getChildOfType(collection, TableTestElement::class.java) == null
        return if (isEmpty && collection.textLength > EMPTY_LENGTH && !hasError(collection)) {
            listOf(Problem(collection.textRange, "An element cannot be blank; write [] or {} with no space for an empty collection"))
        } else {
            emptyList()
        }
    }

    private fun hasError(element: PsiElement): Boolean =
        PsiTreeUtil.findChildOfType(element, PsiErrorElement::class.java) != null

    /** A blank cell has no element, so the pipes tell the number of cells. */
    private fun cellCount(row: PsiElement): Int =
        generateSequence(row.firstChild) { it.nextSibling }.count { it.elementType == TableTestTypes.PIPE } + 1

    private fun withoutQuotes(key: String): String =
        if (key.first() == '"' || key.first() == '\'') key.substring(1, key.length - 1) else key

    private fun cellsInWords(count: Int): String = if (count == 1) "1 cell" else "$count cells"

    private fun columnsInWords(count: Int): String = if (count == 1) "1 column" else "$count columns"

    private const val EMPTY_LENGTH = 2
}
