package com.github.dcracauer.spicedbplugin.lsp

import com.github.dcracauer.spicedbplugin.settings.SpiceDbSettings
import com.intellij.execution.configurations.GeneralCommandLine
import com.intellij.openapi.project.Project
import com.intellij.openapi.vfs.VirtualFile
import com.intellij.platform.lsp.api.ProjectWideLspServerDescriptor

class SpiceDbLspServerDescriptor(project: Project) :
    ProjectWideLspServerDescriptor(project, "SpiceDB") {

    override fun isSupportedFile(file: VirtualFile): Boolean =
        file.extension == "zed"

    override fun createCommandLine(): GeneralCommandLine {
        val executablePath = SpiceDbSettings.getInstance().spiceDbExecutablePath
        return GeneralCommandLine(executablePath, "lsp")
    }
}
