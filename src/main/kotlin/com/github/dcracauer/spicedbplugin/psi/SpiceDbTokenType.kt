package com.github.dcracauer.spicedbplugin.psi

import com.github.dcracauer.spicedbplugin.SpiceDbLanguage
import com.intellij.psi.tree.IElementType

class SpiceDbTokenType(debugName: String) : IElementType(debugName, SpiceDbLanguage.INSTANCE) {
    override fun toString(): String = "SpiceDbTokenType.${super.toString()}"
}
