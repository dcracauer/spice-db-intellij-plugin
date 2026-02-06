package com.github.dcracauer.spicedbplugin

import com.intellij.lang.Language

class SpiceDbLanguage private constructor() : Language("SpiceDB") {
    companion object {
        @JvmField
        val INSTANCE = SpiceDbLanguage()
    }
}
