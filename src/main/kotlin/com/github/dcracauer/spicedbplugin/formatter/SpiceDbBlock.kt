package com.github.dcracauer.spicedbplugin.formatter

import com.github.dcracauer.spicedbplugin.psi.SpiceDbTypes
import com.intellij.formatting.*
import com.intellij.lang.ASTNode
import com.intellij.psi.TokenType
import com.intellij.psi.formatter.common.AbstractBlock

class SpiceDbBlock(
    node: ASTNode,
    wrap: Wrap?,
    alignment: Alignment?,
    private val spacingBuilder: SpacingBuilder
) : AbstractBlock(node, wrap, alignment) {

    override fun buildChildren(): List<Block> {
        val blocks = mutableListOf<Block>()
        var child = myNode.firstChildNode
        while (child != null) {
            if (child.elementType != TokenType.WHITE_SPACE) {
                blocks.add(
                    SpiceDbBlock(
                        child,
                        Wrap.createWrap(WrapType.NONE, false),
                        null,
                        spacingBuilder
                    )
                )
            }
            child = child.treeNext
        }
        return blocks
    }

    override fun getIndent(): Indent {
        val parentType = myNode.treeParent?.elementType
        val nodeType = myNode.elementType

        // Children of definition_body and caveat_body should be indented
        if (parentType == SpiceDbTypes.DEFINITION_BODY ||
            parentType == SpiceDbTypes.CAVEAT_BODY
        ) {
            return Indent.getNormalIndent()
        }

        // Relation and permission declarations inside definition_block should be indented
        // (they are children of definition_body which is a child of definition_block)
        // Already handled above since they're inside DEFINITION_BODY

        // Braces at definition/caveat level -- no indent
        if (nodeType == SpiceDbTypes.LBRACE || nodeType == SpiceDbTypes.RBRACE) {
            return Indent.getNoneIndent()
        }

        return Indent.getNoneIndent()
    }

    override fun getSpacing(child1: Block?, child2: Block): Spacing? {
        return spacingBuilder.getSpacing(this, child1, child2)
    }

    override fun isLeaf(): Boolean = myNode.firstChildNode == null
}
