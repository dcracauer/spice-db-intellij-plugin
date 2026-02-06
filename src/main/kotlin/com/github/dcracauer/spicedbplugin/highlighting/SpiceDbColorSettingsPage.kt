package com.github.dcracauer.spicedbplugin.highlighting

import com.github.dcracauer.spicedbplugin.SpiceDbIcons
import com.intellij.openapi.editor.colors.TextAttributesKey
import com.intellij.openapi.fileTypes.SyntaxHighlighter
import com.intellij.openapi.options.colors.AttributesDescriptor
import com.intellij.openapi.options.colors.ColorDescriptor
import com.intellij.openapi.options.colors.ColorSettingsPage
import javax.swing.Icon

class SpiceDbColorSettingsPage : ColorSettingsPage {

    companion object {
        private val DESCRIPTORS = arrayOf(
            AttributesDescriptor("Keyword", SpiceDbSyntaxHighlighter.KEYWORD),
            AttributesDescriptor("Identifier", SpiceDbSyntaxHighlighter.IDENTIFIER),
            AttributesDescriptor("Type name", SpiceDbSyntaxHighlighter.TYPE_NAME),
            AttributesDescriptor("Relation name", SpiceDbSyntaxHighlighter.RELATION_NAME),
            AttributesDescriptor("Permission name", SpiceDbSyntaxHighlighter.PERMISSION_NAME),
            AttributesDescriptor("Comments//Line comment", SpiceDbSyntaxHighlighter.LINE_COMMENT),
            AttributesDescriptor("Comments//Block comment", SpiceDbSyntaxHighlighter.BLOCK_COMMENT),
            AttributesDescriptor("Comments//Doc comment", SpiceDbSyntaxHighlighter.DOC_COMMENT),
            AttributesDescriptor("Operator", SpiceDbSyntaxHighlighter.OPERATOR),
            AttributesDescriptor("Braces and Operators//Braces", SpiceDbSyntaxHighlighter.BRACES),
            AttributesDescriptor("Braces and Operators//Parentheses", SpiceDbSyntaxHighlighter.PARENTHESES),
            AttributesDescriptor("Braces and Operators//Comma", SpiceDbSyntaxHighlighter.COMMA),
            AttributesDescriptor("Braces and Operators//Colon", SpiceDbSyntaxHighlighter.COLON),
            AttributesDescriptor("Literals//String", SpiceDbSyntaxHighlighter.STRING),
            AttributesDescriptor("Literals//Number", SpiceDbSyntaxHighlighter.NUMBER),
            AttributesDescriptor("Wildcard", SpiceDbSyntaxHighlighter.WILDCARD),
            AttributesDescriptor("Bad character", SpiceDbSyntaxHighlighter.BAD_CHARACTER),
        )

        private val ADDITIONAL_TAGS = mapOf(
            "typeName" to SpiceDbSyntaxHighlighter.TYPE_NAME,
            "relationName" to SpiceDbSyntaxHighlighter.RELATION_NAME,
            "permissionName" to SpiceDbSyntaxHighlighter.PERMISSION_NAME,
        )
    }

    override fun getIcon(): Icon = SpiceDbIcons.FILE

    override fun getHighlighter(): SyntaxHighlighter = SpiceDbSyntaxHighlighter()

    override fun getDemoText(): String = """
// SpiceDB Schema Example
/** Documentation comment */
definition <typeName>user</typeName> {}

definition <typeName>document</typeName> {
    relation <relationName>reader</relationName>: <typeName>user</typeName>
    relation <relationName>writer</relationName>: <typeName>user</typeName> | <typeName>user</typeName>:*
    relation <relationName>parent</relationName>: <typeName>folder</typeName>

    permission <permissionName>edit</permissionName> = <relationName>writer</relationName>
    permission <permissionName>view</permissionName> = <relationName>reader</relationName> + <relationName>writer</relationName> + <relationName>parent</relationName>-><permissionName>view</permissionName>
}

caveat ip_allowlist(allowed_ips list) {
    ip_address.in(allowed_ips)
}
""".trimIndent()

    override fun getAdditionalHighlightingTagToDescriptorMap(): Map<String, TextAttributesKey> = ADDITIONAL_TAGS

    override fun getAttributeDescriptors(): Array<AttributesDescriptor> = DESCRIPTORS

    override fun getColorDescriptors(): Array<ColorDescriptor> = ColorDescriptor.EMPTY_ARRAY

    override fun getDisplayName(): String = "SpiceDB"
}
