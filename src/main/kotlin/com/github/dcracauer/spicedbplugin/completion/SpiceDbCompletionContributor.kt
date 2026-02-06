package com.github.dcracauer.spicedbplugin.completion

import com.github.dcracauer.spicedbplugin.SpiceDbIcons
import com.github.dcracauer.spicedbplugin.psi.*
import com.intellij.codeInsight.completion.*
import com.intellij.codeInsight.lookup.LookupElementBuilder
import com.intellij.patterns.PlatformPatterns
import com.intellij.psi.util.PsiTreeUtil
import com.intellij.util.ProcessingContext

class SpiceDbCompletionContributor : CompletionContributor() {

    /**
     * Override the dummy identifier to be lowercase so our lexer tokenizes it
     * as IDENTIFIER. The default "IntellijIdeaRulezzz" contains uppercase letters
     * which our lexer pattern [a-z_][a-z0-9_]* rejects as BAD_CHARACTER.
     */
    override fun beforeCompletion(context: CompletionInitializationContext) {
        context.dummyIdentifier = "zzzplaceholder"
    }

    init {
        // 1. Top-level keywords (when typing at root or in error recovery)
        extend(
            CompletionType.BASIC,
            PlatformPatterns.psiElement(SpiceDbTypes.IDENTIFIER),
            TopLevelKeywordProvider()
        )

        // 2. Type names after colon in relation declarations
        extend(
            CompletionType.BASIC,
            PlatformPatterns.psiElement(SpiceDbTypes.IDENTIFIER)
                .afterLeaf(PlatformPatterns.psiElement(SpiceDbTypes.COLON)),
            TypeNameProvider()
        )

        // 3. Type names after pipe in relation type lists
        extend(
            CompletionType.BASIC,
            PlatformPatterns.psiElement(SpiceDbTypes.IDENTIFIER)
                .afterLeaf(PlatformPatterns.psiElement(SpiceDbTypes.PIPE)),
            TypeNameProvider()
        )

        // 4. Relation/permission names after equals in permission expressions
        extend(
            CompletionType.BASIC,
            PlatformPatterns.psiElement(SpiceDbTypes.IDENTIFIER)
                .afterLeaf(PlatformPatterns.psiElement(SpiceDbTypes.EQUALS)),
            RelationAndPermissionNameProvider()
        )

        // 5. Relation/permission names after + - & in permission expressions
        extend(
            CompletionType.BASIC,
            PlatformPatterns.psiElement(SpiceDbTypes.IDENTIFIER)
                .afterLeaf(PlatformPatterns.psiElement(SpiceDbTypes.PLUS)),
            RelationAndPermissionNameProvider()
        )
        extend(
            CompletionType.BASIC,
            PlatformPatterns.psiElement(SpiceDbTypes.IDENTIFIER)
                .afterLeaf(PlatformPatterns.psiElement(SpiceDbTypes.MINUS)),
            RelationAndPermissionNameProvider()
        )
        extend(
            CompletionType.BASIC,
            PlatformPatterns.psiElement(SpiceDbTypes.IDENTIFIER)
                .afterLeaf(PlatformPatterns.psiElement(SpiceDbTypes.AMPERSAND)),
            RelationAndPermissionNameProvider()
        )

        // 6. Permission names after arrow (->)
        extend(
            CompletionType.BASIC,
            PlatformPatterns.psiElement(SpiceDbTypes.IDENTIFIER)
                .afterLeaf(PlatformPatterns.psiElement(SpiceDbTypes.ARROW)),
            ArrowTargetProvider()
        )

        // 7. Caveat names after 'with'
        extend(
            CompletionType.BASIC,
            PlatformPatterns.psiElement(SpiceDbTypes.IDENTIFIER)
                .afterLeaf(PlatformPatterns.psiElement(SpiceDbTypes.WITH_KEYWORD)),
            CaveatNameProvider()
        )

        // 8. Partial names after '...' (ellipsis)
        extend(
            CompletionType.BASIC,
            PlatformPatterns.psiElement(SpiceDbTypes.IDENTIFIER)
                .afterLeaf(PlatformPatterns.psiElement(SpiceDbTypes.ELLIPSIS)),
            PartialNameProvider()
        )
    }

    /**
     * Suggests keywords based on context:
     * - At top level: definition, caveat, import, partial
     * - Inside definition body: relation, permission
     */
    private class TopLevelKeywordProvider : CompletionProvider<CompletionParameters>() {
        override fun addCompletions(
            parameters: CompletionParameters,
            context: ProcessingContext,
            result: CompletionResultSet
        ) {
            val position = parameters.position
            val insideDefinition = PsiTreeUtil.getParentOfType(
                position,
                SpiceDbDefinitionBody::class.java
            ) != null

            if (insideDefinition) {
                result.addElement(keywordLookup("relation"))
                result.addElement(keywordLookup("permission"))
            } else {
                result.addElement(keywordLookup("definition"))
                result.addElement(keywordLookup("caveat"))
                result.addElement(keywordLookup("import"))
                result.addElement(keywordLookup("partial"))
            }
        }
    }

    /**
     * Suggests all definition names in the file (for use after : or | in relations).
     */
    private class TypeNameProvider : CompletionProvider<CompletionParameters>() {
        override fun addCompletions(
            parameters: CompletionParameters,
            context: ProcessingContext,
            result: CompletionResultSet
        ) {
            val file = parameters.originalFile
            PsiTreeUtil.findChildrenOfType(file, SpiceDbDefinitionBlock::class.java)
                .forEach { def ->
                    val name = def.typePath.text
                    result.addElement(
                        LookupElementBuilder.create(name)
                            .withIcon(SpiceDbIcons.FILE)
                            .withTypeText("definition")
                    )
                }
        }
    }

