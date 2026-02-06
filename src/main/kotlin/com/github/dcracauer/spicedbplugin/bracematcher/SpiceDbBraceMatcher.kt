package com.github.dcracauer.spicedbplugin.bracematcher

import com.github.dcracauer.spicedbplugin.psi.SpiceDbTypes
import com.intellij.lang.BracePair
import com.intellij.lang.PairedBraceMatcher
import com.intellij.psi.PsiFile
import com.intellij.psi.tree.IElementType

class SpiceDbBraceMatcher : PairedBraceMatcher {
    override fun getPairs(): Array<BracePair> = arrayOf(
        BracePair(SpiceDbTypes.LBRACE, SpiceDbTypes.RBRACE, true),
        BracePair(SpiceDbTypes.LPAREN, SpiceDbTypes.RPAREN, false),
    )

    override fun isPairedBracesAllowedBeforeType(
        lbraceType: IElementType,
        contextType: IElementType?
    ): Boolean = true

    override fun getCodeConstructStart(file: PsiFile, openingBraceOffset: Int): Int = openingBraceOffset
}
