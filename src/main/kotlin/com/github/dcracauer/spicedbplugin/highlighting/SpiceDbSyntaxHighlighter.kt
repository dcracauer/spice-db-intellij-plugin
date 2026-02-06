package com.github.dcracauer.spicedbplugin.highlighting

import com.github.dcracauer.spicedbplugin.lexer.SpiceDbLexerAdapter
import com.github.dcracauer.spicedbplugin.psi.SpiceDbTypes
import com.intellij.lexer.Lexer
import com.intellij.openapi.editor.DefaultLanguageHighlighterColors
import com.intellij.openapi.editor.HighlighterColors
import com.intellij.openapi.editor.colors.TextAttributesKey
import com.intellij.openapi.editor.colors.TextAttributesKey.createTextAttributesKey
import com.intellij.openapi.fileTypes.SyntaxHighlighterBase
import com.intellij.psi.TokenType
import com.intellij.psi.tree.IElementType

class SpiceDbSyntaxHighlighter : SyntaxHighlighterBase() {

    companion object {
        @JvmField
        val KEYWORD = createTextAttributesKey("SPICEDB_KEYWORD", DefaultLanguageHighlighterColors.KEYWORD)
        @JvmField
        val IDENTIFIER = createTextAttributesKey("SPICEDB_IDENTIFIER", DefaultLanguageHighlighterColors.IDENTIFIER)
        @JvmField
        val TYPE_NAME = createTextAttributesKey("SPICEDB_TYPE_NAME", DefaultLanguageHighlighterColors.CLASS_NAME)
        @JvmField
        val RELATION_NAME = createTextAttributesKey("SPICEDB_RELATION_NAME", DefaultLanguageHighlighterColors.INSTANCE_FIELD)
        @JvmField
        val PERMISSION_NAME = createTextAttributesKey("SPICEDB_PERMISSION_NAME", DefaultLanguageHighlighterColors.INSTANCE_METHOD)
        @JvmField
        val LINE_COMMENT = createTextAttributesKey("SPICEDB_LINE_COMMENT", DefaultLanguageHighlighterColors.LINE_COMMENT)
        @JvmField
        val BLOCK_COMMENT = createTextAttributesKey("SPICEDB_BLOCK_COMMENT", DefaultLanguageHighlighterColors.BLOCK_COMMENT)
        @JvmField
        val DOC_COMMENT = createTextAttributesKey("SPICEDB_DOC_COMMENT", DefaultLanguageHighlighterColors.DOC_COMMENT)
        @JvmField
        val OPERATOR = createTextAttributesKey("SPICEDB_OPERATOR", DefaultLanguageHighlighterColors.OPERATION_SIGN)
        @JvmField
        val BRACES = createTextAttributesKey("SPICEDB_BRACES", DefaultLanguageHighlighterColors.BRACES)
        @JvmField
        val PARENTHESES = createTextAttributesKey("SPICEDB_PARENTHESES", DefaultLanguageHighlighterColors.PARENTHESES)
        @JvmField
        val COMMA = createTextAttributesKey("SPICEDB_COMMA", DefaultLanguageHighlighterColors.COMMA)
        @JvmField
        val COLON = createTextAttributesKey("SPICEDB_COLON", DefaultLanguageHighlighterColors.OPERATION_SIGN)
        @JvmField
        val STRING = createTextAttributesKey("SPICEDB_STRING", DefaultLanguageHighlighterColors.STRING)
        @JvmField
        val NUMBER = createTextAttributesKey("SPICEDB_NUMBER", DefaultLanguageHighlighterColors.NUMBER)
        @JvmField
        val WILDCARD = createTextAttributesKey("SPICEDB_WILDCARD", DefaultLanguageHighlighterColors.PREDEFINED_SYMBOL)
        @JvmField
        val BAD_CHARACTER = createTextAttributesKey("SPICEDB_BAD_CHARACTER", HighlighterColors.BAD_CHARACTER)
    }

    override fun getHighlightingLexer(): Lexer = SpiceDbLexerAdapter()

    override fun getTokenHighlights(tokenType: IElementType): Array<TextAttributesKey> {
        return when (tokenType) {
            SpiceDbTypes.DEFINITION_KEYWORD,
            SpiceDbTypes.CAVEAT_KEYWORD,
            SpiceDbTypes.RELATION_KEYWORD,
            SpiceDbTypes.PERMISSION_KEYWORD,
            SpiceDbTypes.NIL_KEYWORD,
            SpiceDbTypes.WITH_KEYWORD,
            SpiceDbTypes.IMPORT_KEYWORD,
            SpiceDbTypes.PARTIAL_KEYWORD -> arrayOf(KEYWORD)

            SpiceDbTypes.LINE_COMMENT -> arrayOf(LINE_COMMENT)
            SpiceDbTypes.BLOCK_COMMENT -> arrayOf(BLOCK_COMMENT)
            SpiceDbTypes.DOC_COMMENT -> arrayOf(DOC_COMMENT)

            SpiceDbTypes.PLUS, SpiceDbTypes.MINUS,
            SpiceDbTypes.AMPERSAND, SpiceDbTypes.PIPE,
            SpiceDbTypes.ARROW, SpiceDbTypes.HASH,
            SpiceDbTypes.EQUALS -> arrayOf(OPERATOR)

            SpiceDbTypes.LBRACE, SpiceDbTypes.RBRACE -> arrayOf(BRACES)
            SpiceDbTypes.LPAREN, SpiceDbTypes.RPAREN -> arrayOf(PARENTHESES)
            SpiceDbTypes.COMMA -> arrayOf(COMMA)
            SpiceDbTypes.COLON -> arrayOf(COLON)

            SpiceDbTypes.STRING_LITERAL -> arrayOf(STRING)
            SpiceDbTypes.NUMBER -> arrayOf(NUMBER)
            SpiceDbTypes.STAR -> arrayOf(WILDCARD)

            SpiceDbTypes.IDENTIFIER -> arrayOf(IDENTIFIER)

            TokenType.BAD_CHARACTER -> arrayOf(BAD_CHARACTER)

            else -> emptyArray()
        }
    }
}
