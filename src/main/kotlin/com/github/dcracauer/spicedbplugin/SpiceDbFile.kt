package com.github.dcracauer.spicedbplugin

import com.intellij.extapi.psi.PsiFileBase
import com.intellij.openapi.fileTypes.FileType
import com.intellij.psi.FileViewProvider

class SpiceDbFile(viewProvider: FileViewProvider) : PsiFileBase(viewProvider, SpiceDbLanguage.INSTANCE) {
    override fun getFileType(): FileType = SpiceDbFileType.INSTANCE
    override fun toString(): String = "SpiceDB File"
}
