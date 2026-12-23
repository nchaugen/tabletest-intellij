package io.github.nchaugen.tabletest.language

import com.intellij.lang.annotation.AnnotationHolder
import com.intellij.lang.annotation.Annotator
import com.intellij.lang.annotation.HighlightSeverity
import com.intellij.openapi.editor.colors.TextAttributesKey
import com.intellij.openapi.util.TextRange
import com.intellij.psi.PsiElement
import io.github.nchaugen.tabletest.language.psi.TableTestCommentLine
import io.github.nchaugen.tabletest.language.psi.TableTestRow

/** Highlights each known-issue marker and its row, and reports a misplaced marker. */
class TableTestKnownIssueAnnotator : Annotator {

    override fun annotate(element: PsiElement, holder: AnnotationHolder) {
        when (element) {
            is TableTestCommentLine -> annotateMarker(element, holder)
            is TableTestRow -> annotateRow(element, holder)
        }
    }

    private fun annotateMarker(line: TableTestCommentLine, holder: AnnotationHolder) {
        val word = TableTestKnownIssueMarkers.wordRange(line) ?: return
        if (TableTestKnownIssueMarkers.isMisplaced(line)) {
            holder.newAnnotation(HighlightSeverity.ERROR, MISPLACED_MESSAGE).range(word).create()
        } else {
            highlight(word, TableTestSyntaxHighlighter.KNOWN_ISSUE_MARKER_KEY, holder)
        }
    }

    private fun annotateRow(row: TableTestRow, holder: AnnotationHolder) {
        if (TableTestKnownIssueMarkers.markerOf(row) == null) return
        val rowText = TextRange.from(row.textRange.startOffset, row.text.trimEnd().length)
        highlight(rowText, TableTestSyntaxHighlighter.KNOWN_ISSUE_ROW_KEY, holder)
    }

    private fun highlight(range: TextRange, key: TextAttributesKey, holder: AnnotationHolder) {
        holder.newSilentAnnotation(HighlightSeverity.INFORMATION).range(range).textAttributes(key).create()
    }

    private companion object {
        const val MISPLACED_MESSAGE = "A @known-issue marker must be on the line directly above a data row"
    }
}
