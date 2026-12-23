package io.github.nchaugen.tabletest.language

import com.intellij.openapi.util.TextRange
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiWhiteSpace
import io.github.nchaugen.tabletest.language.psi.TableTestCommentLine
import io.github.nchaugen.tabletest.language.psi.TableTestRow

/** Knows which comment lines are known-issue markers, and which row each marker marks. */
object TableTestKnownIssueMarkers {

    private val MARKER = Regex("""^//\s*(@known-issue)(?=[:\s]|$)""")

    fun isMarker(line: TableTestCommentLine): Boolean = wordRange(line) != null

    fun wordRange(line: TableTestCommentLine): TextRange? =
        MARKER.find(line.text)?.groups?.get(1)?.range
            ?.let { TextRange(it.first, it.last + 1).shiftRight(line.textRange.startOffset) }

    fun isMisplaced(line: TableTestCommentLine): Boolean = isMarker(line) && markedRow(line) == null

    fun markedRow(line: TableTestCommentLine): TableTestRow? =
        (neighbour(line, PsiElement::getNextSibling) as? TableTestRow)
            ?.takeIf { isMarker(line) && it.text.isNotBlank() }

    fun markerOf(row: TableTestRow): TableTestCommentLine? =
        (neighbour(row, PsiElement::getPrevSibling) as? TableTestCommentLine)
            ?.takeIf { markedRow(it) == row }

    private fun neighbour(element: PsiElement, step: (PsiElement) -> PsiElement?): PsiElement? =
        generateSequence(step(element), step).firstOrNull { it !is PsiWhiteSpace }
}
