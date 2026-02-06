package com.github.dcracauer.spicedbplugin

import com.intellij.openapi.fileTypes.LanguageFileType
import javax.swing.Icon

class SpiceDbFileType private constructor() : LanguageFileType(SpiceDbLanguage.INSTANCE) {
    companion object {
        @JvmField
        val INSTANCE = SpiceDbFileType()
    }

    override fun getName(): String = "SpiceDB File"
    override fun getDescription(): String = "SpiceDB schema definition file"
    override fun getDefaultExtension(): String = "zed"
    override fun getIcon(): Icon = SpiceDbIcons.FILE
}
