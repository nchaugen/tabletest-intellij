package io.github.nchaugen.tabletest.language

import com.intellij.lang.annotation.AnnotationHolder
import com.intellij.lang.annotation.Annotator
import com.intellij.lang.annotation.HighlightSeverity
import com.intellij.psi.PsiElement

/** Reports each problem that the grammar does not find as an error in the editor. */
class TableTestProblemAnnotator : Annotator {

    override fun annotate(element: PsiElement, holder: AnnotationHolder) {
        TableTestProblems.problemsOf(element).forEach { problem ->
            holder.newAnnotation(HighlightSeverity.ERROR, problem.message).range(problem.range).create()
        }
    }
}
