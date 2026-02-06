package com.github.dcracauer.spicedbplugin.psi

import com.intellij.psi.tree.TokenSet

object SpiceDbTokenSets {
    @JvmField
    val COMMENTS: TokenSet = TokenSet.create(
        SpiceDbTypes.LINE_COMMENT,
        SpiceDbTypes.BLOCK_COMMENT,
        SpiceDbTypes.DOC_COMMENT
    )

    @JvmField
    val KEYWORDS: TokenSet = TokenSet.create(
        SpiceDbTypes.DEFINITION_KEYWORD,
        SpiceDbTypes.CAVEAT_KEYWORD,
        SpiceDbTypes.RELATION_KEYWORD,
        SpiceDbTypes.PERMISSION_KEYWORD,
        SpiceDbTypes.NIL_KEYWORD,
        SpiceDbTypes.WITH_KEYWORD,
        SpiceDbTypes.IMPORT_KEYWORD,
        SpiceDbTypes.PARTIAL_KEYWORD
    )

    @JvmField
    val STRINGS: TokenSet = TokenSet.create(SpiceDbTypes.STRING_LITERAL)
}
