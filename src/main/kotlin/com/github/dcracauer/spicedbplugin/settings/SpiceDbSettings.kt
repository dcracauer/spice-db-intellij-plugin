package com.github.dcracauer.spicedbplugin.settings

import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.components.PersistentStateComponent
import com.intellij.openapi.components.Service
import com.intellij.openapi.components.State
import com.intellij.openapi.components.Storage
import com.intellij.util.xmlb.XmlSerializerUtil

@Service(Service.Level.APP)
@State(
    name = "com.github.dcracauer.spicedbplugin.settings.SpiceDbSettings",
    storages = [Storage("SpiceDbPlugin.xml")]
)
class SpiceDbSettings : PersistentStateComponent<SpiceDbSettings> {

    var spiceDbExecutablePath: String = "spicedb"

    override fun getState(): SpiceDbSettings = this

    override fun loadState(state: SpiceDbSettings) {
        XmlSerializerUtil.copyBean(state, this)
    }

    companion object {
        @JvmStatic
        fun getInstance(): SpiceDbSettings {
            return ApplicationManager.getApplication().getService(SpiceDbSettings::class.java)
        }
    }
}
