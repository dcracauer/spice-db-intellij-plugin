package com.github.dcracauer.spicedbplugin.settings

import com.intellij.openapi.fileChooser.FileChooserDescriptorFactory
import com.intellij.openapi.options.Configurable
import com.intellij.openapi.ui.TextFieldWithBrowseButton
import com.intellij.util.ui.FormBuilder
import javax.swing.JComponent
import javax.swing.JPanel

class SpiceDbSettingsConfigurable : Configurable {

    private var myPanel: JPanel? = null
    private var mySpiceDbPathField: TextFieldWithBrowseButton? = null

    override fun getDisplayName(): String = "SpiceDB"

    override fun createComponent(): JComponent {
        val pathField = TextFieldWithBrowseButton()
        pathField.addBrowseFolderListener(
            "Select SpiceDB Executable",
            "Choose the path to the spicedb binary",
            null,
            FileChooserDescriptorFactory.createSingleFileDescriptor()
        )
        mySpiceDbPathField = pathField

        myPanel = FormBuilder.createFormBuilder()
            .addLabeledComponent("SpiceDB executable path:", pathField, 1, false)
            .addComponentFillVertically(JPanel(), 0)
            .panel

        return myPanel!!
    }

    override fun isModified(): Boolean {
        val settings = SpiceDbSettings.getInstance()
        return mySpiceDbPathField?.text != settings.spiceDbExecutablePath
    }

    override fun apply() {
        val settings = SpiceDbSettings.getInstance()
        settings.spiceDbExecutablePath = mySpiceDbPathField?.text ?: "spicedb"
    }

    override fun reset() {
        val settings = SpiceDbSettings.getInstance()
        mySpiceDbPathField?.text = settings.spiceDbExecutablePath
    }

    override fun disposeUIResources() {
        myPanel = null
        mySpiceDbPathField = null
    }
}
