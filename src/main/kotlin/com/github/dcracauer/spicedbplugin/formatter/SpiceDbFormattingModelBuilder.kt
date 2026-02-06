package com.github.dcracauer.spicedbplugin.formatter

import com.github.dcracauer.spicedbplugin.SpiceDbLanguage
import com.github.dcracauer.spicedbplugin.psi.SpiceDbTypes
import com.intellij.formatting.*
import com.intellij.psi.codeStyle.CodeStyleSettings

class SpiceDbFormattingModelBuilder : FormattingModelBuilder {

    override fun createModel(formattingContext: FormattingContext): FormattingModel {
        val settings = formattingContext.codeStyleSettings
        val spacingBuilder = createSpacingBuilder(settings)
        val block = SpiceDbBlock(
            formattingContext.node,
            null,
            null,
            spacingBuilder
        )
        return FormattingModelProvider.createFormattingModelForPsiFile(
            formattingContext.containingFile,
            block,
            settings
        )
    }

    private fun createSpacingBuilder(settings: CodeStyleSettings): SpacingBuilder {
        return SpacingBuilder(settings, SpiceDbLanguage.INSTANCE)
            // Space after keywords
            .after(SpiceDbTypes.DEFINITION_KEYWORD).spaces(1)
            .after(SpiceDbTypes.CAVEAT_KEYWORD).spaces(1)
            .after(SpiceDbTypes.RELATION_KEYWORD).spaces(1)
            .after(SpiceDbTypes.PERMISSION_KEYWORD).spaces(1)
            .after(SpiceDbTypes.WITH_KEYWORD).spaces(1)
            .after(SpiceDbTypes.IMPORT_KEYWORD).spaces(1)
            .after(SpiceDbTypes.PARTIAL_KEYWORD).spaces(1)
            // Space around binary operators in permission expressions
            .around(SpiceDbTypes.EQUALS).spaces(1)
            .around(SpiceDbTypes.PLUS).spaces(1)
            .around(SpiceDbTypes.MINUS).spaces(1)
            .around(SpiceDbTypes.AMPERSAND).spaces(1)
            .around(SpiceDbTypes.PIPE).spaces(1)
            // Colon: no space before, one space after
            .before(SpiceDbTypes.COLON).spaces(0)
            .after(SpiceDbTypes.COLON).spaces(1)
            // Space before opening brace
            .before(SpiceDbTypes.LBRACE).spaces(1)
            // Comma: no space before, one space after
            .before(SpiceDbTypes.COMMA).spaces(0)
            .after(SpiceDbTypes.COMMA).spaces(1)
            // Arrow and hash: no spaces (tight-binding)
            .around(SpiceDbTypes.ARROW).spaces(0)
            .around(SpiceDbTypes.HASH).spaces(0)
    }
}