    /**
     * Suggests relation and permission names from the enclosing definition.
     */
    private class RelationAndPermissionNameProvider : CompletionProvider<CompletionParameters>() {
        override fun addCompletions(
            parameters: CompletionParameters,
            context: ProcessingContext,
            result: CompletionResultSet
        ) {
            val position = parameters.position
            val defBlock = PsiTreeUtil.getParentOfType(
                position, SpiceDbDefinitionBlock::class.java
            ) ?: return

            val body = defBlock.definitionBody

            body.relationDeclarationList.forEach { rel ->
                result.addElement(
                    LookupElementBuilder.create(rel.identifier.text)
                        .withTypeText("relation")
                        .withIcon(SpiceDbIcons.FILE)
                )
            }

            body.permissionDeclarationList.forEach { perm ->
                result.addElement(
                    LookupElementBuilder.create(perm.identifier.text)
                        .withTypeText("permission")
                        .withIcon(SpiceDbIcons.FILE)
                )
            }

            // Also add 'nil' as a possible value
            result.addElement(keywordLookup("nil"))
        }
    }

    /**
     * After ->, resolves the relation to its type and suggests that type's permissions.
     * Falls back to suggesting all relations/permissions from the current definition.
     */
    private class ArrowTargetProvider : CompletionProvider<CompletionParameters>() {
        override fun addCompletions(
            parameters: CompletionParameters,
            context: ProcessingContext,
            result: CompletionResultSet
        ) {
            val position = parameters.position
            val file = parameters.originalFile

            // Find the enclosing definition
            val defBlock = PsiTreeUtil.getParentOfType(
                position, SpiceDbDefinitionBlock::class.java
            ) ?: return

            // Try to find what's before the arrow (the relation name)
            val permMember = PsiTreeUtil.getParentOfType(
                position, SpiceDbPermissionMember::class.java
            )
            val relationName = permMember?.identifier?.text

            if (relationName != null) {
                // Find the relation declaration with this name
                val relDecl = defBlock.definitionBody.relationDeclarationList
                    .firstOrNull { it.identifier.text == relationName }

                if (relDecl != null) {
                    // Get the type(s) from the relation and find their definitions
                    val typeExprs = relDecl.typeExpressionList.typeExpressionList
                    val targetTypeNames = typeExprs.map { it.typeRef.text }.toSet()

                    // Find definitions matching these types and suggest their permissions
                    PsiTreeUtil.findChildrenOfType(file, SpiceDbDefinitionBlock::class.java)
                        .filter { it.typePath.text in targetTypeNames }
                        .forEach { targetDef ->
                            targetDef.definitionBody.permissionDeclarationList.forEach { perm ->
                                result.addElement(
                                    LookupElementBuilder.create(perm.identifier.text)
                                        .withTypeText("permission (${targetDef.typePath.text})")
                                        .withIcon(SpiceDbIcons.FILE)
                                )
                            }
                            // Also suggest relations from the target type
                            targetDef.definitionBody.relationDeclarationList.forEach { rel ->
                                result.addElement(
                                    LookupElementBuilder.create(rel.identifier.text)
                                        .withTypeText("relation (${targetDef.typePath.text})")
                                        .withIcon(SpiceDbIcons.FILE)
                                )
                            }
                        }
                    return
                }
            }

            // Fallback: suggest relations/permissions from current definition
            defBlock.definitionBody.permissionDeclarationList.forEach { perm ->
                result.addElement(
                    LookupElementBuilder.create(perm.identifier.text)
                        .withTypeText("permission")
                        .withIcon(SpiceDbIcons.FILE)
                )
            }
        }
    }

    /**
     * Suggests all caveat names in the file (after 'with' keyword).
     */
    private class CaveatNameProvider : CompletionProvider<CompletionParameters>() {
        override fun addCompletions(
            parameters: CompletionParameters,
            context: ProcessingContext,
            result: CompletionResultSet
        ) {
            val file = parameters.originalFile
            PsiTreeUtil.findChildrenOfType(file, SpiceDbCaveatBlock::class.java)
                .forEach { caveat ->
                    result.addElement(
                        LookupElementBuilder.create(caveat.identifier.text)
                            .withTypeText("caveat")
                            .withIcon(SpiceDbIcons.FILE)
                    )
                }
        }
    }

    /**
     * Suggests all partial block names in the file (after '...' spread operator).
     */
    private class PartialNameProvider : CompletionProvider<CompletionParameters>() {
        override fun addCompletions(
            parameters: CompletionParameters,
            context: ProcessingContext,
            result: CompletionResultSet
        ) {
            val file = parameters.originalFile
            PsiTreeUtil.findChildrenOfType(file, SpiceDbPartialBlock::class.java)
                .forEach { partial ->
                    result.addElement(
                        LookupElementBuilder.create(partial.identifier.text)
                            .withTypeText("partial")
                            .withIcon(SpiceDbIcons.FILE)
                    )
                }
        }
    }

    companion object {
        private fun keywordLookup(keyword: String): LookupElementBuilder {
            return LookupElementBuilder.create(keyword)
                .bold()
                .withTypeText("keyword")
        }
    }
}
