package com.github.dcracauer.spicedbplugin.psi

import com.github.dcracauer.spicedbplugin.SpiceDbLanguage
import com.intellij.psi.tree.IElementType

class SpiceDbElementType(debugName: String) : IElementType(debugName, SpiceDbLanguage.INSTANCE)
