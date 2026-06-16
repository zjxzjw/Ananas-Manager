package cn.zjx.ananasmanager

import com.intellij.notification.NotificationGroupManager
import com.intellij.notification.NotificationType
import com.intellij.openapi.components.Service
import com.intellij.openapi.components.service
import com.intellij.openapi.diagnostic.Logger
import com.intellij.openapi.project.Project
import java.io.BufferedReader
import java.io.InputStreamReader

@Service(Service.Level.PROJECT)
class NvmService(private val project: Project) {
    private val log = Logger.getInstance(NvmService::class.java)

    fun getNodeVersions(): List<String> {
        val settings = NvmSettings.getInstance()
        val nvmPath = settings.getNvmPath()

        if (nvmPath.isEmpty()) {
            log.warn("NVM path not configured")
            return emptyList()
        }

        val versionsDir = java.io.File(nvmPath)
        if (!versionsDir.exists() || !versionsDir.isDirectory) {
            log.warn("NVM directory does not exist: $nvmPath")
            return emptyList()
        }

        return versionsDir.listFiles()
            ?.filter { it.isDirectory && it.name.startsWith("v") }
            ?.map { it.name }
            ?.sortedWith(compareBy { version ->
                version.removePrefix("v").split(".").mapNotNull { it.toIntOrNull() }
                    .let { parts ->
                        when (parts.size) {
                            3 -> parts[0] * 10000 + parts[1] * 100 + parts[2]
                            2 -> parts[0] * 10000 + parts[1] * 100
                            1 -> parts[0] * 10000
                            else -> 0
                        }
                    }
            })
            ?.reversed()
            ?: emptyList()
    }

    fun switchVersion(version: String) {
        executeInProcess(version)
    }

    private fun executeInProcess(version: String) {
        try {
            val os = System.getProperty("os.name").lowercase()
            val command = if (os.contains("windows")) {
                arrayOf("cmd", "/c", "nvm", "use", version)
            } else {
                arrayOf("/bin/bash", "-c", "source ~/.nvm/nvm.sh && nvm use $version")
            }

            val process = Runtime.getRuntime().exec(command)
            val reader = BufferedReader(InputStreamReader(process.inputStream))
            val errorReader = BufferedReader(InputStreamReader(process.errorStream))

            val output = reader.readText()
            val error = errorReader.readText()

            val exitCode = process.waitFor()

            if (exitCode == 0) {
                log.info("Successfully switched to $version: $output")
                showNotification(
                    MyMessageBundle.message("notification.switch.success", version),
                    NotificationType.INFORMATION
                )
            } else {
                log.error("Failed to switch to $version: $error")
                showNotification(
                    MyMessageBundle.message("notification.switch.failed", version),
                    NotificationType.ERROR
                )
            }
        } catch (e: Exception) {
            log.error("Failed to execute process", e)
            showNotification(
                MyMessageBundle.message("notification.switch.failed", version),
                NotificationType.ERROR
            )
        }
    }

    private fun showNotification(content: String, type: NotificationType) {
        val notificationGroup = NotificationGroupManager.getInstance()
            .getNotificationGroup("NVM Notifications")
        notificationGroup.createNotification(content, type)
            .setTitle(MyMessageBundle.message("notification.switch.title"))
            .notify(project)
    }

    fun refreshVersions(): List<String> {
        return getNodeVersions()
    }

    companion object {
        fun getInstance(project: Project): NvmService = project.service()
    }
}
