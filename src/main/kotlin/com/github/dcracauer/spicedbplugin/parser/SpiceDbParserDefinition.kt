package com.github.dcracauer.spicedbplugin.parser

import com.github.dcracauer.spicedbplugin.SpiceDbFile
import com.github.dcracauer.spicedbplugin.SpiceDbLanguage
import com.github.dcracauer.spicedbplugin.lexer.SpiceDbLexerAdapter
import com.github.dcracauer.spicedbplugin.psi.SpiceDbTokenSets
import com.github.dcracauer.spicedbplugin.psi.SpiceDbTypes
import com.intellij.lang.ASTNode
import com.intellij.lang.ParserDefinition
import com.intellij.lang.PsiParser
import com.intellij.lexer.Lexer
import com.intellij.openapi.project.Project
import com.intellij.psi.FileViewProvider
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiFile
import com.intellij.psi.tree.IFileElementType
import com.intellij.psi.tree.TokenSet

class SpiceDbParserDefinition : ParserDefinition {

    companion object {
        @JvmField
        val FILE = IFileElementType(SpiceDbLanguage.INSTANCE)
    }

    override fun createLexer(project: Project): Lexer = SpiceDbLexerAdapter()

    override fun createParser(project: Project): PsiParser = SpiceDbParser()

    override fun getFileNodeType(): IFileElementType = FILE

    override fun getCommentTokens(): TokenSet = SpiceDbTokenSets.COMMENTS

    override fun getStringLiteralElements(): TokenSet = SpiceDbTokenSets.STRINGS

    override fun createElement(node: ASTNode): PsiElement = SpiceDbTypes.Factory.createElement(node)

    override fun createFile(viewProvider: FileViewProvider): PsiFile = SpiceDbFile(viewProvider)
}
