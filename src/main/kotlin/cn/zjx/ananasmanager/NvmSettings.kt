package cn.zjx.ananasmanager

import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.components.PersistentStateComponent
import com.intellij.openapi.components.State
import com.intellij.openapi.components.Storage
import com.intellij.openapi.components.service
import com.intellij.util.xmlb.XmlSerializerUtil

@State(
    name = "NvmSettings",
    storages = [Storage("ananas-manager.xml")]
)
class NvmSettings : PersistentStateComponent<NvmSettings.State> {
    data class State(
        var nvmPath: String = "",
        var executionMethod: ExecutionMethod = ExecutionMethod.TERMINAL
    )

    enum class ExecutionMethod {
        TERMINAL,
        PROCESS
    }

    private var myState = State()

    override fun getState(): State = myState

    override fun loadState(state: State) {
        XmlSerializerUtil.copyBean(state, myState)
    }

    fun getNvmPath(): String {
        if (myState.nvmPath.isNotEmpty()) {
            return myState.nvmPath
        }
        return detectNvmPath() ?: ""
    }

    fun setNvmPath(path: String) {
        myState.nvmPath = path
    }

    fun getExecutionMethod(): ExecutionMethod = myState.executionMethod

    fun setExecutionMethod(method: ExecutionMethod) {
        myState.executionMethod = method
    }

    private fun detectNvmPath(): String? {
        val os = System.getProperty("os.name").lowercase()
        val userHome = System.getProperty("user.home")

        val possiblePaths = if (os.contains("mac") || os.contains("linux")) {
            listOf(
                "$userHome/.nvm",
                "$userHome/.nvm/versions/node",
                "/usr/local/nvm",
                "/opt/nvm"
            )
        } else if (os.contains("windows")) {
            val appData = System.getenv("APPDATA") ?: ""
            listOf(
                "$appData\\nvm",
                "$userHome\\AppData\\Roaming\\nvm",
                "C:\\nvm",
                "C:\\Program Files\\nvm"
            )
        } else {
            emptyList()
        }

        for (path in possiblePaths) {
            val dir = java.io.File(path)
            if (dir.exists() && dir.isDirectory) {
                return path
            }
        }

        return null
    }

    companion object {
        fun getInstance(): NvmSettings = service()
    }
}
