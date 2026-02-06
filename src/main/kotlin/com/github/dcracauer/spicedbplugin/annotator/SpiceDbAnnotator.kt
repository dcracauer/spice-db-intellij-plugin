package com.github.dcracauer.spicedbplugin.annotator

import com.github.dcracauer.spicedbplugin.highlighting.SpiceDbSyntaxHighlighter
import com.github.dcracauer.spicedbplugin.psi.SpiceDbTypes
import com.intellij.lang.annotation.AnnotationHolder
import com.intellij.lang.annotation.Annotator
import com.intellij.lang.annotation.HighlightSeverity
import com.intellij.psi.PsiElement
import com.intellij.psi.util.elementType

class SpiceDbAnnotator : Annotator {
    override fun annotate(element: PsiElement, holder: AnnotationHolder) {
        val parentType = element.parent?.elementType
        val nodeType = element.elementType

        if (nodeType != SpiceDbTypes.IDENTIFIER) return

        when (parentType) {
            // Definition name: definition <name> { ... }
            SpiceDbTypes.TYPE_PATH -> {
                val grandParent = element.parent?.parent?.elementType
                if (grandParent == SpiceDbTypes.DEFINITION_BLOCK ||
                    grandParent == SpiceDbTypes.PARTIAL_BLOCK
                ) {
                    // First identifier in type_path of a definition is the type name
                    if (element.prevSibling == null ||
                        element.prevSibling?.elementType == SpiceDbTypes.SLASH
                    ) {
                        holder.newSilentAnnotation(HighlightSeverity.INFORMATION)
                            .textAttributes(SpiceDbSyntaxHighlighter.TYPE_NAME)
                            .create()
                    }
                }
                // Type references in relation declarations
                if (grandParent == SpiceDbTypes.TYPE_REF) {
                    holder.newSilentAnnotation(HighlightSeverity.INFORMATION)
                        .textAttributes(SpiceDbSyntaxHighlighter.TYPE_NAME)
                        .create()
                }
            }

            // Type ref used in relation type expressions
            SpiceDbTypes.TYPE_REF -> {
                holder.newSilentAnnotation(HighlightSeverity.INFORMATION)
                    .textAttributes(SpiceDbSyntaxHighlighter.TYPE_NAME)
                    .create()
            }

            // Relation declaration: relation <name>: ...
            SpiceDbTypes.RELATION_DECLARATION -> {
                // The identifier right after RELATION_KEYWORD is the relation name
                val prev = element.prevSibling
                if (prev != null && prev.elementType == SpiceDbTypes.RELATION_KEYWORD) {
                    holder.newSilentAnnotation(HighlightSeverity.INFORMATION)
                        .textAttributes(SpiceDbSyntaxHighlighter.RELATION_NAME)
                        .create()
                }
            }

            // Permission declaration: permission <name> = ...
            SpiceDbTypes.PERMISSION_DECLARATION -> {
                val prev = element.prevSibling
                if (prev != null && prev.elementType == SpiceDbTypes.PERMISSION_KEYWORD) {
                    holder.newSilentAnnotation(HighlightSeverity.INFORMATION)
                        .textAttributes(SpiceDbSyntaxHighlighter.PERMISSION_NAME)
                        .create()
                }
            }

            // Permission member: identifiers used in permission expressions (relation/permission refs)
            SpiceDbTypes.PERMISSION_MEMBER -> {
                holder.newSilentAnnotation(HighlightSeverity.INFORMATION)
                    .textAttributes(SpiceDbSyntaxHighlighter.RELATION_NAME)
                    .create()
            }

            // Permission suffix: the target after -> or .
            SpiceDbTypes.PERMISSION_SUFFIX -> {
                holder.newSilentAnnotation(HighlightSeverity.INFORMATION)
                    .textAttributes(SpiceDbSyntaxHighlighter.PERMISSION_NAME)
                    .create()
            }

            // Caveat block name
            SpiceDbTypes.CAVEAT_BLOCK -> {
                val prev = element.prevSibling
                if (prev != null && prev.elementType == SpiceDbTypes.CAVEAT_KEYWORD) {
                    holder.newSilentAnnotation(HighlightSeverity.INFORMATION)
                        .textAttributes(SpiceDbSyntaxHighlighter.TYPE_NAME)
                        .create()
                }
            }
        }
    }
}
